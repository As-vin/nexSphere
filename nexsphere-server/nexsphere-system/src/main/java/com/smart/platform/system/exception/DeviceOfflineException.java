package com.smart.platform.system.exception;

/**
 * 设备离线异常
 * <p>
 * 当对智能设备（门锁、空调、灯光、摄像头等）下发控制指令时，
 * 若设备处于离线状态或网关通信超时，抛出此异常。
 * 错误码：2001（归属设备/IoT模块错误段）
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public class DeviceOfflineException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 设备离线异常固定错误码
     */
    public static final int ERROR_CODE = 2001;

    /**
     * 构造设备离线异常
     *
     * @param message 异常描述，建议包含设备编号，如"门锁[SN123456]已离线，无法控制"
     */
    public DeviceOfflineException(String message) {
        super(ERROR_CODE, message);
    }
}
