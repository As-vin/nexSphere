/**
 * @module 设备中心模块
 * @fileName DeviceWebSocketHandler
 * @desc 设备中心统一 WebSocket 处理器，承载设备控制指令、状态推送、会话管理等实时通道
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.platform.device.constant.DeviceConstant;
import com.smart.platform.device.domain.entity.DeviceEvent;
import com.smart.platform.device.domain.entity.DeviceSession;
import com.smart.platform.device.service.DeviceEventService;
import com.smart.platform.device.service.DeviceSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 设备中心 WebSocket 处理器
 * <p>
 * 作为设备实时通信的统一入口，实现设备控制指令接收、状态推送、会话管理。
 * 支持文本消息处理，后续可扩展为二进制帧处理（BinaryWebSocketHandler）或并轨 Netty 服务。
 * </p>
 * <p><b>设计预留（面向独立服务抽离）：</b></p>
 * <ul>
 *   <li>会话管理逻辑与 HTTP Controller 解耦，仅通过 Service 层交互</li>
 *   <li>设备状态变更通过 WebSocket 广播，所有监听该设备的前端页面同步刷新</li>
 *   <li>后续若抽离为独立服务，此 Handler 可直接迁移至新服务的 websocket 包下，零业务逻辑改动</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final DeviceSessionService deviceSessionService;
    private final DeviceEventService deviceEventService;

    /**
     * 会话映射：sessionToken -> WebSocketSession
     * <p>ConcurrentHashMap 保证多线程环境下的连接安全性</p>
     */
    private static final Map<String, WebSocketSession> SESSION_MAP = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = getTokenFromSession(session);
        if (token == null || token.isBlank()) {
            // 允许匿名连接，自动生成临时 token（便于测试和设备发现）
            token = "anon-" + UUID.randomUUID().toString().substring(0, 8);
            log.info("[WebSocket] 匿名连接已建立，自动生成 token={}", token);
        } else {
            log.info("[WebSocket] 设备会话已建立，token={}", token);
        }
        SESSION_MAP.put(token, session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String token = getTokenFromSession(session);
        String payload = message.getPayload();
        log.debug("[WebSocket] 收到消息，token={}，payload={}", token, payload);

        try {
            Map<?, ?> msg = objectMapper.readValue(payload, Map.class);
            String type = (String) msg.get("type");

            if ("ping".equals(type)) {
                session.sendMessage(new TextMessage("{\"type\":\"pong\"}"));
                return;
            }

            // 记录设备控制指令事件
            DeviceEvent event = new DeviceEvent();
            event.setEventType(DeviceConstant.EVENT_COMMAND);
            event.setEventLevel(DeviceConstant.LEVEL_INFO);
            event.setEventContent("收到WebSocket指令: " + type);
            deviceEventService.recordEvent(event);

        } catch (Exception e) {
            log.warn("[WebSocket] 消息解析失败", e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String token = getTokenFromSession(session);
        if (token != null) {
            SESSION_MAP.remove(token);
            // 关闭对应的数据库会话记录
            DeviceSession dbSession = deviceSessionService.getByToken(token);
            if (dbSession != null) {
                dbSession.setStatus(DeviceConstant.SESSION_CLOSED);
                dbSession.setEndTime(LocalDateTime.now());
                deviceSessionService.updateSession(dbSession);
            }
            log.info("[WebSocket] 设备会话已关闭，token={}，status={}", token, status);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String token = getTokenFromSession(session);
        log.error("[WebSocket] 传输异常，token={}", token, exception);
        if (token != null) {
            SESSION_MAP.remove(token);
        }
    }

    /**
     * 向指定会话发送消息
     *
     * @param sessionToken 会话令牌
     * @param message      消息内容
     */
    public void sendMessageToSession(String sessionToken, String message) {
        WebSocketSession session = SESSION_MAP.get(sessionToken);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                log.error("[WebSocket] 消息发送失败，token={}", sessionToken, e);
            }
        }
    }

    /**
     * 广播消息到所有在线会话
     *
     * @param message 消息内容
     */
    public void broadcast(String message) {
        SESSION_MAP.forEach((token, session) -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("[WebSocket] 广播消息失败，token={}", token, e);
                }
            }
        });
    }

    /**
     * 从 WebSocketSession 中提取 sessionToken
     * <p>优先从 attributes 获取（由 HandshakeInterceptor 注入），</p>
     * <p>若不存在则从 URI 查询参数 ?token=xxx 中解析（便于测试直连）。</p>
     */
    private String getTokenFromSession(WebSocketSession session) {
        Object attrToken = session.getAttributes().get("sessionToken");
        if (attrToken != null) {
            return attrToken.toString();
        }
        URI uri = session.getUri();
        if (uri != null && uri.getQuery() != null) {
            String query = uri.getQuery();
            for (String param : query.split("&")) {
                if (param.startsWith("token=")) {
                    return param.substring(6);
                }
            }
        }
        return null;
    }
}
