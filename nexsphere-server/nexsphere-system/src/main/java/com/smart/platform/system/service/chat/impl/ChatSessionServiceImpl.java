package com.smart.platform.system.service.chat.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.domain.entity.chat.ChatSession;
import com.smart.platform.system.mapper.chat.ChatSessionMapper;
import com.smart.platform.system.service.chat.ChatSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 智能对话会话 Service 实现类
 *
 * @author Smart Platform Team
 * @since 2.6.0
 */
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {

    private final ChatSessionMapper chatSessionMapper;

    @Override
    public List<ChatSession> getByUserId(Long userId, int limit) {
        return chatSessionMapper.selectByUserId(userId, limit);
    }

    @Override
    public ChatSession getBySessionId(String sessionId) {
        return chatSessionMapper.selectBySessionId(sessionId);
    }

    @Override
    public boolean saveOrUpdateSession(ChatSession session) {
        if (session == null || session.getSessionId() == null) {
            return false;
        }
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getSessionId, session.getSessionId());
        ChatSession existing = getOne(wrapper);
        if (existing != null) {
            session.setId(existing.getId());
            return updateById(session);
        }
        return save(session);
    }
}
