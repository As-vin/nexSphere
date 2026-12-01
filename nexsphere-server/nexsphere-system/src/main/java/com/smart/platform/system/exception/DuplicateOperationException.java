package com.smart.platform.system.exception;

/**
 * 重复操作异常（幂等性校验失败）
 * <p>
 * 当同一笔支付、充值、核销等操作在短时间内被重复提交时，
 * 由幂等拦截器抛出此异常，防止数据重复处理。
 * 错误码：9001（归属系统通用错误段）
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public class DuplicateOperationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 重复操作异常固定错误码
     */
    public static final int ERROR_CODE = 9001;

    /**
     * 构造重复操作异常
     *
     * @param message 异常描述
     */
    public DuplicateOperationException(String message) {
        super(ERROR_CODE, message);
    }
}
