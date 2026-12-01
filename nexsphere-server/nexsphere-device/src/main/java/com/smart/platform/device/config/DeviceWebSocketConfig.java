/**
 * @module 设备中心模块
 * @fileName DeviceWebSocketConfig
 * @desc 设备中心 WebSocket 配置类，注册设备实时通信处理器与拦截器
 * @author Smart Platform Team
 * @createTime 2026-06-16
 */
package com.smart.platform.device.config;

import com.smart.platform.device.websocket.DeviceWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

/**
 * WebSocket 配置
 * <p>
 * 启用 WebSocket 支持并注册设备中心的消息处理器。
 * 路径设计为 /ws/device，与现有 HTTP API 的 /api/v1/device 隔离，避免路由冲突。
 * 当前版本未配置拦截器（允许匿名连接进行设备发现），后续可追加 JWT Token 校验拦截器。
 * </p>
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class DeviceWebSocketConfig implements WebSocketConfigurer {

    private final DeviceWebSocketHandler deviceWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(deviceWebSocketHandler, "/ws/device")
                .setAllowedOrigins("*");
    }

    /**
     * 配置 WebSocket 容器缓冲区大小
     * <p>
     * 设备控制指令和状态推送可能包含较长 JSON，需适当放大文本消息缓冲区。
     * </p>
     */
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(64 * 1024);
        container.setMaxBinaryMessageBufferSize(64 * 1024);
        return container;
    }
}
