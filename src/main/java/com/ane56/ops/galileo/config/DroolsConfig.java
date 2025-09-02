package com.ane56.ops.galileo.config;


import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DroolsConfig {

    private static final Logger logger = LoggerFactory.getLogger(DroolsConfig.class);

    // KieServices提供访问Drools引擎的入口
    @Bean
    public KieServices kieServices() {
        logger.info("Creating KieServices instance...");
        KieServices kieServices = KieServices.Factory.get();
        logger.info("KieServices instance created successfully");
        return kieServices;
    }

    // KieContainer用于加载和管理规则
    // 使用更简单的方式，直接从类路径加载规则文件
    @Bean
    public KieContainer kieContainer(KieServices kieServices) {
        logger.info("Creating KieContainer instance...");
        try {
            // 直接从类路径加载规则文件
            // 这种方式会自动查找和加载classpath:rules/目录下的所有规则文件
            KieContainer kieContainer = kieServices.getKieClasspathContainer();
            logger.info("KieContainer initialized successfully. Available KieBases: {}", kieContainer.getKieBaseNames());
            return kieContainer;
        } catch (Exception e) {
            logger.error("Failed to initialize KieContainer: {}", e.getMessage(), e);
            throw e;
        }
    }

    // KieBase是规则的容器
    @Bean
    public KieBase kieBase(KieContainer kieContainer) {
        logger.info("Creating KieBase 'defaultKieBase'...");
        try {
            // 明确指定使用kmodule.xml中定义的KieBase名称
            KieBase kieBase = kieContainer.getKieBase("defaultKieBase");
            logger.info("KieBase 'defaultKieBase' created successfully");
            return kieBase;
        } catch (Exception e) {
            logger.error("Failed to create KieBase 'defaultKieBase': {}", e.getMessage(), e);
            throw e;
        }
    }

    // KieSession用于执行规则
    @Bean
    public KieSession kieSession(KieContainer kieContainer) {
        logger.info("Creating KieSession 'defaultKieSession'...");
        try {
            // 明确指定使用kmodule.xml中定义的KieSession名称
            KieSession kieSession = kieContainer.newKieSession("defaultKieSession");
            logger.info("KieSession 'defaultKieSession' created successfully");
            return kieSession;
        } catch (Exception e) {
            logger.error("Failed to create KieSession 'defaultKieSession': {}", e.getMessage(), e);
            throw e;
        }
    }
}