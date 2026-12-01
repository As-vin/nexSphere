/**
 * @module 设备中心模块
 * @fileName DeviceSessionMapper
 * @desc 设备会话数据访问层，提供 sp_device_session 表的 CRUD 能力
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.device.domain.entity.DeviceSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备会话 Mapper 接口
 */
@Mapper
public interface DeviceSessionMapper extends BaseMapper<DeviceSession> {

    /**
     * 查询设备的活跃会话列表
     *
     * @param deviceId 设备ID
     * @return 活跃会话列表
     */
    @Select("SELECT * FROM sp_device_session WHERE device_id = #{deviceId} AND status = 1 AND deleted = 0")
    List<DeviceSession> selectActiveByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 根据会话令牌查询会话
     *
     * @param sessionToken 会话令牌
     * @return 会话记录
     */
    @Select("SELECT * FROM sp_device_session WHERE session_token = #{sessionToken} AND deleted = 0 LIMIT 1")
    DeviceSession selectByToken(@Param("sessionToken") String sessionToken);
}
