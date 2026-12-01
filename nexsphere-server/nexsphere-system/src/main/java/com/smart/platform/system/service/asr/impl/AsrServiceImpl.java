package com.smart.platform.system.service.asr.impl;

import com.smart.platform.system.domain.dto.asr.AsrRecognizeRequest;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeResult;
import com.smart.platform.system.domain.dto.asr.AsrTestRequest;
import com.smart.platform.system.service.asr.AsrProviderAdapter;
import com.smart.platform.system.service.asr.AsrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ASR 语音识别服务实现
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsrServiceImpl implements AsrService {

    private final List<AsrProviderAdapter> adapters;

    /**
     * 根据厂商类型获取对应适配器
     */
    private AsrProviderAdapter getAdapter(String providerType) {
        if (providerType == null) {
            return null;
        }
        return adapters.stream()
                .filter(a -> providerType.equalsIgnoreCase(a.getProviderType()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean testProvider(AsrTestRequest request) {
        String provider = request.getProvider();
        AsrProviderAdapter adapter = getAdapter(provider);
        if (adapter == null) {
            log.warn("[ASR测试] 不支持的厂商类型: {}", provider);
            return false;
        }
        log.info("[ASR测试] 开始测试厂商: {}", provider);
        return adapter.testConnection(request);
    }

    @Override
    public AsrRecognizeResult recognize(AsrRecognizeRequest request) {
        String provider = request.getProvider();
        AsrProviderAdapter adapter = getAdapter(provider);
        if (adapter == null) {
            String msg = "不支持的ASR厂商类型: " + provider;
            log.warn("[ASR识别] {}", msg);
            return AsrRecognizeResult.fail(msg);
        }
        log.info("[ASR识别] 使用厂商: {}, 音频长度: {} 字符", provider,
                request.getAudioBase64() != null ? request.getAudioBase64().length() : 0);
        return adapter.recognize(request);
    }
}
