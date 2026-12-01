package com.smart.platform.system.controller.chat;

import com.smart.platform.system.domain.entity.chat.ChatRecord;
import com.smart.platform.system.domain.entity.chat.ChatSession;
import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.chat.ChatRecordService;
import com.smart.platform.system.service.chat.ChatSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 智能对话记录 Controller
 * <p>
 * 提供对话记录的保存和查询接口。
 * 所有接口仅支持 GET 和 POST 请求方式。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.8.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatRecordService chatRecordService;
    private final ChatSessionService chatSessionService;

    /**
     * 查询当前用户的历史会话列表
     *
     * @param userId 用户ID
     * @param limit  限制条数（默认20）
     * @return 会话列表
     */
    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessions(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        log.info("[ChatController] 查询历史会话列表，userId={}，limit={}", userId, limit);
        List<ChatSession> list = chatSessionService.getByUserId(userId, limit);
        return Result.success(list);
    }

    /**
     * 根据会话ID查询对话记录
     *
     * @param sessionId 会话ID
     * @return 对话记录列表
     */
    @GetMapping("/history")
    public Result<List<ChatRecord>> getHistory(@RequestParam String sessionId) {
        log.info("[ChatController] 查询对话记录，sessionId={}", sessionId);
        List<ChatRecord> list = chatRecordService.getBySessionId(sessionId);
        return Result.success(list);
    }

    /**
     * 批量保存对话记录（退出登录时调用）
     * <p>
     * 同时会保存/更新会话维度信息（sp_chat_session）。
     * </p>
     *
     * @param records 对话记录列表
     * @return 操作结果
     */
    @PostMapping("/batch-save")
    public Result<Void> batchSave(@RequestBody List<ChatRecord> records) {
        log.info("[ChatController] 批量保存对话记录，条数={}", records == null ? 0 : records.size());
        if (records == null || records.isEmpty()) {
            return Result.success();
        }
        boolean success = chatRecordService.batchSave(records);
        if (success) {
            // 同步保存/更新会话维度信息
            syncChatSession(records);
            return Result.success();
        }
        return Result.error("保存对话记录失败");
    }

    /**
     * 同步会话维度信息
     */
    private void syncChatSession(List<ChatRecord> records) {
        try {
            ChatRecord first = records.get(0);
            String sessionId = first.getSessionId();
            Long userId = first.getUserId();

            // 提取标题：取第一条用户消息的前20个字符
            String title = records.stream()
                    .filter(r -> "USER".equals(r.getRole()) && r.getContent() != null && !r.getContent().isEmpty())
                    .findFirst()
                    .map(r -> {
                        String c = r.getContent().trim();
                        return c.length() > 20 ? c.substring(0, 20) + "..." : c;
                    })
                    .orElse("新对话");

            ChatSession session = new ChatSession();
            session.setSessionId(sessionId);
            session.setUserId(userId);
            session.setTitle(title);
            session.setMessageCount(records.size());
            session.setStartTime(records.get(0).getCreateTime());
            session.setEndTime(records.get(records.size() - 1).getCreateTime());

            chatSessionService.saveOrUpdateSession(session);
        } catch (Exception e) {
            log.warn("[ChatController] 同步会话维度信息失败，不影响消息保存", e);
        }
    }
}
