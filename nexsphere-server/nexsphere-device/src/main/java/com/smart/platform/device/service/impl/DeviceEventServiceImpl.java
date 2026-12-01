/**
 * @module 设备中心模块
 * @fileName DeviceEventServiceImpl
 * @desc 设备事件日志业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.device.domain.entity.DeviceEvent;
import com.smart.platform.device.mapper.DeviceEventMapper;
import com.smart.platform.device.service.DeviceEventService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备事件日志 Service 实现
 */
@Service
public class DeviceEventServiceImpl extends ServiceImpl<DeviceEventMapper, DeviceEvent> implements DeviceEventService {

    @Override
    public void recordEvent(DeviceEvent event) {
        save(event);
    }

    @Override
    public List<DeviceEvent> getRecentEvents(Long deviceId, Integer limit) {
        return baseMapper.selectRecentByDeviceId(deviceId, limit);
    }
}
