package com.smart.platform.system.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis Plus 全局配置类
 * <p>
 * 配置内容包括：
 * <ul>
 *   <li>分页插件（自动适配数据库方言）</li>
 *   <li>防止全表更新/删除插件（生产安全）</li>
 *   <li>乐观锁插件（基于版本号并发控制）</li>
 *   <li>自动填充处理器（createTime/updateTime/createUser/updateUser）</li>
 * </ul>
 * </p>
 * <p><b>数据库兼容性说明（重点）：</b></p>
 * <p>
 * 分页插件通过 {@link DbType} 自动识别数据库方言。
 * 当前默认配置为 {@link DbType#MYSQL}。
 * 若后续迁移至国产数据库（金仓 Kingbase、达梦 DM），仅需修改此处 DbType：
 * <ul>
 *   <li>金仓数据库：{@code DbType.KINGBASE_ES}</li>
 *   <li>达梦数据库：{@code DbType.DM}</li>
 * </ul>
 * 无需修改任何 Mapper XML 或实体类代码，实现零侵入式数据库切换。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Configuration
public class MybatisPlusConfig {

    /**
     * 当前使用的数据库类型
     * <p>
     * 生产环境建议通过配置文件 {@code mybatis-plus.db-type} 注入，
     * 便于运维人员在不修改代码的情况下切换数据库。
     * </p>
     */
    private static final DbType CURRENT_DB_TYPE = DbType.MYSQL;

    /**
     * 配置 MyBatis Plus 插件拦截器链
     *
     * @return 拦截器链实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 1. 分页插件：自动识别数据库方言，生成对应的分页SQL
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(CURRENT_DB_TYPE);
        // 设置单页最大限制，防止恶意请求导致内存溢出
        paginationInterceptor.setMaxLimit(1000L);
        // 开启 count 的 join 优化（仅针对部分 left join 场景）
        paginationInterceptor.setOptimizeJoin(true);
        interceptor.addInnerInterceptor(paginationInterceptor);
        log.info("[MyBatisPlusConfig] 分页插件已加载，数据库方言：{}，单页最大限制：1000", CURRENT_DB_TYPE);

        // 2. 防全表更新/删除插件：拦截不带 WHERE 条件的 UPDATE/DELETE
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        log.info("[MyBatisPlusConfig] 防全表更新/删除插件已加载");

        // 3. 乐观锁插件：自动处理 @Version 字段
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        log.info("[MyBatisPlusConfig] 乐观锁插件已加载");

        return interceptor;
    }

    /**
     * 自动填充处理器
     * <p>
     * 实现 {@link MetaObjectHandler} 接口，在实体插入/更新时自动填充通用字段：
     * createTime、updateTime、createUser、updateUser。
     * </p>
     * <p><b>注意：</b>createUser/updateUser 当前默认填充 0（系统），
     * 实际项目中应通过登录上下文（如 ThreadLocal 存储当前用户ID）获取真实操作人。</p>
     *
     * @return 自动填充处理器实例
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {

            /**
             * 插入操作自动填充
             */
            @Override
            public void insertFill(MetaObject metaObject) {
                LocalDateTime now = LocalDateTime.now();
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
                // TODO: 从登录上下文获取真实用户ID，当前默认填充0（系统用户）
                this.strictInsertFill(metaObject, "createUser", Long.class, 0L);
                this.strictInsertFill(metaObject, "updateUser", Long.class, 0L);
                this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
            }

            /**
             * 更新操作自动填充
             */
            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
                // TODO: 从登录上下文获取真实用户ID
                this.strictUpdateFill(metaObject, "updateUser", Long.class, 0L);
            }
        };
    }
}
