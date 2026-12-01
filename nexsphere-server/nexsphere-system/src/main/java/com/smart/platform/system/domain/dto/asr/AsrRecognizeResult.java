package com.smart.platform.system.domain.dto.asr;

import lombok.Data;

/**
 * ASR 语音识别结果 DTO
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class AsrRecognizeResult {

    /**
     * 是否识别成功
     */
    private boolean success;

    /**
     * 识别出的文字
     */
    private String text;

    /**
     * 置信度 0.0~1.0
     */
    private Double confidence;

    /**
     * 错误信息（识别失败时）
     */
    private String errorMessage;

    /**
     * 错误码（厂商返回的原始错误码）
     */
    private String errorCode;

    /**
     * 是否建议降级到备用方案（如浏览器原生Web Speech API）
     */
    private boolean fallbackRecommended;

    /**
     * 音频时长（秒）
     */
    private Double duration;

    public static AsrRecognizeResult success(String text) {
        AsrRecognizeResult result = new AsrRecognizeResult();
        result.setSuccess(true);
        result.setText(text);
        return result;
    }

    public static AsrRecognizeResult fail(String errorMessage) {
        return fail(errorMessage, null, true);
    }

    public static AsrRecognizeResult fail(String errorMessage, String errorCode, boolean fallbackRecommended) {
        AsrRecognizeResult result = new AsrRecognizeResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        result.setErrorCode(errorCode);
        result.setFallbackRecommended(fallbackRecommended);
        return result;
    }
}
