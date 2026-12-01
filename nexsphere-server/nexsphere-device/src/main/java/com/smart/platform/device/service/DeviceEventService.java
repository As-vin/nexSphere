/**
 * @module 设备中心模块
 * @fileName DeviceEventService
 * @desc 设备事件日志业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service;

import com.smart.platform.device.domain.entity.DeviceEvent;

import java.util.List;

/**
 * 设备事件日志 Service 接口
 */
public interface DeviceEventService {

    /**
     * 记录设备事件
     *
     * @param event 事件实体
     */
    void recordEvent(DeviceEvent event);

    /**
     * 查询设备的最近事件
     *
     * @param deviceId 设备ID
     * @param limit    条数限制
     * @return 事件列表
     */
    List<DeviceEvent> getRecentEvents(Long deviceId, Integer limit);
}
