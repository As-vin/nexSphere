package com.smart.platform.system.service.asr.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeRequest;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeResult;
import com.smart.platform.system.domain.dto.asr.AsrTestRequest;
import com.smart.platform.system.service.asr.AsrProviderAdapter;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 讯飞语音听写（流式版）WebSocket 适配器
 * <p>
 * 基于讯飞开放平台语音听写 WebAPI v2 实现。
 * 接口地址: wss://iat-api.xfyun.cn/v2/iat
 * 鉴权方式: HMAC-SHA256(APISecret, signatureOrigin)
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class IflytekAsrAdapter implements AsrProviderAdapter {

    private static final String PROVIDER_TYPE = "iflytek";
    private static final String WS_URL = "wss://iat-api.xfyun.cn/v2/iat";
    private static final String WS_HOST = "iat-api.xfyun.cn";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int RESULT_TIMEOUT_MS = 30000;

    @Override
    public String getProviderType() {
        return PROVIDER_TYPE;
    }

    @Override
    public boolean testConnection(AsrTestRequest request) {
        try {
            String appId = request.getAppId();
            String apiKey = request.getApiKey();
            String apiSecret = request.getApiSecret();
            if (StrUtil.isBlank(appId) || StrUtil.isBlank(apiSecret) || StrUtil.isBlank(apiKey)) {
                log.warn("[讯飞ASR测试] AppID、APIKey 或 APISecret 为空");
                return false;
            }

            String wsUrl = buildWsAuthUrl(appId, apiKey, apiSecret);
            CountDownLatch latch = new CountDownLatch(1);
            boolean[] authOk = { false };

            WebSocketClient client = new WebSocketClient(new URI(wsUrl)) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    // 发送一帧极短空音频（尾帧 status=2）验证鉴权
                    String frame = buildFrame(appId, request.getLanguage(), Base64.encode(new byte[256]));
                    send(frame);
                }

                @Override
                public void onMessage(String message) {
                    log.info("[讯飞ASR测试] 响应: {}", message);
                    JSONObject json = JSONUtil.parseObj(message);
                    Integer code = json.getInt("code");
                    if (code != null && code == 0) {
                        authOk[0] = true;
                    }
                    // 鉴权通过即可，空音频识别不出内容是正常的
                    if (code != null && code != 10001 && code != 10002) {
                        // 10001=未授权 10002=鉴权失败，其他非鉴权错误视为连通
                        authOk[0] = true;
                    }
                    latch.countDown();
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    latch.countDown();
                }

                @Override
                public void onError(Exception ex) {
                    log.warn("[讯飞ASR测试] WebSocket 错误: {}", ex.getMessage());
                    latch.countDown();
                }
            };

            client.connectBlocking(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            boolean received = latch.await(RESULT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (client.isOpen()) {
                client.close();
            }

            if (!received) {
                log.warn("[讯飞ASR测试] 等待响应超时");
                return false;
            }
            return authOk[0];
        } catch (Exception e) {
            log.warn("[讯飞ASR测试] 连通性测试失败", e);
            return false;
        }
    }

    @Override
    public AsrRecognizeResult recognize(AsrRecognizeRequest request) {
        try {
            String appId = request.getAppId();
            String apiKey = request.getApiKey();
            String apiSecret = request.getApiSecret();
            String audioBase64 = request.getAudioBase64();

            if (StrUtil.isBlank(appId) || StrUtil.isBlank(apiSecret) || StrUtil.isBlank(apiKey)) {
                return AsrRecognizeResult.fail("AppID、APIKey 或 APISecret 为空");
            }
            if (StrUtil.isBlank(audioBase64)) {
                return AsrRecognizeResult.fail("音频数据为空");
            }

            String wsUrl = buildWsAuthUrl(appId, apiKey, apiSecret);
            CountDownLatch latch = new CountDownLatch(1);
            StringBuilder resultText = new StringBuilder();
            String[] errorMsg = { null };
            String[] errorCodeArr = { null };
            boolean[] fallbackArr = { false };

            WebSocketClient client = new WebSocketClient(new URI(wsUrl)) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    String frame = buildFrame(appId, request.getLanguage(), audioBase64);
                    send(frame);
                }

                @Override
                public void onMessage(String message) {
                    log.debug("[讯飞ASR识别] 响应: {}", message);
                    JSONObject json = JSONUtil.parseObj(message);
                    Integer code = json.getInt("code");
                    if (code == null || code != 0) {
                        String msg = json.getStr("message", "未知错误");
                        errorCodeArr[0] = code != null ? String.valueOf(code) : null;
                        fallbackArr[0] = shouldFallback(code);
                        errorMsg[0] = buildFriendlyErrorMessage(code, msg);
                        latch.countDown();
                        return;
                    }

                    // 解析识别结果
                    JSONObject data = json.getJSONObject("data");
                    if (data != null) {
                        JSONObject result = data.getJSONObject("result");
                        if (result != null) {
                            JSONArray ws = result.getJSONArray("ws");
                            if (ws != null) {
                                for (int i = 0; i < ws.size(); i++) {
                                    JSONObject item = ws.getJSONObject(i);
                                    JSONArray cw = item.getJSONArray("cw");
                                    if (cw != null) {
                                        for (int j = 0; j < cw.size(); j++) {
                                            JSONObject w = cw.getJSONObject(j);
                                            resultText.append(w.getStr("w", ""));
                                        }
                                    }
                                }
                            }
                        }
                        // status=2 表示最后一帧结果已返回
                        Integer status = data.getInt("status");
                        if (status != null && status == 2) {
                            latch.countDown();
                        }
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    latch.countDown();
                }

                @Override
                public void onError(Exception ex) {
                    log.error("[讯飞ASR识别] WebSocket 错误", ex);
                    errorMsg[0] = "WebSocket 异常: " + ex.getMessage();
                    latch.countDown();
                }
            };

            client.connectBlocking(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            boolean received = latch.await(RESULT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (client.isOpen()) {
                client.close();
            }

            if (errorMsg[0] != null) {
                return AsrRecognizeResult.fail(errorMsg[0], errorCodeArr[0], fallbackArr[0]);
            }
            if (!received) {
                return AsrRecognizeResult.fail("识别超时，未收到完整结果");
            }

            String text = resultText.toString().trim();
            return AsrRecognizeResult.success(text);
        } catch (Exception e) {
            log.error("[讯飞ASR识别] 识别失败", e);
            return AsrRecognizeResult.fail("识别异常: " + e.getMessage());
        }
    }

    /**
     * 构建 WebSocket 鉴权 URL
     * <p>
     * 讯飞语音听写 WebAPI v2 鉴权规范：
     * 1. signatureOrigin = "host: iat-api.xfyun.cn\ndate: {date}\nGET /v2/iat HTTP/1.1"
     * 2. signature = Base64(HmacSHA256(apiSecret, signatureOrigin))
     * 3. authorizationOrigin = "api_key=\"{apiKey}\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"{signature}\""
     * 4. authorization = Base64(authorizationOrigin)
     * 5. URL = wss://iat-api.xfyun.cn/v2/iat?authorization=...&date=...&host=...
     * </p>
     */
    private String buildWsAuthUrl(String appId, String apiKey, String apiSecret) throws Exception {
        String date = rfc1123Date();
        String signatureOrigin = "host: " + WS_HOST + "\ndate: " + date + "\nGET /v2/iat HTTP/1.1";

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(spec);
        byte[] hash = mac.doFinal(signatureOrigin.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.encode(hash);

        String authorizationOrigin = String.format(
                "api_key=\"%s\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"%s\"",
                apiKey, signature);
        String authorization = Base64.encode(authorizationOrigin);

        return WS_URL + "?authorization=" + URLEncoder.encode(authorization, StandardCharsets.UTF_8)
                + "&date=" + URLEncoder.encode(date, StandardCharsets.UTF_8)
                + "&host=" + URLEncoder.encode(WS_HOST, StandardCharsets.UTF_8);
    }

    /**
     * 构建 RFC1123 格式日期
     */
    private String rfc1123Date() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        return sdf.format(new Date());
    }

    /**
     * 构建 WebSocket 数据帧 JSON
     * <p>
     * 一次性发送完整音频（status=2）
     * </p>
     */
    private String buildFrame(String appId, String language, String audioBase64) {
        JSONObject frame = new JSONObject();

        JSONObject common = new JSONObject();
        common.set("app_id", appId);
        frame.set("common", common);

        JSONObject business = new JSONObject();
        business.set("language", normalizeLanguage(language));
        business.set("domain", "iat");
        business.set("accent", "mandarin");
        business.set("vad_eos", 3000);
        frame.set("business", business);

        JSONObject data = new JSONObject();
        data.set("status", 2);
        data.set("format", "audio/L16;rate=16000");
        data.set("encoding", "raw");
        data.set("audio", audioBase64);
        frame.set("data", data);

        return frame.toString();
    }

    /**
     * 根据错误码判断是否建议降级到备用方案
     */
    private boolean shouldFallback(Integer code) {
        if (code == null) {
            return true;
        }
        // 参数错误、音频格式错误属于配置/前端问题，不降级
        return code != 10106 && code != 10107 && code != 10313 && code != 10317;
    }

    /**
     * 构建友好的错误提示信息
     */
    private String buildFriendlyErrorMessage(Integer code, String rawMessage) {
        if (code == null) {
            return "讯飞服务异常: " + rawMessage;
        }
        return switch (code) {
            case 10005, 10006, 10007, 10008, 10009 ->
                    "讯飞账号异常或额度不足，请检查账户状态";
            case 10105 ->
                    "讯飞鉴权失败，请检查 APPID/APIKey/APISecret 配置";
            case 10106, 10107 ->
                    "请求参数错误: " + rawMessage;
            case 10109 ->
                    "识别超时，请稍后重试";
            case 10110 ->
                    "讯飞语音听写服务未开通或已过期";
            case 10222 ->
                    "讯飞并发路数不足，请稍后重试";
            case 10313, 10317 ->
                    "音频格式错误，请检查录音配置";
            default ->
                    "讯飞ASR服务异常[" + code + "]: " + rawMessage;
        };
    }

    /**
     * 将前端语言标识转换为讯飞语音听写支持的语言编码
     */
    private String normalizeLanguage(String language) {
        if (StrUtil.isBlank(language)) {
            return "zh_cn";
        }
        return switch (language) {
            case "zh-TW" -> "zh_tw";
            case "yue-Hant-HK" -> "yue_hk";
            case "zh-CN-sichuan" -> "zh_cn";
            case "en-US" -> "en_us";
            default -> "zh_cn";
        };
    }
}
