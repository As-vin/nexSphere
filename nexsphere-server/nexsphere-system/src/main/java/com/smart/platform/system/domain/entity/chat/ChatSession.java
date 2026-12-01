package com.smart.platform.system.domain.entity.chat;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 智能对话会话实体
 * <p>
 * 会话维度表，管理一次完整对话的元信息。
 * 与 {@link ChatRecord} 一对多关联，通过 {@code sessionId} 关联。
 * </p>
 *
 * @author Smart Platform Team
 * @since 2.6.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_chat_session")
public class ChatSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 会话ID（与sp_chat_record.session_id一致，业务唯一标识）
     */
    private String sessionId;

    /**
     * 用户ID（关联sp_staff.id，逻辑外键）
     */
    private Long userId;

    /**
     * 会话标题（自动提取用户第一句话，用于历史列表展示）
     */
    private String title;

    /**
     * 消息条数
     */
    private Integer messageCount;

    /**
     * 会话开始时间
     */
    private LocalDateTime startTime;

    /**
     * 会话结束时间（退出登录或关闭对话时更新）
     */
    private LocalDateTime endTime;
}
