package com.smart.platform.system.result;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 统一响应结果封装类
 * <p>
 * 所有Controller接口必须返回此对象，确保前端接收的数据结构一致。
 * 包含业务状态码、提示消息、业务数据、链路追踪ID和时间戳。
 * </p>
 *
 * @param <T> 业务数据类型
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 业务状态码：200-成功，其他-具体业务错误
     */
    private Integer code;

    /**
     * 提示消息
     */
    private String message;

    /**
     * 业务数据
     */
    private T data;

    /**
     * 链路追踪ID，用于分布式日志排查
     */
    private String traceId;

    /**
     * 响应时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 私有构造，强制使用静态工厂方法创建实例
     */
    public Result() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * 构建成功响应（带数据）
     *
     * @param data 业务数据
     * @param <T>  数据类型
     * @return 成功的Result对象，code=200
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    /**
     * 构建成功响应（无数据）
     *
     * @param <T> 数据类型占位
     * @return 成功的Result对象
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 构建失败响应（默认code=500）
     *
     * @param message 错误提示
     * @param <T>     数据类型占位
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 构建失败响应（自定义错误码）
     *
     * @param code    业务错误码
     * @param message 错误提示
     * @param <T>     数据类型占位
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 判断当前响应是否为成功状态
     *
     * @return true-成功
     */
    public boolean isSuccess() {
        return Integer.valueOf(200).equals(this.code);
    }
}
