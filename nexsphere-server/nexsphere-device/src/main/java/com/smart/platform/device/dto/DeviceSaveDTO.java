/**
 * @module 设备中心模块
 * @fileName DeviceSaveDTO
 * @desc 设备新增/编辑数据传输对象，用于 Controller 接收前端表单参数
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 设备保存/更新请求参数
 * <p>
 * 新增与编辑共用此 DTO，编辑时由前端传递 id 字段。
 * configJson 允许前端以 JSON 字符串形式传入各类设备的个性化配置。
 * </p>
 */
@Data
public class DeviceSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备ID（编辑时必填，新增时为空）
     */
    private Long id;

    /**
     * 设备名称（必填）
     */
    private String deviceName;

    /**
     * 设备唯一编码（必填，全局唯一）
     */
    private String deviceCode;

    /**
     * 设备主类型（必填）
     */
    private String deviceType;

    /**
     * 设备子类型
     */
    private String subType;

    /**
     * 连接方式
     */
    private String connectionType;

    /**
     * 设备IP地址
     */
    private String ipAddress;

    /**
     * 设备端口号
     */
    private Integer port;

    /**
     * 硬件序列号
     */
    private String serialNo;

    /**
     * 设备配置参数（JSON字符串）
     */
    private String configJson;
}
