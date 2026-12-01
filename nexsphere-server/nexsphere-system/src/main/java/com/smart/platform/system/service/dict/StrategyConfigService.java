package com.smart.platform.system.service.dict;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.system.domain.entity.strategy.StrategyConfig;

/**
 * 策略配置 Service 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface StrategyConfigService extends IService<StrategyConfig> {

    /**
     * 根据策略键查询策略配置
     *
     * @param strategyKey 策略键
     * @return 策略配置
     */
    StrategyConfig getByKey(String strategyKey);
}
