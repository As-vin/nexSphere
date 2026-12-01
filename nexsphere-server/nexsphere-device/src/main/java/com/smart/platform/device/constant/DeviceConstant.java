/**
 * @module 设备中心模块
 * @fileName DeviceConstant
 * @desc 设备中心模块常量定义，包含错误码段、设备类型枚举、连接方式枚举等
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.constant;

/**
 * 设备中心模块常量池
 * <p>
 * 集中管理设备模块所有业务常量，避免魔法值散落各业务类中。
 * 错误码按规范占用 2000-2999 区间，与会员(1000)、支付(3000)等模块隔离。
 * </p>
 */
public final class DeviceConstant {

    private DeviceConstant() {
        // 常量类禁止实例化
    }

    // ==================== 错误码段 (2000-2999) ====================

    /** 设备不存在 */
    public static final int ERR_DEVICE_NOT_FOUND = 2001;
    /** 设备已离线，无法执行操作 */
    public static final int ERR_DEVICE_OFFLINE = 2002;
    /** 设备忙，已有其他会话占用 */
    public static final int ERR_DEVICE_BUSY = 2003;
    /** 设备连接失败 */
    public static final int ERR_DEVICE_CONNECT_FAIL = 2004;
    /** 设备编码重复 */
    public static final int ERR_DEVICE_CODE_DUPLICATE = 2005;
    /** 会话不存在或已过期 */
    public static final int ERR_SESSION_NOT_FOUND = 2011;
    /** 不支持的设备类型或操作 */
    public static final int ERR_UNSUPPORTED_OPERATION = 2012;

    // ==================== 设备主类型 ====================

    /** 空间智控（IoT） */
    public static final String TYPE_IOT = "IOT";
    /** 安防监控 */
    public static final String TYPE_MONITOR = "MONITOR";
    /** 外设 */
    public static final String TYPE_PERIPHERAL = "PERIPHERAL";

    // ==================== 设备子类型 ====================

    /** 照明 */
    public static final String SUB_LIGHT = "LIGHT";
    /** 空调 */
    public static final String SUB_AC = "AC";
    /** 门锁 */
    public static final String SUB_LOCK = "LOCK";
    /** 窗帘 */
    public static final String SUB_CURTAIN = "CURTAIN";
    /** 传感器 */
    public static final String SUB_SENSOR = "SENSOR";
    /** 摄像头 */
    public static final String SUB_CAMERA = "CAMERA";
    /** 网络录像机 */
    public static final String SUB_NVR = "NVR";
    /** 新风空调 */
    public static final String SUB_FRESH_AC = "FRESH_AC";
    /** 智能门窗 */
    public static final String SUB_SMART_DOOR = "SMART_DOOR";
    /** 报警 */
    public static final String SUB_ALARM = "ALARM";
    /** 存储 */
    public static final String SUB_STORAGE = "STORAGE";
    /** 一体机 */
    public static final String SUB_AIO = "AIO";
    /** 收银机 */
    public static final String SUB_CASHIER = "CASHIER";
    /** 小票机 */
    public static final String SUB_TICKET_PRINTER = "TICKET_PRINTER";
    /** 考勤机 */
    public static final String SUB_ATTENDANCE = "ATTENDANCE";
    /** 扫码枪 */
    public static final String SUB_SCANNER = "SCANNER";
    /** 打印机 */
    public static final String SUB_PRINTER = "PRINTER";
    /** 语音播报器 */
    public static final String SUB_SPEAKER = "SPEAKER";
    /** 门禁刷卡器 */
    public static final String SUB_CARD_READER = "CARD_READER";

    // ==================== 连接方式 ====================

    /** USB */
    public static final String CONN_USB = "USB";
    /** 无线网络 */
    public static final String CONN_WIFI = "WIFI";
    /** 蓝牙 */
    public static final String CONN_BT = "BT";
    /** 以太网/局域网 */
    public static final String CONN_NETWORK = "NETWORK";
    /** 串口 */
    public static final String CONN_SERIAL = "Serial";
    /** WebSocket */
    public static final String CONN_WEBSOCKET = "WebSocket";
    /** HTTP/HTTPS */
    public static final String CONN_HTTP = "HTTP";
    /** MQTT */
    public static final String CONN_MQTT = "MQTT";
    /** ONVIF */
    public static final String CONN_ONVIF = "ONVIF";
    /** RTSP */
    public static final String CONN_RTSP = "RTSP";

    // ==================== 设备状态 ====================

    /** 离线 */
    public static final int STATUS_OFFLINE = 0;
    /** 在线 */
    public static final int STATUS_ONLINE = 1;
    /** 异常 */
    public static final int STATUS_ERROR = 2;

    // ==================== 会话类型 ====================

    /** 设备控制 */
    public static final String SESSION_CONTROL = "CONTROL";
    /** 监控预览 */
    public static final String SESSION_MONITOR = "MONITOR";

    // ==================== 会话状态 ====================

    /** 已关闭 */
    public static final int SESSION_CLOSED = 0;
    /** 活跃中 */
    public static final int SESSION_ACTIVE = 1;

    // ==================== 事件类型 ====================

    /** 设备上线 */
    public static final String EVENT_CONNECT = "CONNECT";
    /** 设备离线 */
    public static final String EVENT_DISCONNECT = "DISCONNECT";
    /** 错误告警 */
    public static final String EVENT_ERROR = "ERROR";
    /** 控制指令 */
    public static final String EVENT_COMMAND = "COMMAND";
    /** 状态变更 */
    public static final String EVENT_STATUS_CHANGE = "STATUS_CHANGE";

    // ==================== 事件级别 ====================

    /** 信息 */
    public static final String LEVEL_INFO = "INFO";
    /** 警告 */
    public static final String LEVEL_WARN = "WARN";
    /** 错误 */
    public static final String LEVEL_ERROR = "ERROR";
}
