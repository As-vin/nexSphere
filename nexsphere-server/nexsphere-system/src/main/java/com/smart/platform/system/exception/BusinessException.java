package com.smart.platform.system.exception;

import lombok.Getter;

/**
 * 业务异常基类
 * <p>
 * 所有业务层面异常均应继承此类（如余额不足、设备离线、库存不足等）。
 * 区别于系统异常（如 NullPointerException），业务异常会被全局异常处理器捕获，
 * 并转换为友好的错误提示返回给前端，不会打印堆栈跟踪（或仅打印警告级别）。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 业务错误码
     * <p>
     * 建议按模块划分错误码段，避免冲突：
     * <ul>
     *   <li>1000-1999：会员模块</li>
     *   <li>2000-2999：设备/IoT模块</li>
     *   <li>3000-3999：支付模块</li>
     *   <li>4000-4999：订单模块</li>
     *   <li>5000-5999：商品模块</li>
     *   <li>9000-9999：系统通用</li>
     * </ul>
     * </p>
     */
    private final Integer code;

    /**
     * 构造业务异常（默认错误码500）
     *
     * @param message 错误描述
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 构造业务异常（指定错误码）
     *
     * @param code    业务错误码
     * @param message 错误描述
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造业务异常（支持原始异常）
     *
     * @param code    业务错误码
     * @param message 错误描述
     * @param cause   原始异常
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
