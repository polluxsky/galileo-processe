package com.ane56.ops.galileo.config;

import com.ane56.ops.galileo.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
@EnableScheduling
public class AppInitConfig {

    @Autowired
    private RuleService ruleService;

    // 配置RestTemplate用于HTTP请求
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        return new RestTemplate(factory);
    }

    // 配置ObjectMapper用于JSON处理，支持Java 8时间类型
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    // 应用启动时的初始化操作
    @Bean
    public ApplicationRunner initRunner() {
        return args -> {
            // 应用启动时加载规则
            ruleService.manualRefreshRules();
            
            // 可以添加其他初始化操作，如创建必要的目录、检查配置等
            
            System.out.println("Galileo Processer application initialized successfully!");
        };
    }
}