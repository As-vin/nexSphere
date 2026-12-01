/**
 * @module 设备中心模块
 * @fileName DeviceController
 * @desc 设备档案 REST API 控制器，对外提供设备管理的统一 HTTP 接口
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smart.platform.device.domain.entity.DeviceRecord;
import com.smart.platform.device.dto.DeviceQueryDTO;
import com.smart.platform.device.dto.DeviceSaveDTO;
import com.smart.platform.device.service.DeviceService;
import com.smart.platform.system.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备档案接口控制器
 * <p>
 * 所有接口统一返回 {@link Result} 包装对象，仅使用 GET/POST 两种请求方式（符合系统 API 规范）。
 * 设备中心作为后续可抽离为独立服务的模块，Controller 层保持轻量，只做参数校验和结果封装，
 * 核心业务逻辑下沉至 Service 层。
 * </p>
 */
@RestController
@RequestMapping("/api/v1/device")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    /**
     * @api {GET} /api/v1/device/page 分页查询设备列表
     * @apiName getDevicePage
     * @apiGroup 设备中心
     * @apiDesc 支持按名称模糊查询、按类型/状态筛选的分页列表
     * @param query 查询条件（deviceName/deviceType/subType/status/pageNum/pageSize）
     * @return 分页设备列表
     */
    @GetMapping("/page")
    public Result<IPage<DeviceRecord>> getDevicePage(DeviceQueryDTO query) {
        return Result.success(deviceService.getDevicePage(query));
    }

    /**
     * @api {GET} /api/v1/device/detail/{id} 查询设备详情
     * @apiName getDeviceDetail
     * @apiGroup 设备中心
     * @apiDesc 根据设备ID查询详情，设备不存在时返回业务错误码 2001
     * @param id 设备ID
     * @return 设备详情
     */
    @GetMapping("/detail/{id}")
    public Result<DeviceRecord> getDeviceDetail(@PathVariable Long id) {
        return Result.success(deviceService.getById(id));
    }

    /**
     * @api {POST} /api/v1/device/save 新增设备
     * @apiName saveDevice
     * @apiGroup 设备中心
     * @apiDesc 新增设备档案，系统自动校验 deviceCode 唯一性，默认状态为离线
     * @param dto 设备信息
     * @return 成功提示
     */
    @PostMapping("/save")
    public Result<Void> saveDevice(@RequestBody DeviceSaveDTO dto) {
        deviceService.saveDevice(dto);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/device/update 更新设备
     * @apiName updateDevice
     * @apiGroup 设备中心
     * @apiDesc 更新设备档案，若修改 deviceCode 需重新校验唯一性
     * @param dto 设备信息（必须包含 id）
     * @return 成功提示
     */
    @PostMapping("/update")
    public Result<Void> updateDevice(@RequestBody DeviceSaveDTO dto) {
        deviceService.updateDevice(dto);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/device/delete/{id} 删除设备
     * @apiName deleteDevice
     * @apiGroup 设备中心
     * @apiDesc 逻辑删除设备，在线或忙碌中的设备不可删除
     * @param id 设备ID
     * @return 成功提示
     */
    @PostMapping("/delete/{id}")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/device/updateStatus 更新设备状态
     * @apiName updateDeviceStatus
     * @apiGroup 设备中心
     * @apiDesc 手动更新设备状态（上下线、忙碌、异常），同步更新 lastOnlineTime
     * @param id 设备ID
     * @param status 目标状态（0-离线, 1-在线, 2-忙碌, 3-异常）
     * @return 成功提示
     */
    @PostMapping("/updateStatus")
    public Result<Void> updateDeviceStatus(@RequestParam Long id, @RequestParam Integer status) {
        deviceService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * @api {GET} /api/v1/device/statistics 设备状态统计
     * @apiName getDeviceStatistics
     * @apiGroup 设备中心
     * @apiDesc 统计设备在线/离线/异常/总数，用于设备总览 Dashboard
     * @return 统计结果 key=onlineCount/offlineCount/errorCount/totalCount, value=数量
     */
    @GetMapping("/statistics")
    public Result<Map<String, Long>> getDeviceStatistics() {
        return Result.success(deviceService.getDeviceStatusStatistics());
    }

    /**
     * @api {POST} /api/v1/device/testConnection 测试设备连接
     * @apiName testDeviceConnection
     * @apiGroup 设备中心
     * @apiDesc 根据设备的连接方式和配置参数，尝试测试设备连通性
     * @param id 设备ID
     * @return 测试结果 success=true/false, message=测试详情
     */
    @PostMapping("/testConnection")
    public Result<Map<String, Object>> testDeviceConnection(@RequestParam Long id) {
        return Result.success(deviceService.testConnection(id));
    }
}
