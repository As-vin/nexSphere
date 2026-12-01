package com.smart.platform.system.aspect;

import cn.hutool.crypto.SecureUtil;
import com.smart.platform.system.annotation.Idempotent;
import com.smart.platform.system.exception.DuplicateOperationException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * 幂等性注解拦截器（AOP切面）
 * <p>
 * 基于 Redisson 分布式锁实现接口幂等性保护。
 * 核心流程：
 * <ol>
 *   <li>解析方法上的 {@link Idempotent} 注解配置</li>
 *   <li>构建唯一幂等键（含Token、方法签名、参数MD5）</li>
 *   <li>尝试获取 Redisson 分布式锁（非阻塞，立即返回）</li>
 *   <li>获取成功：执行业务逻辑，完成后释放锁</li>
 *   <li>获取失败：抛出 {@link DuplicateOperationException}，阻止重复处理</li>
 * </ol>
 * </p>
 * <p><b>集群兼容性：</b></p>
 * <p>
 * 由于使用 Redis 分布式锁，该方案天然支持多实例集群部署，
 * 无需担心 Nginx 负载均衡导致的并发重复提交问题。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    /**
     * Redis锁键前缀，用于隔离业务数据与锁数据
     */
    private static final String LOCK_KEY_PREFIX = "idempotent:";

    private final RedissonClient redissonClient;

    /**
     * 环绕通知：拦截所有标记了 @Idempotent 的方法
     *
     * @param point      连接点，可获取方法信息、参数、执行目标方法
     * @param idempotent 幂等注解配置
     * @return 目标方法的返回值
     * @throws Throwable 业务异常或系统异常均向上抛出
     */
    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint point, Idempotent idempotent) throws Throwable {
        // 构建唯一幂等键
        String idempotentKey = buildKey(idempotent.key(), point);
        String lockKey = LOCK_KEY_PREFIX + idempotentKey;

        log.info("[幂等检查] 开始获取分布式锁，lockKey={}，expire={}s，method={}",
                lockKey, idempotent.expireSeconds(), point.getSignature().toShortString());

        // 尝试获取非阻塞分布式锁（waitTime=0，不等待）
        RLock lock = redissonClient.getLock(lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(0, idempotent.expireSeconds(), TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.warn("[幂等检查] 获取锁被中断，lockKey={}", lockKey);
            Thread.currentThread().interrupt();
            throw new DuplicateOperationException("操作重复请避免重复提交");
        }

        if (!acquired) {
            log.warn("[幂等检查] 获取锁失败，判定为重复提交，lockKey={}", lockKey);
            throw new DuplicateOperationException(idempotent.message());
        }

        log.info("[幂等检查] 获取锁成功，执行业务逻辑，lockKey={}", lockKey);
        try {
            // 执行业务方法
            Object result = point.proceed();
            log.info("[幂等检查] 业务逻辑执行完成，释放锁，lockKey={}", lockKey);
            return result;
        } finally {
            // 确保锁被释放（仅释放当前线程持有的锁）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("[幂等检查] 锁已释放，lockKey={}", lockKey);
            }
        }
    }

    /**
     * 构建幂等性唯一键
     * <p>
     * 生成规则：MD5(业务前缀 + 客户端Token + 方法短签名 + 参数序列化MD5)
     * 确保同一用户、同一方法、同一参数的多次请求生成相同键值。
     * </p>
     *
     * @param keyPrefix 业务前缀（来自注解配置）
     * @param point     连接点
     * @return 唯一幂等键（32位MD5）
     */
    private String buildKey(String keyPrefix, ProceedingJoinPoint point) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder
                .currentRequestAttributes()).getRequest();

        // 1. 获取客户端Token：优先读取请求头，其次使用SessionID兜底
        String token = request.getHeader("Idempotent-Token");
        if (token == null || token.isBlank()) {
            token = request.getSession().getId();
        }

        // 2. 获取方法短签名（类名+方法名）
        MethodSignature signature = (MethodSignature) point.getSignature();
        String methodSign = signature.getDeclaringType().getSimpleName() + "." + signature.getName();

        // 3. 参数MD5（排除HttpServletRequest/Response等不可序列化对象）
        Object[] args = point.getArgs();
        String argsStr = Arrays.toString(Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest))
                .toArray());
        String argsMd5 = SecureUtil.md5(argsStr);

        // 4. 拼接并MD5
        String rawKey = keyPrefix + ":" + token + ":" + methodSign + ":" + argsMd5;
        return SecureUtil.md5(rawKey);
    }
}
