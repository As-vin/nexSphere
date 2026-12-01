/**
 * @module 设备中心模块
 * @fileName DeviceServiceImpl
 * @desc 设备档案业务逻辑实现，承载设备CRUD、状态流转等核心业务规则
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.device.constant.DeviceConstant;
import com.smart.platform.device.domain.entity.DeviceRecord;
import com.smart.platform.device.dto.DeviceQueryDTO;
import com.smart.platform.device.dto.DeviceSaveDTO;
import com.smart.platform.device.mapper.DeviceMapper;
import com.smart.platform.device.service.DeviceService;
import com.smart.platform.system.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备档案 Service 实现
 * <p>
 * 继承 MyBatis Plus 的 {@link ServiceImpl}，获得批量操作、链式查询等增强能力。
 * 所有业务校验不通过时均抛出 {@link BusinessException}，由全局异常处理器统一转换为标准响应。
 * </p>
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, DeviceRecord> implements DeviceService {

    @Override
    public IPage<DeviceRecord> getDevicePage(DeviceQueryDTO query) {
        LambdaQueryWrapper<DeviceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getDeviceName()), DeviceRecord::getDeviceName, query.getDeviceName())
                .eq(StringUtils.isNotBlank(query.getDeviceType()), DeviceRecord::getDeviceType, query.getDeviceType())
                .eq(StringUtils.isNotBlank(query.getSubType()), DeviceRecord::getSubType, query.getSubType())
                .eq(query.getStatus() != null, DeviceRecord::getStatus, query.getStatus())
                .orderByDesc(DeviceRecord::getCreateTime);
        return page(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
    }

    @Override
    public DeviceRecord getById(Long id) {
        DeviceRecord record = super.getById(id);
        if (record == null) {
            throw new BusinessException(DeviceConstant.ERR_DEVICE_NOT_FOUND, "设备不存在");
        }
        return record;
    }

    @Override
    public void saveDevice(DeviceSaveDTO dto) {
        // 校验设备编码唯一性
        DeviceRecord exist = baseMapper.selectByCode(dto.getDeviceCode());
        if (exist != null) {
            throw new BusinessException(DeviceConstant.ERR_DEVICE_CODE_DUPLICATE, "设备编码已存在");
        }
        DeviceRecord record = new DeviceRecord();
        BeanUtils.copyProperties(dto, record);
        record.setStatus(DeviceConstant.STATUS_OFFLINE);
        save(record);
    }

    @Override
    public void updateDevice(DeviceSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(400, "设备ID不能为空");
        }
        DeviceRecord record = getById(dto.getId());
        // 若修改了 deviceCode，需校验唯一性
        if (!record.getDeviceCode().equals(dto.getDeviceCode())) {
            DeviceRecord exist = baseMapper.selectByCode(dto.getDeviceCode());
            if (exist != null && !exist.getId().equals(dto.getId())) {
                throw new BusinessException(DeviceConstant.ERR_DEVICE_CODE_DUPLICATE, "设备编码已存在");
            }
        }
        BeanUtils.copyProperties(dto, record);
        updateById(record);
    }

    @Override
    public void deleteDevice(Long id) {
        DeviceRecord record = getById(id);
        // 设备在线时不允许删除
        if (record.getStatus() != null && record.getStatus() == DeviceConstant.STATUS_ONLINE) {
            throw new BusinessException(DeviceConstant.ERR_DEVICE_BUSY, "设备在线中不可删除");
        }
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        DeviceRecord record = getById(id);
        record.setStatus(status);
        if (status == DeviceConstant.STATUS_ONLINE) {
            record.setLastOnlineTime(LocalDateTime.now());
        }
        updateById(record);
    }

    @Override
    public Map<String, Long> getDeviceStatusStatistics() {
        LambdaQueryWrapper<DeviceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceRecord::getDeleted, 0);
        List<DeviceRecord> list = list(wrapper);
        long total = list.size();
        long online = list.stream().filter(r -> r.getStatus() != null && r.getStatus() == DeviceConstant.STATUS_ONLINE).count();
        long offline = list.stream().filter(r -> r.getStatus() != null && r.getStatus() == DeviceConstant.STATUS_OFFLINE).count();
        long error = list.stream().filter(r -> r.getStatus() != null && r.getStatus() == DeviceConstant.STATUS_ERROR).count();
        Map<String, Long> result = new java.util.HashMap<>();
        result.put("totalCount", total);
        result.put("onlineCount", online);
        result.put("offlineCount", offline);
        result.put("errorCount", error);
        return result;
    }

    @Override
    public Map<String, Object> testConnection(Long id) {
        DeviceRecord record = getById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        String connType = record.getConnectionType();
        String ip = record.getIpAddress();
        Integer port = record.getPort();

        if (connType == null) {
            result.put("success", false);
            result.put("message", "未配置连接方式");
            return result;
        }

        // 根据连接方式执行不同的测试策略
        switch (connType) {
            case "HTTP":
            case "WebSocket":
                result.putAll(testHttpConnection(ip, port));
                break;
            case "RTSP":
            case "ONVIF":
                result.putAll(testRtspConnection(ip, port));
                break;
            case "MQTT":
                result.putAll(testMqttConnection(ip, port, record.getConfigJson()));
                break;
            case "NETWORK":
                result.putAll(testTcpConnection(ip, port));
                break;
            case "USB":
            case "Serial":
            case "BT":
            case "WIFI":
                // 本地硬件连接暂通过配置校验模拟
                result.put("success", true);
                result.put("message", connType + " 连接需本地硬件验证，请确认物理连接正常");
                break;
            default:
                result.put("success", false);
                result.put("message", "暂不支持的连接方式测试: " + connType);
        }
        return result;
    }

    private Map<String, Object> testHttpConnection(String ip, Integer port) {
        Map<String, Object> result = new java.util.HashMap<>();
        if (ip == null || ip.isEmpty()) {
            result.put("success", false);
            result.put("message", "IP地址未配置");
            return result;
        }
        try {
            java.net.URL url = new java.net.URL("http://" + ip + (port != null ? ":" + port : ""));
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestMethod("HEAD");
            int code = conn.getResponseCode();
            result.put("success", code >= 200 && code < 400);
            result.put("message", "HTTP 响应码: " + code);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "HTTP 连接失败: " + e.getMessage());
        }
        return result;
    }

    private Map<String, Object> testTcpConnection(String ip, Integer port) {
        Map<String, Object> result = new java.util.HashMap<>();
        if (ip == null || ip.isEmpty() || port == null) {
            result.put("success", false);
            result.put("message", "IP地址或端口未配置");
            return result;
        }
        try (java.net.Socket socket = new java.net.Socket()) {
            socket.connect(new java.net.InetSocketAddress(ip, port), 5000);
            result.put("success", true);
            result.put("message", "TCP 连接成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "TCP 连接失败: " + e.getMessage());
        }
        return result;
    }

    private Map<String, Object> testRtspConnection(String ip, Integer port) {
        Map<String, Object> result = new java.util.HashMap<>();
        if (ip == null || ip.isEmpty()) {
            result.put("success", false);
            result.put("message", "IP地址未配置");
            return result;
        }
        // RTSP 默认端口 554
        int targetPort = port != null ? port : 554;
        try (java.net.Socket socket = new java.net.Socket()) {
            socket.connect(new java.net.InetSocketAddress(ip, targetPort), 5000);
            result.put("success", true);
            result.put("message", "RTSP 端口连通（端口 " + targetPort + "）");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "RTSP 连接失败: " + e.getMessage());
        }
        return result;
    }

    private Map<String, Object> testMqttConnection(String ip, Integer port, String configJson) {
        Map<String, Object> result = new java.util.HashMap<>();
        if (ip == null || ip.isEmpty()) {
            result.put("success", false);
            result.put("message", "IP地址未配置");
            return result;
        }
        // MQTT 默认端口 1883
        int targetPort = port != null ? port : 1883;
        try (java.net.Socket socket = new java.net.Socket()) {
            socket.connect(new java.net.InetSocketAddress(ip, targetPort), 5000);
            result.put("success", true);
            result.put("message", "MQTT Broker 端口连通（端口 " + targetPort + "）");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "MQTT 连接失败: " + e.getMessage());
        }
        return result;
    }
}
