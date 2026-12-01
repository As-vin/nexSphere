package com.smart.platform.system.service.chat.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.domain.entity.chat.ChatRecord;
import com.smart.platform.system.mapper.chat.ChatRecordMapper;
import com.smart.platform.system.service.chat.ChatRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 智能对话记录 Service 实现类
 *
 * @author Smart Platform Team
 * @since 1.8.0
 */
@Service
@RequiredArgsConstructor
public class ChatRecordServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord> implements ChatRecordService {

    private final ChatRecordMapper chatRecordMapper;

    @Override
    public List<ChatRecord> getBySessionId(String sessionId) {
        return chatRecordMapper.selectBySessionId(sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSave(List<ChatRecord> records) {
        if (records == null || records.isEmpty()) {
            return true;
        }
        return saveBatch(records);
    }
}
