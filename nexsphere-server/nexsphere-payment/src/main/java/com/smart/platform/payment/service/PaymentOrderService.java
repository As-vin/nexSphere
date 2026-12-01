package com.smart.platform.payment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.payment.domain.entity.PaymentOrder;
import com.smart.platform.payment.dto.CreatePayOrderDTO;

/**
 * 支付订单 Service 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface PaymentOrderService extends IService<PaymentOrder> {

    /**
     * 创建支付订单
     *
     * @param dto 创建参数
     * @return 支付订单号
     */
    String createPayOrder(CreatePayOrderDTO dto);
}
