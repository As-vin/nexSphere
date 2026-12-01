package com.smart.platform.system.annotation;

import java.lang.annotation.*;

/**
 * 接口幂等性注解
 * <p>
 * 用于标记需要防止重复提交的接口方法（如支付、充值、核销、退款等）。
 * 通过 AOP 拦截器实现，基于 Redis 分布式锁保证集群环境下的幂等性。
 * </p>
 * <p><b>使用方式：</b></p>
 * <pre>
 *   &#64;Idempotent(key = "order:pay", expireSeconds = 60)
 *   &#64;PostMapping("/pay")
 *   public Result&lt;Void&gt; pay(@RequestBody PayDTO dto) { ... }
 * </pre>
 * <p><b>幂等键生成规则：</b></p>
 * <ol>
 *   <li>优先读取请求头 {@code Idempotent-Token} 作为客户端唯一标识</li>
 *   <li>若无Token，则使用 SessionID 兜底</li>
 *   <li>结合注解key、方法签名、请求参数MD5生成最终锁键</li>
 * </ol>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等性业务标识前缀
     * <p>
     * 建议格式：模块:业务，如 "member:recharge"、"order:pay"、"coupon:verify"。
     * 最终Redis锁键 = idempotent:{prefix}:{token}:{method}:{argsMd5}
     * </p>
     *
     * @return 业务标识前缀
     */
    String key() default "";

    /**
     * 锁过期时间（秒）
     * <p>
     * 默认30秒。建议根据业务处理时长设置合理值：
     * 简单查询类：5-10秒；支付类：30-60秒；复杂退款：60-120秒。
     * 时间过短可能导致并发重复提交，过长可能影响用户再次操作。
     * </p>
     *
     * @return 过期秒数
     */
    long expireSeconds() default 30;

    /**
     * 提示消息
     * <p>重复提交时的友好提示，默认为"操作过于频繁，请稍后再试"</p>
     *
     * @return 提示消息
     */
    String message() default "操作过于频繁，请稍后再试";
}
