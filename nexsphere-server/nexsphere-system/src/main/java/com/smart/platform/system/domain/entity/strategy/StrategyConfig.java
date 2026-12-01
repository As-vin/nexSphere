package com.smart.platform.system.domain.entity.strategy;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 策略配置实体
 * <p>
 * 存储业务策略规则配置，如会员编号规则、等级策略、颜色策略、功能开关等。
 * 配置值以 JSON 格式存储，根据 strategyType 解析为不同结构。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_strategy_config")
public class StrategyConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 策略键（全局唯一，如 member_no_rule）
     */
    private String strategyKey;

    /**
     * 策略名称（展示用）
     */
    private String strategyName;

    /**
     * 策略类型：RULE-规则, SWITCH-开关, COLOR-颜色, LEVEL-等级
     */
    private String strategyType;

    /**
     * 策略分类：MEMBER-会员, PAYMENT-支付, DEVICE-设备, SYSTEM-系统
     */
    private String category;

    /**
     * 排序权重（越小越靠前）
     */
    private Integer sort;

    /**
     * 策略配置值（JSON 格式，根据类型存储不同结构）
     */
    private String configValue;

    /**
     * 策略说明
     */
    private String description;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
}
