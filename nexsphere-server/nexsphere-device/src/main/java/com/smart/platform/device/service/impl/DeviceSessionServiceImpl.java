/**
 * @module 设备中心模块
 * @fileName DeviceSessionServiceImpl
 * @desc 设备会话业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.device.domain.entity.DeviceSession;
import com.smart.platform.device.mapper.DeviceSessionMapper;
import com.smart.platform.device.service.DeviceSessionService;
import org.springframework.stereotype.Service;

/**
 * 设备会话 Service 实现
 */
@Service
public class DeviceSessionServiceImpl extends ServiceImpl<DeviceSessionMapper, DeviceSession> implements DeviceSessionService {

    @Override
    public DeviceSession getByToken(String sessionToken) {
        return baseMapper.selectByToken(sessionToken);
    }

    @Override
    public void updateSession(DeviceSession session) {
        updateById(session);
    }

    @Override
    public void createSession(DeviceSession session) {
        save(session);
    }
}
