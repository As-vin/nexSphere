package com.smart.platform.system.exception;

/**
 * 会员余额不足异常
 * <p>
 * 当会员进行消费或扣费时，若余额不足以支付订单金额，抛出此异常。
 * 错误码：1001（归属会员模块错误段）
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public class BalanceNotEnoughException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 余额不足异常固定错误码
     */
    public static final int ERROR_CODE = 1001;

    /**
     * 构造余额不足异常
     *
     * @param message 异常描述，建议包含当前余额与所需金额，如"余额不足，当前余额：50.00元"
     */
    public BalanceNotEnoughException(String message) {
        super(ERROR_CODE, message);
    }
}
