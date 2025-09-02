package com.ane56.ops.galileo.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

// 最小化的测试配置，排除可能导致冲突的自动配置
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
    RedisAutoConfiguration.class,
    KafkaAutoConfiguration.class
})
@ComponentScan(
    basePackages = "com.ane56.ops.galileo",
    // 排除RedisConfig以避免bean冲突
    excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RedisConfig.class)
    }
)
public class MinimalTestConfig {
    // 可以在这里添加必要的测试bean
}