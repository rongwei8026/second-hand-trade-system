package com.campus.secondhand.config;

import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.format.DateTimeFormatter;

/**
 * 统一把 LocalDateTime 序列化为 "yyyy-MM-dd HH:mm:ss"，避免前端直接看到带 T 的 ISO 时间。
 */
@Configuration
public class JacksonConfig {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> builder.serializers(new LocalDateTimeSerializer(DATE_TIME_FORMATTER));
    }
}