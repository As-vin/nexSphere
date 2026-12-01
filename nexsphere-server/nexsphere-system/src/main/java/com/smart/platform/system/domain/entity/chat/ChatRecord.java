package com.smart.platform.system.domain.entity.chat;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 智能对话记录实体
 * <p>
 * 存储用户与智能助手（Ky）的对话记录，支持按会话维度查询。
 * 同一次登录期间的所有对话共享同一个 sessionId，退出登录时批量持久化。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.8.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_chat_record")
public class ChatRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（关联sp_staff.id，逻辑外键）
     */
    private Long userId;

    /**
     * 会话ID（同一次登录期间标识，UUID格式）
     */
    private String sessionId;

    /**
     * 角色：SYSTEM-系统（Ky），USER-用户
     */
    private String role;

    /**
     * 对话内容
     */
    private String content;

    /**
     * 功能类型（扩展字段，标记本次对话触发的功能类型）
     * 如：QUERY_MEMBER、CHANGE_THEME、NAVIGATE 等
     */
    private String functionType;

    /**
     * 扩展数据（JSON格式，存储功能执行结果、额外参数等）
     */
    private String extraData;
}
