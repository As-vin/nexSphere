package com.smart.platform.payment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.annotation.Idempotent;
import com.smart.platform.common.util.SnowflakeIdUtil;
import com.smart.platform.payment.domain.entity.PaymentOrder;
import com.smart.platform.payment.dto.CreatePayOrderDTO;
import com.smart.platform.payment.mapper.PaymentOrderMapper;
import com.smart.platform.payment.service.PaymentOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 支付订单 Service 实现
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrderServiceImpl extends ServiceImpl<PaymentOrderMapper, PaymentOrder>
        implements PaymentOrderService {

    private final PaymentOrderMapper paymentOrderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Idempotent(key = "payment:create", expireSeconds = 60)
    public String createPayOrder(CreatePayOrderDTO dto) {
        log.info("[支付订单] 创建支付单，bizOrderNo={}，channel={}，amount={}",
                dto.getBizOrderNo(), dto.getPayChannel(), dto.getAmount());

        String orderNo = "PAY" + SnowflakeIdUtil.nextId();

        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(orderNo);
        order.setBizOrderNo(dto.getBizOrderNo());
        order.setPayChannel(dto.getPayChannel());
        order.setPayType(dto.getPayType());
        order.setAmount(dto.getAmount());
        order.setActualAmount(dto.getAmount());
        order.setStatus(0);
        order.setIdempotentKey(dto.getBizOrderNo() + ":" + dto.getPayChannel());
        order.setRemark(dto.getRemark());

        paymentOrderMapper.insert(order);

        log.info("[支付订单] 创建完成，orderNo={}", orderNo);
        return orderNo;
    }
}
