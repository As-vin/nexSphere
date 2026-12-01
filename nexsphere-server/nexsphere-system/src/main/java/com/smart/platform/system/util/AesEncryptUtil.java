package com.smart.platform.system.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AES 加密工具类
 * <p>
 * 用于敏感密钥的加密/解密。密钥通过配置文件注入，支持 16/24/32 字节长度。
 * 使用 Hutool 的 AES 实现，采用 ECB/PKCS5Padding 模式（也可按需改为 CBC）。
 * </p>
 * <p><b>安全提示：</b></p>
 * <ul>
 *   <li>生产环境请在 bootstrap.yml 或环境变量中配置 {@code nexsphere.secret.aes-key}，不要硬编码</li>
 *   <li>密钥长度必须为 16、24 或 32 字节（对应 AES-128/192/256）</li>
 *   <li>若使用 AES-256，需确保 JRE 安装了 JCE 无限制策略文件（Java 9+ 默认支持）</li>
 * </ul>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class AesEncryptUtil {

    @Value("${nexsphere.secret.aes-key: NexSphereDefaultKey16}")
    private String aesKey;

    private AES aes;

    @PostConstruct
    public void init() {
        byte[] keyBytes = aesKey.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new IllegalArgumentException(
                "AES 密钥长度必须为 16/24/32 字节，当前长度=" + keyBytes.length +
                "，请检查配置项 nexsphere.secret.aes-key"
            );
        }
        this.aes = SecureUtil.aes(keyBytes);
        log.info("[AesEncryptUtil] AES 加密工具初始化完成，密钥长度={} 字节", keyBytes.length);
    }

    /**
     * 加密明文
     *
     * @param plainText 明文
     * @return Base64 编码的密文
     */
    public String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        return aes.encryptBase64(plainText);
    }

    /**
     * 解密密文
     *
     * @param cipherText Base64 编码的密文
     * @return 明文
     */
    public String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            return cipherText;
        }
        return aes.decryptStr(cipherText);
    }
}
