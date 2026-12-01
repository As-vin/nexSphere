package com.smart.platform.system.controller.asr;

import com.smart.platform.system.domain.dto.asr.AsrRecognizeRequest;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeResult;
import com.smart.platform.system.domain.dto.asr.AsrTestRequest;
import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.asr.AsrService;
import com.smart.platform.system.service.secret.SecretStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ASR 语音识别 Controller
 * <p>
 * 提供 ASR 厂商连通性测试和语音识别转发接口。
 * 敏感密钥从 sp_secret_storage 加密表读取，策略配置 JSON 中不再包含密钥。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/asr")
@RequiredArgsConstructor
public class AsrController {

    private final AsrService asrService;
    private final SecretStorageService secretStorageService;

    /**
     * 测试 ASR 厂商 API 连通性
     *
     * @param request 测试请求参数
     * @return 测试结果
     */
    @PostMapping("/test")
    public Result<Boolean> testProvider(@RequestBody AsrTestRequest request) {
        log.info("[AsrController] ASR 厂商连通性测试, provider={}", request.getProvider());

        // 如果前端传的密钥为空，从密钥表读取
        String apiUrl = request.getApiUrl();
        String apiKey = request.getApiKey();
        String apiSecret = request.getApiSecret();
        String appId = request.getAppId();

        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = secretStorageService.getSecretByRefAndType("asr_provider", request.getProvider(), "apiKey");
        }
        if (apiSecret == null || apiSecret.isEmpty()) {
            apiSecret = secretStorageService.getSecretByRefAndType("asr_provider", request.getProvider(), "apiSecret");
        }
        if (appId == null || appId.isEmpty()) {
            appId = secretStorageService.getSecretByRefAndType("asr_provider", request.getProvider(), "appId");
        }

        if (apiKey == null || apiKey.isEmpty()) {
            return Result.error("ASR 厂商密钥未配置");
        }

        AsrTestRequest realRequest = new AsrTestRequest();
        realRequest.setProvider(request.getProvider());
        realRequest.setApiUrl(apiUrl);
        realRequest.setApiKey(apiKey);
        realRequest.setApiSecret(apiSecret);
        realRequest.setAppId(appId);
        realRequest.setLanguage(request.getLanguage());

        boolean success = asrService.testProvider(realRequest);
        return Result.success(success);
    }

    /**
     * 执行语音识别
     * <p>
     * 从 sp_secret_storage 读取真实密钥填充后调用 ASR 服务。
     * </p>
     *
     * @param request 识别请求（含音频 Base64 和厂商类型）
     * @return 识别结果
     */
    @PostMapping("/recognize")
    public Result<AsrRecognizeResult> recognize(@RequestBody AsrRecognizeRequest request) {
        log.info("[AsrController] ASR 语音识别请求, provider={}", request.getProvider());
        fillProviderConfig(request);
        AsrRecognizeResult result = asrService.recognize(request);
        return Result.success(result);
    }

    /**
     * 从 sp_secret_storage 读取真实密钥，根据 provider 类型填充
     */
    private void fillProviderConfig(AsrRecognizeRequest request) {
        try {
            String provider = request.getProvider();
            if (provider == null || provider.isEmpty()) {
                return;
            }
            Map<String, String> secrets = secretStorageService.getSecretsByRef("asr_provider", provider);
            if (secrets.isEmpty()) {
                return;
            }
            if (request.getApiUrl() == null || request.getApiUrl().isEmpty()) {
                request.setApiUrl(secrets.get("apiUrl"));
            }
            if (request.getApiKey() == null || request.getApiKey().isEmpty()) {
                request.setApiKey(secrets.get("apiKey"));
            }
            if (request.getApiSecret() == null || request.getApiSecret().isEmpty()) {
                request.setApiSecret(secrets.get("apiSecret"));
            }
            if (request.getAppId() == null || request.getAppId().isEmpty()) {
                request.setAppId(secrets.get("appId"));
            }
        } catch (Exception e) {
            log.warn("[AsrController] 填充ASR厂商配置失败", e);
        }
    }
}
