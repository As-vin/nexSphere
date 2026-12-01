/**
 * @module 设备中心模块
 * @fileName DeviceSessionService
 * @desc 设备会话业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service;

import com.smart.platform.device.domain.entity.DeviceSession;

/**
 * 设备会话 Service 接口
 */
public interface DeviceSessionService {

    /**
     * 根据会话令牌查询会话
     *
     * @param sessionToken 会话令牌
     * @return 会话记录
     */
    DeviceSession getByToken(String sessionToken);

    /**
     * 更新会话记录
     *
     * @param session 会话实体
     */
    void updateSession(DeviceSession session);

    /**
     * 创建新会话
     *
     * @param session 会话实体
     */
    void createSession(DeviceSession session);
}
