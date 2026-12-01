package com.smart.platform.payment.controller;

import com.smart.platform.system.result.Result;
import com.smart.platform.payment.dto.CreatePayOrderDTO;
import com.smart.platform.payment.service.PaymentOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 支付管理 Controller
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentOrderService paymentOrderService;

    @PostMapping("/create")
    public Result<String> createPayOrder(@Valid @RequestBody CreatePayOrderDTO dto) {
        log.info("[PaymentController] 创建支付订单，bizOrderNo={}", dto.getBizOrderNo());
        String orderNo = paymentOrderService.createPayOrder(dto);
        return Result.success(orderNo);
    }
}
