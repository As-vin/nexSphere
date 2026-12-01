package com.smart.platform.system.mapper.chat;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.chat.ChatRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 智能对话记录 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.8.0
 */
@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {

    /**
     * 根据会话ID查询对话记录（按时间正序）
     *
     * @param sessionId 会话ID
     * @return 对话记录列表
     */
    @Select("SELECT * FROM sp_chat_record " +
            "WHERE session_id = #{sessionId} AND deleted = 0 " +
            "ORDER BY create_time ASC")
    List<ChatRecord> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据用户ID查询最近的会话ID列表（用于历史查询扩展）
     *
     * @param userId 用户ID
     * @param limit  限制条数
     * @return 会话ID列表
     */
    @Select("SELECT DISTINCT session_id FROM sp_chat_record " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<String> selectRecentSessionIds(@Param("userId") Long userId, @Param("limit") int limit);
}
