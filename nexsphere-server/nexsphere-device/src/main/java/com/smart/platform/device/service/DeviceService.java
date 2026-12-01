/**
 * @module 设备中心模块
 * @fileName DeviceService
 * @desc 设备档案业务逻辑接口，定义设备全生命周期管理能力
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smart.platform.device.domain.entity.DeviceRecord;
import com.smart.platform.device.dto.DeviceQueryDTO;
import com.smart.platform.device.dto.DeviceSaveDTO;

import java.util.List;

/**
 * 设备档案 Service 接口
 * <p>
 * 作为设备中心的核心业务门面，对外提供设备 CRUD、状态管理等能力。
 * 实现设备控制逻辑完全收敛于 device 模块，便于后续整体抽离为独立服务。
 * </p>
 */
public interface DeviceService {

    /**
     * 分页查询设备列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    IPage<DeviceRecord> getDevicePage(DeviceQueryDTO query);

    /**
     * 根据ID查询设备详情
     *
     * @param id 设备ID
     * @return 设备详情
     */
    DeviceRecord getById(Long id);

    /**
     * 新增设备
     *
     * @param dto 设备信息
     */
    void saveDevice(DeviceSaveDTO dto);

    /**
     * 更新设备
     *
     * @param dto 设备信息
     */
    void updateDevice(DeviceSaveDTO dto);

    /**
     * 删除设备（逻辑删除）
     *
     * @param id 设备ID
     */
    void deleteDevice(Long id);

    /**
     * 更新设备状态
     *
     * @param id     设备ID
     * @param status 目标状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取设备状态统计数量
     *
     * @return 统计结果 key=onlineCount/offlineCount/errorCount/totalCount, value=数量
     */
    java.util.Map<String, Long> getDeviceStatusStatistics();

    /**
     * 测试设备连接
     * <p>根据设备的连接方式和配置参数，尝试测试设备连通性</p>
     *
     * @param id 设备ID
     * @return 测试结果 success=true/false, message=测试详情
     */
    java.util.Map<String, Object> testConnection(Long id);
}
