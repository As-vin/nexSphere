package com.smart.platform.system.service.secret;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.system.domain.entity.secret.SecretStorage;

import java.util.List;
import java.util.Map;

/**
 * 敏感密钥存储 Service 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface SecretStorageService extends IService<SecretStorage> {

    /**
     * 根据业务标识查询所有密钥（返回解密后的明文）
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     * @return 密钥类型 -> 明文值的映射
     */
    Map<String, String> getSecretsByRef(String refType, String refId);

    /**
     * 根据业务标识和密钥类型查询单条密钥（返回解密后的明文）
     *
     * @param refType    关联业务类型
     * @param refId      业务内唯一标识
     * @param secretType 密钥类型
     * @return 明文密钥值，未找到返回 null
     */
    String getSecretByRefAndType(String refType, String refId, String secretType);

    /**
     * 保存或更新密钥（自动加密）
     *
     * @param refType    关联业务类型
     * @param refId      业务内唯一标识
     * @param secretType 密钥类型
     * @param plainValue 明文密钥值（为 null 或空字符串时删除该密钥）
     */
    void saveOrUpdateSecret(String refType, String refId, String secretType, String plainValue);

    /**
     * 批量保存密钥（自动加密）
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     * @param secrets 密钥类型 -> 明文值的映射
     */
    void saveSecretsBatch(String refType, String refId, Map<String, String> secrets);

    /**
     * 根据业务标识删除所有关联密钥
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     */
    void removeByRef(String refType, String refId);
}
