package com.smart.platform.system.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.io.IOException;
import java.math.BigInteger;

/**
 * Jackson 全局序列化配置
 * <p>
 * 解决前端 JavaScript Number 类型精度丢失问题：
 * JS 的 {@code Number.MAX_SAFE_INTEGER} 为 9007199254740991（16位），
 * 而后端雪花算法生成的 ID 为 19 位 Long，超出安全范围导致精度丢失。
 * </p>
 * <p>
 * 本配置将 {@link Long} 和 {@link BigInteger} 类型统一序列化为 JSON 字符串，
 * 前端接收后可正确保留原始值，避免传回后端时对不上。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Configuration
public class JacksonConfig {

    /**
     * 配置主 ObjectMapper，将 Long/BigInteger 序列化为字符串
     *
     * @param builder Spring Boot 自动注入的 Jackson 构建器
     * @return 配置后的 ObjectMapper
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();

        // 注册自定义模块：Long/BigInteger → String
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addSerializer(Long.class, new LongToStringSerializer());
        simpleModule.addSerializer(long.class, new LongToStringSerializer());
        simpleModule.addSerializer(BigInteger.class, new BigIntegerToStringSerializer());

        objectMapper.registerModule(simpleModule);

        log.info("[JacksonConfig] Long/BigInteger 序列化已配置为字符串，解决前端 JS 精度丢失问题");
        return objectMapper;
    }

    /**
     * Long 类型序列化为字符串
     */
    static class LongToStringSerializer extends JsonSerializer<Long> {
        @Override
        public void serialize(Long value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            if (value != null) {
                gen.writeString(value.toString());
            } else {
                gen.writeNull();
            }
        }
    }

    /**
     * BigInteger 类型序列化为字符串
     */
    static class BigIntegerToStringSerializer extends JsonSerializer<BigInteger> {
        @Override
        public void serialize(BigInteger value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            if (value != null) {
                gen.writeString(value.toString());
            } else {
                gen.writeNull();
            }
        }
    }
}
