/**
 * @module 设备中心模块
 * @fileName DeviceQueryDTO
 * @desc 设备档案查询条件传输对象，用于分页列表查询的参数校验与传递
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.dto;

import com.smart.platform.system.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备档案分页查询条件
 * <p>
 * 支持按设备名称模糊查询、按主类型/子类型筛选、按状态筛选。
 * 继承 {@link PageDTO} 自动获得分页参数（pageNum、pageSize）。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeviceQueryDTO extends PageDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 设备名称（模糊匹配）
     */
    private String deviceName;

    /**
     * 设备主类型：MOBILE/IOT/MEDIA/PERIPHERAL
     */
    private String deviceType;

    /**
     * 设备子类型：PHONE/LIGHT/AC/LOCK 等
     */
    private String subType;

    /**
     * 设备状态：0-离线, 1-在线, 2-忙碌, 3-异常
     */
    private Integer status;

}
