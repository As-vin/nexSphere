package com.smart.platform.system.service.dict.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
import com.smart.platform.system.mapper.dict.StrategyConfigMapper;
import com.smart.platform.system.service.dict.StrategyConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 策略配置 Service 实现类
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class StrategyConfigServiceImpl extends ServiceImpl<StrategyConfigMapper, StrategyConfig> implements StrategyConfigService {

    private final StrategyConfigMapper strategyConfigMapper;

    @Override
    public StrategyConfig getByKey(String strategyKey) {
        return strategyConfigMapper.selectByKey(strategyKey);
    }
}
