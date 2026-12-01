package com.smart.platform.member.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员充值请求 DTO
 * <p>
 * 用于会员余额充值接口的入参封装。
 * 严禁直接使用 {@link com.smart.platform.member.domain.entity.Member} 实体作为 Controller 参数，
 * 以防止恶意注入不期望更新的字段（如直接修改 totalConsume）。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class MemberRechargeDTO {

    /**
     * 会员ID
     */
    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    /**
     * 充值金额（单位：元）
     * <p>必须大于0，使用 {@link DecimalMin} 校验最小值</p>
     */
    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额必须大于0")
    private BigDecimal amount;

    /**
     * 赠送金额（单位：元，可选）
     * <p>如充100送10，此字段为10</p>
     */
    @DecimalMin(value = "0.00", message = "赠送金额不能为负数")
    private BigDecimal giftAmount;

    /**
     * 支付方式
     * @see com.smart.platform.system.constant.CommonConstant.Payment
     */
    @NotBlank(message = "支付方式不能为空")
    private String payType;

    /**
     * 交易备注
     */
    private String remark;
}
