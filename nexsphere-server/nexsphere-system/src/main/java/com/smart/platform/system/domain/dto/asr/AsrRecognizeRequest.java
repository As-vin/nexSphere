package com.smart.platform.system.domain.dto.asr;

import lombok.Data;

/**
 * ASR 语音识别请求 DTO
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class AsrRecognizeRequest {

    /**
     * ASR 厂商类型：iflytek-讯飞, aliyun-阿里云, tencent-腾讯云, baidu-百度
     */
    private String provider;

    /**
     * API 地址
     */
    private String apiUrl;

    /**
     * API Key
     */
    private String apiKey;

    /**
     * API Secret（部分厂商如讯飞需要）
     */
    private String apiSecret;

    /**
     * App ID（部分厂商需要）
     */
    private String appId;

    /**
     * 音频文件 Base64 编码
     */
    private String audioBase64;

    /**
     * 音频格式：pcm, wav, mp3 等
     */
    private String audioFormat = "pcm";

    /**
     * 采样率：16000, 8000 等
     */
    private Integer sampleRate = 16000;

    /**
     * 语言/方言：zh-CN, zh-TW, yue-Hant-HK 等
     */
    private String language = "zh-CN";
}
