package com.smart.platform.system.controller.secret;

import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.secret.SecretStorageService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 敏感密钥存储 Controller
 * <p>
 * 提供密钥的查询、保存、删除接口。查询接口不直接返回明文密钥，
 * 仅返回密钥是否存在的状态信息，避免密钥通过接口泄露。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/secret")
@RequiredArgsConstructor
public class SecretStorageController {

    private final SecretStorageService secretStorageService;

    /**
     * 查询某业务标识下所有密钥的配置状态（不返回明文值）
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     * @return 密钥类型 -> 是否已配置的映射
     */
    @GetMapping("/status")
    public Result<Map<String, Boolean>> getSecretStatus(@RequestParam String refType,
                                                         @RequestParam String refId) {
        Map<String, String> secrets = secretStorageService.getSecretsByRef(refType, refId);
        Map<String, Boolean> status = new java.util.HashMap<>();
        for (Map.Entry<String, String> entry : secrets.entrySet()) {
            status.put(entry.getKey(), entry.getValue() != null && !entry.getValue().isEmpty());
        }
        return Result.success(status);
    }

    /**
     * 保存或更新密钥
     *
     * @param dto 密钥保存参数
     * @return 操作结果
     */
    @PostMapping("/save")
    public Result<Void> saveSecret(@RequestBody SaveSecretDTO dto) {
        secretStorageService.saveOrUpdateSecret(dto.getRefType(), dto.getRefId(), dto.getSecretType(), dto.getSecretValue());
        return Result.success();
    }

    /**
     * 批量保存密钥
     *
     * @param dto 批量保存参数
     * @return 操作结果
     */
    @PostMapping("/save-batch")
    public Result<Void> saveSecretsBatch(@RequestBody SaveSecretsBatchDTO dto) {
        secretStorageService.saveSecretsBatch(dto.getRefType(), dto.getRefId(), dto.getSecrets());
        return Result.success();
    }

    /**
     * 删除某业务标识下的所有密钥
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     * @return 操作结果
     */
    @PostMapping("/delete")
    public Result<Void> deleteSecrets(@RequestParam String refType, @RequestParam String refId) {
        secretStorageService.removeByRef(refType, refId);
        return Result.success();
    }

    @Data
    public static class SaveSecretDTO {
        private String refType;
        private String refId;
        private String secretType;
        private String secretValue;
    }

    @Data
    public static class SaveSecretsBatchDTO {
        private String refType;
        private String refId;
        private Map<String, String> secrets;
    }
}
