package com.smart.platform.system.mapper.chat;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.chat.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 智能对话会话 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 2.6.0
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    /**
     * 根据用户ID查询历史会话列表（按开始时间倒序）
     *
     * @param userId 用户ID
     * @param limit  限制条数
     * @return 会话列表
     */
    @Select("SELECT * FROM sp_chat_session " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "ORDER BY start_time DESC " +
            "LIMIT #{limit}")
    List<ChatSession> selectByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 根据会话ID查询会话
     *
     * @param sessionId 会话ID
     * @return 会话对象
     */
    @Select("SELECT * FROM sp_chat_session " +
            "WHERE session_id = #{sessionId} AND deleted = 0 " +
            "LIMIT 1")
    ChatSession selectBySessionId(@Param("sessionId") String sessionId);
}
