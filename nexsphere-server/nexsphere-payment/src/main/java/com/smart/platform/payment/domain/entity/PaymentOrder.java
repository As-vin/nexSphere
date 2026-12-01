package com.smart.platform.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单实体
 * <p>
 * 记录每一次支付请求的完整生命周期，包括创建、支付、关闭、退款等状态流转。
 * 支付订单与业务订单（如商品订单、房间订单）通过 {@code bizOrderNo} 关联。
 * </p>
 * <p><b>幂等性设计：</b></p>
 * <p>
 * 每个支付请求携带唯一的 {@code idempotentKey}，系统通过该键确保同一笔业务订单
 * 不会重复创建支付单，防止用户重复支付。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_payment_order")
public class PaymentOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 支付订单号（系统生成，唯一）
     */
    private String orderNo;

    /**
     * 业务订单号（关联的商品/房间订单）
     */
    private String bizOrderNo;

    /**
     * 支付渠道：WECHAT/ALIPAY/DCEP/NFC/FACE/BALANCE
     */
    private String payChannel;

    /**
     * 支付方式细分（如 WECHAT_JSAPI、WECHAT_NATIVE、ALIPAY_QR 等）
     */
    private String payType;

    /**
     * 订单金额（单位：元）
     */
    private BigDecimal amount;

    /**
     * 实付金额（可能因优惠、折扣与订单金额不同）
     */
    private BigDecimal actualAmount;

    /**
     * 状态：0-待支付，1-已支付，2-已关闭，3-已退款
     */
    private Integer status;

    /**
     * 第三方支付流水号（微信/支付宝回调时填充）
     */
    private String thirdTradeNo;

    /**
     * 支付完成时间
     */
    private LocalDateTime payTime;

    /**
     * 付款人标识（微信OpenID/支付宝UID等）
     */
    private String payerId;

    /**
     * 幂等键（防止重复创建支付单）
     */
    private String idempotentKey;

    /**
     * 备注
     */
    private String remark;
}
