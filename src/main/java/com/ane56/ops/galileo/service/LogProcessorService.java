package com.ane56.ops.galileo.service;

import com.ane56.ops.galileo.model.GatewayLog;
import com.ane56.ops.galileo.model.RiskScore;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.HashMap;

@Service
public class LogProcessorService {

    private final KieSession kieSession;
    private final RiskScoreService riskScoreService;
    private final RuleService ruleService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String usernameHeaderField;
    private final String reportApiUrl;

    public LogProcessorService(KieSession kieSession, 
                             RiskScoreService riskScoreService, 
                             RuleService ruleService, 
                             RestTemplate restTemplate, 
                             ObjectMapper objectMapper, 
                             @Value("${risk-score.username-header-field}") String usernameHeaderField, 
                             @Value("${galileo-api.url}") String apiBaseUrl, 
                             @Value("${galileo-api.report-endpoint}") String reportEndpoint) {
        this.kieSession = kieSession;
        this.riskScoreService = riskScoreService;
        this.ruleService = ruleService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.usernameHeaderField = usernameHeaderField;
        this.reportApiUrl = apiBaseUrl + reportEndpoint;
    }

    // 从Kafka接收网关日志
    @KafkaListener(topics = "gateway-logs", groupId = "${spring.kafka.consumer.group-id}")
    public void processGatewayLog(String message) {
        try {
            // 解析日志消息
            GatewayLog log = parseLog(message);
            if (log == null) {
                return;
            }
            
            // 从header中提取用户名
            extractUsername(log);
            
            // 上报用户常用IP地址
            reportUserIp(log);
            
            // 使用Drools进行规则匹配
            int riskScore = executeRules(log);
            
            // 计算并保存风险评分
            RiskScore finalScore = riskScoreService.calculateAndSaveRiskScore(log, riskScore);
            
            // 可以根据需要添加告警逻辑，例如当风险评分超过阈值时
        } catch (Exception e) {
            // 记录异常日志
        }
    }

    // 解析日志消息
    private GatewayLog parseLog(String message) {
        try {
            return objectMapper.readValue(message, GatewayLog.class);
        } catch (Exception e) {
            // 尝试使用Map方式解析，处理不同格式的日志
            try {
                Map<String, Object> logMap = objectMapper.readValue(message, HashMap.class);
                GatewayLog log = new GatewayLog();
                // 根据Map内容设置log的各个字段
                // 这里需要根据实际的日志格式进行调整
                return log;
            } catch (Exception ex) {
                return null;
            }
        }
    }

    // 从header中提取用户名
    private void extractUsername(GatewayLog log) {
        if (log != null) {
            String username = log.extractUsername(usernameHeaderField);
            if (username != null) {
                log.setUsername(username);
            }
        }
    }

    // 上报用户常用IP地址
    private void reportUserIp(GatewayLog log) {
        if (log != null && log.getUsername() != null && log.getIp() != null) {
            try {
                Map<String, String> reportData = new HashMap<>();
                reportData.put("username", log.getUsername());
                reportData.put("ip", log.getIp());
                reportData.put("timestamp", String.valueOf(System.currentTimeMillis()));
                
                restTemplate.postForEntity(reportApiUrl, reportData, String.class);
            } catch (Exception e) {
                // 记录异常日志，但不影响主流程
            }
        }
    }

    // 使用Drools执行规则匹配
    private int executeRules(GatewayLog log) {
        try {
            // 插入事实对象
            kieSession.insert(log);
            
            // 创建一个对象来存储评分结果
            RiskScoreResult result = new RiskScoreResult();
            kieSession.insert(result);
            
            // 执行规则
            kieSession.fireAllRules();
            
            return result.getScore();
        } finally {
            // 释放session资源
            kieSession.dispose();
        }
    }

    // 内部类，用于在规则执行过程中存储评分结果
    public static class RiskScoreResult {
        private int score = 0;
        
        public int getScore() {
            return score;
        }
        
        public void addScore(int points) {
            this.score += points;
        }
        
        public void setScore(int score) {
            this.score = score;
        }
    }
}