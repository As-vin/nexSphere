package com.smart.platform.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.payment.domain.entity.PaymentOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付订单 Mapper
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {
}
