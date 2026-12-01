package com.smart.platform.system.config;

import com.smart.platform.system.exception.BusinessException;
import com.smart.platform.system.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 通过 {@link RestControllerAdvice} 统一拦截 Controller 层抛出的所有异常，
 * 转换为标准 {@link Result} 响应，避免异常堆栈直接暴露给前端。
 * </p>
 * <p><b>异常分类处理策略：</b></p>
 * <ul>
 *   <li>业务异常（{@link BusinessException}）：记录 WARN 级别日志，返回业务错误码和消息</li>
 *   <li>参数校验异常（JSR-303）：记录 INFO 级别日志，汇总所有字段错误返回</li>
 *   <li>系统异常（其他 Throwable）：记录 ERROR 级别日志（含堆栈），返回通用系统错误提示</li>
 * </ul>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务自定义异常
     * <p>如余额不足、设备离线、库存不足等已知业务场景</p>
     *
     * @param e       业务异常
     * @param request HTTP请求（用于记录请求路径）
     * @return 标准错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("[业务异常] URI={}, code={}, message={}",
                request.getRequestURI(), e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理 @RequestBody 参数校验异常（@Valid 失败）
     * <p>如 @NotNull、@Size、@Pattern 等注解校验不通过</p>
     *
     * @param e       方法参数校验异常
     * @param request HTTP请求
     * @return 标准错误响应，message 包含所有字段错误信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        log.info("[参数校验失败] URI={}, message={}", request.getRequestURI(), message);
        return Result.error(400, "参数校验失败：" + message);
    }

    /**
     * 处理 @ModelAttribute / 表单绑定校验异常
     *
     * @param e       绑定异常
     * @param request HTTP请求
     * @return 标准错误响应
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        log.info("[参数绑定失败] URI={}, message={}", request.getRequestURI(), message);
        return Result.error(400, "参数绑定失败：" + message);
    }

    /**
     * 处理 @RequestParam / @PathVariable 校验异常
     *
     * @param e       约束违反异常
     * @param request HTTP请求
     * @return 标准错误响应
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException e, HttpServletRequest request) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("；"));
        log.info("[参数约束违反] URI={}, message={}", request.getRequestURI(), message);
        return Result.error(400, "参数约束违反：" + message);
    }

    /**
     * 兜底处理：所有未被捕获的系统异常
     * <p>
     * 记录 ERROR 级别完整堆栈，但仅返回通用提示给前端，避免敏感信息泄露。
     * 生产环境应接入告警系统（如钉钉/企业微信机器人）。
     * </p>
     *
     * @param e       异常
     * @param request HTTP请求
     * @return 标准错误响应
     */
    @ExceptionHandler(Throwable.class)
    public Result<Void> handleThrowable(Throwable e, HttpServletRequest request) {
        log.error("[系统异常] URI={}, errorClass={}, message={}",
                request.getRequestURI(), e.getClass().getName(), e.getMessage(), e);
        return Result.error(500, "服务端处理异常");
    }
}
