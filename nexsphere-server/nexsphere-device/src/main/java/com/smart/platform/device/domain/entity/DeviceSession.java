/**
 * @module 设备中心模块
 * @fileName DeviceSession
 * @desc 设备会话实体，对应数据库 sp_device_session 表，记录与设备的每一次交互会话
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备会话实体
 * <p>
 * 管理设备与系统之间的长连接会话，包括屏幕镜像、远程控制、监控预览、文件传输等场景。
 * 会话层的设计使得设备中心可以追踪谁在什么时间通过什么方式操作了哪台设备，
 * 满足审计需求，也为后续计费（如云手机按时长计费）提供数据基础。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_device_session")
public class DeviceSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 关联设备ID（关联 sp_device.id）
     */
    private Long deviceId;

    /**
     * 会话令牌（WebSocket或长连接会话标识）
     * <p>全局唯一，用于前端与后端 WebSocket 建立连接时的身份校验</p>
     */
    private String sessionToken;

    /**
     * 会话类型
     * <p>MIRROR-屏幕镜像, CONTROL-设备控制, MONITOR-监控预览, FILE-文件传输</p>
     */
    private String sessionType;

    /**
     * 会话开始时间
     */
    private LocalDateTime startTime;

    /**
     * 会话结束时间
     * <p>会话正常关闭或异常断开时填充，活跃会话为 null</p>
     */
    private LocalDateTime endTime;

    /**
     * 操作人ID（关联 sys_user.id）
     * <p>记录实际发起操作的系统用户，满足操作审计要求</p>
     */
    private Long operatorId;

    /**
     * 会话状态
     * <p>1-活跃, 0-已关闭</p>
     */
    private Integer status;
}
