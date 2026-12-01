package com.smart.platform.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建支付订单请求 DTO
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class CreatePayOrderDTO {

    @NotBlank(message = "业务订单号不能为空")
    private String bizOrderNo;

    @NotBlank(message = "支付渠道不能为空")
    private String payChannel;

    private String payType;

    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0")
    private BigDecimal amount;

    private String remark;
}
