package com.smart.platform.system.config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * HTTP 请求/响应日志过滤器
 * <p>
 * 拦截所有 HTTP 请求，记录以下信息：
 * <ul>
 *   <li>链路追踪 ID（TraceId），注入 MDC 供全链路日志使用</li>
 *   <li>请求方法、URI、客户端IP</li>
 *   <li>请求头（可选，生产环境可关闭）</li>
 *   <li>请求体（JSON参数）</li>
 *   <li>响应状态码、响应体（JSON结果）</li>
 *   <li>执行耗时（毫秒）</li>
 * </ul>
 * </p>
 * <p><b>性能注意：</b></p>
 * <p>
 * 使用 {@link ContentCachingRequestWrapper} / {@link ContentCachingResponseWrapper}
 * 缓存请求/响应内容，避免直接读取流导致后续处理器无法获取数据。
 * 生产环境若流量极大，可通过配置关闭请求体/响应体打印，仅保留基础信息。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Component
@WebFilter(filterName = "webLogFilter", urlPatterns = "/api/*")
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class WebLogFilter implements Filter {

    /**
     * MDC 中 TraceId 的键名
     */
    private static final String TRACE_ID_KEY = "traceId";

    /**
     * 请求体最大打印长度（防止大文件上传导致日志膨胀）
     */
    private static final int MAX_BODY_LENGTH = 2000;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 包装请求/响应以支持多次读取
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(httpRequest);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(httpResponse);

        // 生成并设置 TraceId
        String traceId = httpRequest.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        MDC.put(TRACE_ID_KEY, traceId);

        long startTime = System.currentTimeMillis();
        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        String clientIp = getClientIp(httpRequest);

        try {
            log.info("[请求开始] traceId={}, method={}, uri={}, clientIp={}", traceId, method, uri, clientIp);

            // 打印请求体（仅针对常见内容类型）
            String contentType = httpRequest.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                String requestBody = new String(requestWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
                if (!requestBody.isEmpty()) {
                    log.info("[请求参数] traceId={}, body={}", traceId, truncate(requestBody));
                }
            }

            // 执行过滤器链
            chain.doFilter(requestWrapper, responseWrapper);

        } finally {
            long cost = System.currentTimeMillis() - startTime;
            int status = responseWrapper.getStatus();

            // 打印响应体
            String responseBody = new String(responseWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            if (!responseBody.isEmpty()) {
                log.info("[响应结果] traceId={}, status={}, body={}", traceId, status, truncate(responseBody));
            }

            log.info("[请求结束] traceId={}, method={}, uri={}, status={}, cost={}ms",
                    traceId, method, uri, status, cost);

            // 必须复制响应内容到原始响应，否则前端收不到数据
            responseWrapper.copyBodyToResponse();
            MDC.remove(TRACE_ID_KEY);
        }
    }

    /**
     * 获取客户端真实IP
     * <p>优先读取 X-Forwarded-For 等代理头，适配 Nginx/网关转发场景</p>
     *
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 截断过长字符串，防止日志过大
     *
     * @param str 原始字符串
     * @return 截断后的字符串（超出部分显示省略号）
     */
    private String truncate(String str) {
        if (str == null || str.length() <= MAX_BODY_LENGTH) {
            return str;
        }
        return str.substring(0, MAX_BODY_LENGTH) + "...(truncated)";
    }
}
