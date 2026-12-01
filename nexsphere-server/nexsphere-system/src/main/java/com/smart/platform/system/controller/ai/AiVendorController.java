package com.smart.platform.system.controller.ai;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.secret.SecretStorageService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI厂商配置 Controller
 * <p>
 * 提供厂商API连接测试与对话代理转发功能。
 * 支持OpenAI兼容格式的API（包括OpenAI、百度文心、阿里通义、讯飞星火等）。
 * 敏感密钥从 sp_secret_storage 加密表读取，策略配置 JSON 中不再包含密钥。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai-vendor")
@RequiredArgsConstructor
public class AiVendorController {

    private final SecretStorageService secretStorageService;

    /**
     * 测试厂商API连接
     *
     * @param dto 测试参数
     * @return 是否连接成功
     */
    @PostMapping("/test")
    public Result<Boolean> testConnection(@RequestBody AiVendorTestDTO dto) {
        try {
            String apiUrl = dto.getApiUrl();
            String apiKey = dto.getApiKey();
            String model = dto.getModel();

            // 如果前端传的密钥为空，从密钥表读取
            if (apiKey == null || apiKey.isEmpty()) {
                apiKey = secretStorageService.getSecretByRefAndType("ai_vendor", dto.getVendorId(), "apiKey");
            }

            if (apiKey == null || apiKey.isEmpty()) {
                log.warn("[AI厂商测试] 无法获取有效 API Key，vendorId={}", dto.getVendorId());
                return Result.success(false);
            }

            JSONObject body = new JSONObject();
            body.set("model", model);
            JSONArray testMessages = new JSONArray();
            testMessages.add(new JSONObject().set("role", "user").set("content", "hi"));
            body.set("messages", testMessages);
            body.set("max_tokens", 5);

            HttpResponse response = HttpRequest.post(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(15000)
                .execute();

            if (response.getStatus() == 200) {
                JSONObject resJson = JSONUtil.parseObj(response.body());
                JSONArray choices = resJson.getJSONArray("choices");
                boolean success = choices != null && !choices.isEmpty();
                log.info("[AI厂商测试] 连接成功，apiUrl={}", apiUrl);
                return Result.success(success);
            } else {
                log.warn("[AI厂商测试] 连接失败，status={}，apiUrl={}", response.getStatus(), apiUrl);
                return Result.success(false);
            }
        } catch (Exception e) {
            log.warn("[AI厂商测试] 连接异常，apiUrl={}，error={}", dto.getApiUrl(), e.getMessage());
            return Result.success(false);
        }
    }

    /**
     * 厂商AI对话代理
     * <p>
     * 从 sp_secret_storage 读取真实密钥调用厂商API，策略配置 JSON 中不再包含密钥。
     * </p>
     *
     * @param dto 对话参数（仅包含 messages 和 vendorId）
     * @return 厂商回复内容
     */
    @PostMapping("/chat")
    public Result<AiChatReply> chat(@RequestBody AiChatDTO dto) {
        try {
            String vendorId = dto.getVendorId();
            if (vendorId == null || vendorId.isEmpty()) {
                return Result.error("未指定AI大模型");
            }

            // 从密钥表读取真实配置
            String apiUrl = dto.getApiUrl();
            String apiKey = secretStorageService.getSecretByRefAndType("ai_vendor", vendorId, "apiKey");
            String model = dto.getModel();

            if (apiKey == null || apiKey.isEmpty()) {
                return Result.error("AI大模型密钥未配置");
            }
            if (apiUrl == null || apiUrl.isEmpty() || model == null || model.isEmpty()) {
                return Result.error("AI大模型配置不完整");
            }

            JSONObject body = new JSONObject();
            body.set("model", model);
            JSONArray messages = new JSONArray();
            for (ChatMessage msg : dto.getMessages()) {
                messages.add(new JSONObject().set("role", msg.getRole()).set("content", msg.getContent()));
            }
            body.set("messages", messages);

            Double temperature = dto.getTemperature();
            if (temperature != null) {
                body.set("temperature", temperature);
            }
            Integer maxTokens = dto.getMaxTokens();
            if (maxTokens != null) {
                body.set("max_tokens", maxTokens);
            }

            HttpResponse response = HttpRequest.post(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())
                .timeout(30000)
                .execute();

            if (response.getStatus() != 200) {
                log.warn("[AI厂商对话] 请求失败，status={}，apiUrl={}", response.getStatus(), apiUrl);
                return Result.error("厂商API请求失败：HTTP " + response.getStatus());
            }

            JSONObject resJson = JSONUtil.parseObj(response.body());
            JSONArray choices = resJson.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return Result.error("厂商API未返回有效内容");
            }

            JSONObject message = choices.get(0, JSONObject.class, true).getJSONObject("message");
            String content = message != null ? message.getStr("content", "") : "";

            AiChatReply reply = new AiChatReply();
            reply.setContent(content);
            return Result.success(reply);
        } catch (Exception e) {
            log.warn("[AI厂商对话] 请求异常，error={}", e.getMessage());
            return Result.error("厂商API调用异常：" + e.getMessage());
        }
    }

    @Data
    public static class AiVendorTestDTO {
        private String vendorId;
        private String apiUrl;
        private String apiKey;
        private String model;
    }

    @Data
    public static class ChatMessage {
        private String role;
        private String content;
    }

    @Data
    public static class AiChatDTO {
        private String vendorId;
        private String apiUrl;
        private String model;
        private List<ChatMessage> messages;
        private Double temperature;
        private Integer maxTokens;
    }

    @Data
    public static class AiChatReply {
        private String content;
    }
}
