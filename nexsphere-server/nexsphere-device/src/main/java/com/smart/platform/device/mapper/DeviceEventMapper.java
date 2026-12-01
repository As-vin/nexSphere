/**
 * @module 设备中心模块
 * @fileName DeviceEventMapper
 * @desc 设备事件日志数据访问层，提供 sp_device_event 表的 CRUD 能力
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.device.domain.entity.DeviceEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备事件日志 Mapper 接口
 */
@Mapper
public interface DeviceEventMapper extends BaseMapper<DeviceEvent> {

    /**
     * 查询设备的最近事件列表
     *
     * @param deviceId 设备ID
     * @param limit    查询条数
     * @return 事件列表（按时间倒序）
     */
    @Select("SELECT * FROM sp_device_event WHERE device_id = #{deviceId} AND deleted = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<DeviceEvent> selectRecentByDeviceId(@Param("deviceId") Long deviceId, @Param("limit") Integer limit);
}
