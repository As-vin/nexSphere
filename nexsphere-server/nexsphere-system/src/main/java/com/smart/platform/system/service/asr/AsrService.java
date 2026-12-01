package com.smart.platform.system.service.asr;

import com.smart.platform.system.domain.dto.asr.AsrRecognizeRequest;
import com.smart.platform.system.domain.dto.asr.AsrRecognizeResult;
import com.smart.platform.system.domain.dto.asr.AsrTestRequest;

/**
 * ASR 语音识别服务接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface AsrService {

    /**
     * 测试 ASR 厂商 API 连通性
     *
     * @param request 测试请求
     * @return true-测试通过
     */
    boolean testProvider(AsrTestRequest request);

    /**
     * 执行语音识别
     *
     * @param request 识别请求（含音频数据及厂商配置）
     * @return 识别结果
     */
    AsrRecognizeResult recognize(AsrRecognizeRequest request);
}
