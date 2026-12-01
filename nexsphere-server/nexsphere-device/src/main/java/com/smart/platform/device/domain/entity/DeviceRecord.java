/**
 * @module 设备中心模块
 * @fileName DeviceRecord
 * @desc 设备档案实体，对应数据库 sp_device 表，存储所有接入系统的硬件设备基础信息
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备档案实体
 * <p>
 * 统一归集移动终端、空间智控、音视频、外设四大能力域的设备元数据。
 * 通过 device_type + sub_type 组合标识设备分类，通过 config_json 存储各类设备的个性化配置，
 * 实现同一套表结构支撑异构设备的管理，便于后续抽离为独立硬件中台服务时直接复用。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_device")
public class DeviceRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 设备名称（用户自定义或自动识别）
     * <p>如：大厅主灯、iPhone 15 Pro、前台扫码枪</p>
     */
    private String deviceName;

    /**
     * 设备唯一编码（业务标识）
     * <p>可以是硬件序列号、MAC地址、用户自定义编号等，全局唯一</p>
     */
    private String deviceCode;

    /**
     * 设备主类型
     * <p>MOBILE-移动终端, IOT-空间智控, MEDIA-音视频, PERIPHERAL-外设</p>
     */
    private String deviceType;

    /**
     * 设备子类型
     * <p>LIGHT/AC/LOCK/CURTAIN/SENSOR/CAMERA/NVR/SCANNER/PRINTER/PC/SPEAKER/CARD_READER 等</p>
     */
    private String subType;

    /**
     * 连接方式
     * <p>USB/WIFI/BT/ADB/NETWORK/Serial/WebSocket/HTTP/MQTT/ONVIF/RTSP</p>
     */
    private String connectionType;

    /**
     * 设备状态
     * <p>0-离线, 1-在线, 2-忙碌, 3-异常</p>
     */
    private Integer status;

    /**
     * 设备IP地址（网络设备适用）
     */
    private String ipAddress;

    /**
     * 设备端口号
     */
    private Integer port;

    /**
     * 硬件序列号或设备标识符
     */
    private String serialNo;

    /**
     * 设备配置参数（JSON格式）
     * <p>
     * 存储各类设备的个性化配置，如灯光的亮度/色温、摄像头的码率/帧率、
     * 手机的投屏分辨率等。采用 JSON 可避免频繁 DDL 变更，提升扩展性。
     * </p>
     */
    private String configJson;

    /**
     * 最后一次在线时间
     * <p>用于判断设备心跳超时，辅助离线状态切换</p>
     */
    private java.time.LocalDateTime lastOnlineTime;
}
