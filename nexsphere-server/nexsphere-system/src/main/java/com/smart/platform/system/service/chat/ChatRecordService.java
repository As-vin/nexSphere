package com.smart.platform.system.service.chat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.system.domain.entity.chat.ChatRecord;

import java.util.List;

/**
 * 智能对话记录 Service 接口
 *
 * @author Smart Platform Team
 * @since 1.8.0
 */
public interface ChatRecordService extends IService<ChatRecord> {

    /**
     * 根据会话ID查询对话记录
     *
     * @param sessionId 会话ID
     * @return 对话记录列表
     */
    List<ChatRecord> getBySessionId(String sessionId);

    /**
     * 批量保存对话记录
     *
     * @param records 对话记录列表
     * @return 是否保存成功
     */
    boolean batchSave(List<ChatRecord> records);
}
