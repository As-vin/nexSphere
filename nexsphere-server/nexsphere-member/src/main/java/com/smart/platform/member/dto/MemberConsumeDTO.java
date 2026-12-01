package com.smart.platform.member.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员消费扣费请求 DTO
 * <p>
 * 用于会员余额消费接口的入参封装。
 * 扣费操作必须使用数据库乐观锁/原子操作，防止并发导致超扣。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class MemberConsumeDTO {

    /**
     * 会员ID
     */
    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    /**
     * 消费金额（单位：元）
     */
    @NotNull(message = "消费金额不能为空")
    @DecimalMin(value = "0.01", message = "消费金额必须大于0")
    private BigDecimal amount;

    /**
     * 关联订单号（用于追溯）
     */
    private String orderNo;

    /**
     * 交易备注
     */
    private String remark;
}
