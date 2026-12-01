package com.smart.platform.system.controller.dict;

import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.dict.StrategyConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;

/**
 * 策略配置 Controller
 * <p>
 * 提供策略配置的增删改查接口。
 * 敏感密钥已迁移至 sp_secret_storage 独立加密表，本接口不再处理密钥脱敏/恢复逻辑。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/strategy")
@RequiredArgsConstructor
public class StrategyConfigController {

    private final StrategyConfigService strategyConfigService;

    /**
     * 查询全部策略配置（按分类和排序权重排序）
     */
    @GetMapping("/list")
    public Result<List<StrategyConfig>> list() {
        List<StrategyConfig> list = strategyConfigService.lambdaQuery()
            .eq(StrategyConfig::getStatus, 1)
            .orderByAsc(StrategyConfig::getCategory)
            .orderByAsc(StrategyConfig::getSort)
            .list();
        return Result.success(list);
    }

    /**
     * 根据策略键查询配置
     */
    @GetMapping("/{strategyKey}")
    public Result<StrategyConfig> getByKey(@PathVariable String strategyKey) {
        StrategyConfig config = strategyConfigService.getByKey(strategyKey);
        return Result.success(config);
    }

    /**
     * 新增策略配置
     */
    @PostMapping
    public Result<StrategyConfig> save(@RequestBody StrategyConfig config) {
        strategyConfigService.save(config);
        return Result.success(config);
    }

    /**
     * 更新策略配置
     */
    @PostMapping("/update")
    public Result<Void> update(@RequestBody StrategyConfig config) {
        strategyConfigService.updateById(config);
        return Result.success();
    }

    /**
     * 批量更新策略配置（仅保存变更项）
     */
    @PostMapping("/batch-update")
    public Result<Void> batchUpdate(@RequestBody List<StrategyConfig> configs) {
        if (configs == null || configs.isEmpty()) {
            return Result.success();
        }
        List<StrategyConfig> toUpdate = new ArrayList<>();
        for (StrategyConfig cfg : configs) {
            if (cfg.getId() != null) {
                toUpdate.add(cfg);
            } else {
                strategyConfigService.save(cfg);
            }
        }
        if (!toUpdate.isEmpty()) {
            strategyConfigService.updateBatchById(toUpdate);
        }
        return Result.success();
    }

    /**
     * 删除策略配置（逻辑删除）
     */
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        strategyConfigService.removeById(id);
        return Result.success();
    }
}
