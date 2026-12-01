/**
 * @module 设备中心模块
 * @fileName DeviceMapper
 * @desc 设备档案数据访问层，提供 sp_device 表的 CRUD 及自定义查询能力
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.device.domain.entity.DeviceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备档案 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * 自定义 SQL 通过注解方式声明，避免 XML 文件膨胀，保持模块轻量。
 * </p>
 */
@Mapper
public interface DeviceMapper extends BaseMapper<DeviceRecord> {

    /**
     * 根据设备编码查询设备
     *
     * @param deviceCode 设备编码
     * @return 设备记录
     */
    @Select("SELECT * FROM sp_device WHERE device_code = #{deviceCode} AND deleted = 0 LIMIT 1")
    DeviceRecord selectByCode(@Param("deviceCode") String deviceCode);
}
