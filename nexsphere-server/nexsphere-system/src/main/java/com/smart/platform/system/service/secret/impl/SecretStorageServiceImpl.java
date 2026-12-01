package com.smart.platform.system.service.secret.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.domain.entity.secret.SecretStorage;
import com.smart.platform.system.mapper.secret.SecretStorageMapper;
import com.smart.platform.system.service.secret.SecretStorageService;
import com.smart.platform.system.util.AesEncryptUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 敏感密钥存储 Service 实现类
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecretStorageServiceImpl extends ServiceImpl<SecretStorageMapper, SecretStorage> implements SecretStorageService {

    private final SecretStorageMapper secretStorageMapper;
    private final AesEncryptUtil aesEncryptUtil;

    @Override
    public Map<String, String> getSecretsByRef(String refType, String refId) {
        List<SecretStorage> list = secretStorageMapper.selectByRef(refType, refId);
        Map<String, String> result = new HashMap<>();
        for (SecretStorage item : list) {
            try {
                String plain = aesEncryptUtil.decrypt(item.getSecretValue());
                result.put(item.getSecretType(), plain);
            } catch (Exception e) {
                log.error("[SecretStorage] 密钥解密失败，id={}，refType={}，refId={}，secretType={}",
                    item.getId(), refType, refId, item.getSecretType(), e);
            }
        }
        return result;
    }

    @Override
    public String getSecretByRefAndType(String refType, String refId, String secretType) {
        SecretStorage item = secretStorageMapper.selectByRefAndType(refType, refId, secretType);
        if (item == null || item.getSecretValue() == null) {
            return null;
        }
        try {
            return aesEncryptUtil.decrypt(item.getSecretValue());
        } catch (Exception e) {
            log.error("[SecretStorage] 密钥解密失败，id={}，refType={}，refId={}，secretType={}",
                item.getId(), refType, refId, secretType, e);
            return null;
        }
    }

    @Override
    public void saveOrUpdateSecret(String refType, String refId, String secretType, String plainValue) {
        if (plainValue == null || plainValue.isEmpty()) {
            // 明文为空，删除该密钥
            SecretStorage exist = secretStorageMapper.selectByRefAndType(refType, refId, secretType);
            if (exist != null) {
                removeById(exist.getId());
                log.info("[SecretStorage] 密钥已删除，refType={}，refId={}，secretType={}", refType, refId, secretType);
            }
            return;
        }

        String encrypted = aesEncryptUtil.encrypt(plainValue);

        SecretStorage exist = secretStorageMapper.selectByRefAndType(refType, refId, secretType);
        if (exist != null) {
            exist.setSecretValue(encrypted);
            updateById(exist);
            log.info("[SecretStorage] 密钥已更新，refType={}，refId={}，secretType={}", refType, refId, secretType);
        } else {
            SecretStorage storage = new SecretStorage();
            storage.setRefType(refType);
            storage.setRefId(refId);
            storage.setSecretType(secretType);
            storage.setSecretValue(encrypted);
            save(storage);
            log.info("[SecretStorage] 密钥已新增，refType={}，refId={}，secretType={}", refType, refId, secretType);
        }
    }

    @Override
    public void saveSecretsBatch(String refType, String refId, Map<String, String> secrets) {
        if (secrets == null || secrets.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : secrets.entrySet()) {
            saveOrUpdateSecret(refType, refId, entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void removeByRef(String refType, String refId) {
        lambdaUpdate()
            .eq(SecretStorage::getRefType, refType)
            .eq(SecretStorage::getRefId, refId)
            .remove();
        log.info("[SecretStorage] 密钥已清空，refType={}，refId={}", refType, refId);
    }
}
