//package com.smart.platform.system.runner;
//
//import cn.hutool.json.JSONArray;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
//import com.smart.platform.system.service.dict.StrategyConfigService;
//import com.smart.platform.system.service.secret.SecretStorageService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.ApplicationArguments;
//import org.springframework.boot.ApplicationRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * 敏感密钥迁移启动器
// * <p>
// * 应用启动时自动将 sp_strategy_config JSON 中的敏感密钥迁移到 sp_secret_storage 表。
// * 仅执行一次（通过检查目标表是否已有数据来判断）。
// * 迁移完成后，策略配置 JSON 中的 apiKey / apiSecret / appId 将被清除。
// * </p>
// * <p><b>迁移逻辑：</b></p>
// * <ul>
// *   <li>ai_vendor_strategy：遍历 vendors 数组，将每个 vendor 的 apiKey 迁移到 secret_storage（refType=ai_vendor, refId=vendor.id）</li>
// *   <li>asr_config：遍历 providers 数组，将每个 provider 的 apiKey / apiSecret / appId 迁移到 secret_storage（refType=asr_provider, refId=provider.provider）</li>
// * </ul>
// *
// * @author Smart Platform Team
// * @since 1.0.0
// */
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class SecretMigrationRunner implements ApplicationRunner {
//
//    private final StrategyConfigService strategyConfigService;
//    private final SecretStorageService secretStorageService;
//
//    @Override
//    public void run(ApplicationArguments args) {
//        // 检查是否已有密钥数据，有则跳过（避免重复迁移）
//        long count = secretStorageService.count();
//        if (count > 0) {
//            log.info("[SecretMigration] sp_secret_storage 已有 {} 条数据，跳过密钥迁移", count);
//            return;
//        }
//
//        log.info("[SecretMigration] 开始执行敏感密钥迁移...");
//
//        migrateAiVendorSecrets();
//        migrateAsrSecrets();
//
//        log.info("[SecretMigration] 敏感密钥迁移完成");
//    }
//
//    private void migrateAiVendorSecrets() {
//        StrategyConfig config = strategyConfigService.getByKey("ai_vendor_strategy");
//        if (config == null || config.getConfigValue() == null) {
//            log.info("[SecretMigration] ai_vendor_strategy 配置不存在，跳过迁移");
//            return;
//        }
//
//        try {
//            JSONObject json = JSONUtil.parseObj(config.getConfigValue());
//            JSONArray vendors = json.getJSONArray("vendors");
//            if (vendors == null || vendors.isEmpty()) {
//                log.info("[SecretMigration] ai_vendor_strategy 无 vendor 数据，跳过迁移");
//                return;
//            }
//
//            int migrated = 0;
//            boolean modified = false;
//            for (int i = 0; i < vendors.size(); i++) {
//                JSONObject vendor = vendors.getJSONObject(i);
//                String vendorId = vendor.getStr("id");
//                String apiKey = vendor.getStr("apiKey");
//
//                if (vendorId == null || apiKey == null || apiKey.isEmpty() || apiKey.contains("****")) {
//                    continue;
//                }
//
//                secretStorageService.saveOrUpdateSecret("ai_vendor", vendorId, "apiKey", apiKey);
//                migrated++;
//                // 从 JSON 中移除敏感字段
//                vendor.remove("apiKey");
//                modified = true;
//                log.info("[SecretMigration] AI vendor 密钥已迁移并清理，vendorId={}", vendorId);
//            }
//
//            if (modified) {
//                config.setConfigValue(json.toString());
//                strategyConfigService.updateById(config);
//                log.info("[SecretMigration] ai_vendor_strategy JSON 已清理");
//            }
//
//            log.info("[SecretMigration] ai_vendor_strategy 共迁移 {} 条密钥", migrated);
//        } catch (Exception e) {
//            log.error("[SecretMigration] ai_vendor_strategy 密钥迁移失败", e);
//        }
//    }
//
//    private void migrateAsrSecrets() {
//        StrategyConfig config = strategyConfigService.getByKey("asr_config");
//        if (config == null || config.getConfigValue() == null) {
//            log.info("[SecretMigration] asr_config 配置不存在，跳过迁移");
//            return;
//        }
//
//        try {
//            JSONObject json = JSONUtil.parseObj(config.getConfigValue());
//            JSONArray providers = json.getJSONArray("providers");
//            if (providers == null || providers.isEmpty()) {
//                log.info("[SecretMigration] asr_config 无 provider 数据，跳过迁移");
//                return;
//            }
//
//            int migrated = 0;
//            boolean modified = false;
//            for (int i = 0; i < providers.size(); i++) {
//                JSONObject provider = providers.getJSONObject(i);
//                String providerType = provider.getStr("provider");
//                if (providerType == null) {
//                    continue;
//                }
//
//                Map<String, String> secrets = new HashMap<>();
//                putIfValid(secrets, "apiKey", provider.getStr("apiKey"));
//                putIfValid(secrets, "apiSecret", provider.getStr("apiSecret"));
//                putIfValid(secrets, "appId", provider.getStr("appId"));
//
//                if (!secrets.isEmpty()) {
//                    secretStorageService.saveSecretsBatch("asr_provider", providerType, secrets);
//                    migrated++;
//                    // 从 JSON 中移除敏感字段
//                    provider.remove("apiKey");
//                    provider.remove("apiSecret");
//                    provider.remove("appId");
//                    modified = true;
//                    log.info("[SecretMigration] ASR provider 密钥已迁移并清理，provider={}", providerType);
//                }
//            }
//
//            if (modified) {
//                config.setConfigValue(json.toString());
//                strategyConfigService.updateById(config);
//                log.info("[SecretMigration] asr_config JSON 已清理");
//            }
//
//            log.info("[SecretMigration] asr_config 共迁移 {} 个 provider 的密钥", migrated);
//        } catch (Exception e) {
//            log.error("[SecretMigration] asr_config 密钥迁移失败", e);
//        }
//    }
//
//    private void putIfValid(Map<String, String> map, String key, String value) {
//        if (value != null && !value.isEmpty() && !value.contains("****")) {
//            map.put(key, value);
//        }
//    }
//}
