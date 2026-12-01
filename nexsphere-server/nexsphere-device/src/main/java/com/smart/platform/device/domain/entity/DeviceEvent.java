/**
 * @module 设备中心模块
 * @fileName DeviceEvent
 * @desc 设备事件日志实体，对应数据库 sp_device_event 表，记录设备全生命周期内的关键事件
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备事件日志实体
 * <p>
 * 作为设备中心的审计与运维数据来源，记录每一次上下线、错误告警、控制指令、状态变更。
 * 与设备会话表互补：会话表追踪"谁在操作"，事件表追踪"设备发生了什么"。
 * 后续可基于此表实现设备告警通知、故障统计、运维报表等功能。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_device_event")
public class DeviceEvent extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 关联设备ID（关联 sp_device.id）
     */
    private Long deviceId;

    /**
     * 事件类型
     * <p>CONNECT/DISCONNECT/ERROR/COMMAND/STATUS_CHANGE</p>
     */
    private String eventType;

    /**
     * 事件级别
     * <p>INFO-普通信息, WARN-警告需关注, ERROR-错误需处理</p>
     */
    private String eventLevel;

    /**
     * 事件内容描述
     * <p>如断开原因、错误堆栈摘要、命令详情、状态变更前后值等</p>
     */
    private String eventContent;
}
