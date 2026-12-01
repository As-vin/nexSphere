package com.smart.platform.system.service.asr;

import com.smart.platform.system.domain.dto.asr.AsrRecognizeRequest;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeResult;
import com.smart.platform.system.domain.dto.asr.AsrTestRequest;

/**
 * ASR 厂商适配器接口
 * <p>
 * 各 ASR 服务厂商（讯飞、阿里云、腾讯云、百度等）需实现此接口，
 * 统一封装不同厂商的鉴权、请求格式和响应解析差异。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface AsrProviderAdapter {

    /**
     * 获取厂商类型标识
     *
     * @return 厂商类型，如 iflytek / aliyun / tencent / baidu
     */
    String getProviderType();

    /**
     * 测试厂商 API 连通性
     *
     * @param request 测试请求参数
     * @return true-连通成功，false-连通失败
     */
    boolean testConnection(AsrTestRequest request);

    /**
     * 执行语音识别
     *
     * @param request 识别请求参数（含音频 Base64）
     * @return 识别结果
     */
    AsrRecognizeResult recognize(AsrRecognizeRequest request);
}
