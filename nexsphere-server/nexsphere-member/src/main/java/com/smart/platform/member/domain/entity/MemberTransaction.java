package com.smart.platform.member.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会员交易流水实体
 * <p>
 * 记录会员每一笔余额变动（充值、消费、退款、赠送），形成完整的审计链条。
 * 与会员余额操作必须在同一数据库事务中完成，确保数据一致性。
 * </p>
 * <p><b>数据库表：</b>{@code sp_member_transaction}</p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_member_transaction")
public class MemberTransaction extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 交易类型：1-充值，2-消费，3-退款，4-赠送
     */
    private Integer type;

    /**
     * 变动金额（正数表示增加，负数表示减少）
     */
    private BigDecimal amount;

    /**
     * 变动前余额
     */
    private BigDecimal balanceBefore;

    /**
     * 变动后余额
     */
    private BigDecimal balanceAfter;

    /**
     * 关联业务订单号
     */
    private String orderNo;

    /**
     * 支付渠道（余额/微信/支付宝等）
     */
    private String payChannel;

    /**
     * 积分变动（正数增加，负数减少）
     */
    private Integer pointsChange;

    /**
     * 交易备注
     */
    private String remark;
}
