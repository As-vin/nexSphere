package com.smart.platform.system.domain.dto.asr;

import lombok.Data;

/**
 * ASR 厂商连通性测试请求 DTO
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class AsrTestRequest {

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
     * 语言/方言
     */
    private String language = "zh-CN";
}
