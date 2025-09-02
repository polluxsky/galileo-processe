package com.ane56.ops.galileo.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestTemplate;

@TestConfiguration
public class TestConfig {

    // 移除@Primary注解，避免与实际配置冲突
    // 模拟RedisTemplate - 用于对象序列化
    @Bean
    public RedisTemplate<String, Object> testRedisTemplate() {
        return Mockito.mock(RedisTemplate.class);
    }

    // 模拟stringRedisTemplate - 专门用于字符串操作
    @Bean
    public RedisTemplate<String, String> testStringRedisTemplate() {
        return Mockito.mock(RedisTemplate.class);
    }

    // 模拟RestTemplate
    @Bean
    public RestTemplate testRestTemplate() {
        return Mockito.mock(RestTemplate.class);
    }

    // 模拟KafkaTemplate
    @Bean
    public KafkaTemplate<String, String> testKafkaTemplate() {
        return Mockito.mock(KafkaTemplate.class);
    }
}