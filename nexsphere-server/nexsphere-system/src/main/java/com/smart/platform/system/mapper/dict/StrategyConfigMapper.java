package com.smart.platform.system.mapper.dict;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 策略配置 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface StrategyConfigMapper extends BaseMapper<StrategyConfig> {

    /**
     * 根据策略键查询启用的策略配置
     *
     * @param strategyKey 策略键
     * @return 策略配置
     */
    @Select("SELECT * FROM sp_strategy_config " +
            "WHERE strategy_key = #{strategyKey} AND status = 1 AND deleted = 0 " +
            "LIMIT 1")
    StrategyConfig selectByKey(@Param("strategyKey") String strategyKey);
}
