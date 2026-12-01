package com.smart.platform.admin;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 智慧空间综合运营平台 - 管理后台服务启动类
 * <p>
 * 聚合系统模块（system、openapi）与各业务模块（member、payment、device），
 * 作为统一的 Web API 入口对外提供服务。
 * </p>
 * <p><b>包扫描策略：</b></p>
 * <p>
 * 由于采用 Maven 多模块结构，各模块的 Service、Mapper、Controller 分散在不同包下，
 * 需通过 {@link ComponentScan} 和 {@link MapperScan} 显式指定扫描路径，
 * 确保 Spring 和 MyBatis Plus 能正确加载各模块的 Bean。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.smart.platform.admin",
        "com.smart.platform.common",
        "com.smart.platform.system",
        "com.smart.platform.openapi",
        "com.smart.platform.member",
        "com.smart.platform.payment",
        "com.smart.platform.device",
        "com.smart.platform.dispatch",
        "com.smart.platform.knowledge",
        "com.smart.platform.password",
        "com.smart.platform.workshop"
})
@MapperScan(basePackages = {
        "com.smart.platform.system.mapper",
        "com.smart.platform.member.mapper",
        "com.smart.platform.payment.mapper",
        "com.smart.platform.device.mapper",
        "com.smart.platform.dispatch.mapper",
        "com.smart.platform.knowledge.mapper",
        "com.smart.platform.password.mapper",
        "com.smart.platform.workshop.mapper"
})
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
        log.info("""

                ============================================
                 智慧空间综合运营平台 (NexSphere) 启动成功
                ============================================""");
    }
}
