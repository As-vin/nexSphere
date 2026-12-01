package com.smart.platform.system.service.chat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.system.domain.entity.chat.ChatSession;

import java.util.List;

/**
 * 智能对话会话 Service 接口
 *
 * @author Smart Platform Team
 * @since 2.6.0
 */
public interface ChatSessionService extends IService<ChatSession> {

    /**
     * 根据用户ID查询历史会话列表
     *
     * @param userId 用户ID
     * @param limit  限制条数
     * @return 会话列表
     */
    List<ChatSession> getByUserId(Long userId, int limit);

    /**
     * 根据会话ID查询会话
     *
     * @param sessionId 会话ID
     * @return 会话对象
     */
    ChatSession getBySessionId(String sessionId);

    /**
     * 保存或更新会话（根据session_id判断）
     *
     * @param session 会话对象
     * @return 是否成功
     */
    boolean saveOrUpdateSession(ChatSession session);
}
