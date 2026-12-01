package com.smart.platform.system.domain.entity.secret;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 敏感密钥独立存储实体
 * <p>
 * 与业务配置彻底分离，所有敏感密钥（apiKey、apiSecret、appId、password、token 等）
 * 均通过 AES 加密后存储于此表。策略配置 JSON 中不再包含任何敏感字段。
 * </p>
 * <p>
 * 支持任意业务场景扩展，通过 {@code refType + refId + secretType} 三维定位密钥。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_secret_storage")
public class SecretStorage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 密钥类型
     * <p>如：apiKey、apiSecret、appId、password、token、clientSecret、bearerToken 等</p>
     */
    private String secretType;

    /**
     * AES加密后的密钥密文
     */
    private String secretValue;

    /**
     * 关联业务类型
     * <p>如：ai_vendor、asr_provider、email、sms、video、access_control、lighting、miniprogram、monitor 等</p>
     */
    private String refType;

    /**
     * 业务内唯一标识
     * <p>如：vendor.id、provider 类型、账号标识等</p>
     */
    private String refId;
}
