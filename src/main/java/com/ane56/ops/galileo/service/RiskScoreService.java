package com.ane56.ops.galileo.service;

import com.ane56.ops.galileo.model.GatewayLog;
import com.ane56.ops.galileo.model.RiskScore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class RiskScoreService {

    private static final String RISK_SCORE_PREFIX = "galileo:risk_score:";
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final int cacheExpiry;

    public RiskScoreService(RedisTemplate<String, Object> redisTemplate, 
                          @Value("${risk-score.cache-expiry}") int cacheExpiry) {
        this.redisTemplate = redisTemplate;
        this.cacheExpiry = cacheExpiry;
    }

    // 计算并保存风险评分
    public RiskScore calculateAndSaveRiskScore(GatewayLog log, int score) {
        // 生成唯一标识
        String uniqueKey = log.generateUniqueKey();
        String redisKey = RISK_SCORE_PREFIX + uniqueKey;
        
        // 从Redis获取现有评分
        RiskScore existingScore = (RiskScore) redisTemplate.opsForValue().get(redisKey);
        RiskScore newScore;
        
        if (existingScore != null) {
            // 有现有评分，创建新的评分对象并合并
            newScore = new RiskScore(uniqueKey);
            newScore.merge(existingScore);
        } else {
            // 没有现有评分，创建新的评分对象
            newScore = new RiskScore(uniqueKey);
        }
        
        // 添加新的评分（这里简化处理，实际应该根据规则ID添加）
        String ruleId = "default_rule";
        newScore.addRuleScore(ruleId, score);
        
        // 设置额外详情
        newScore.getDetails().put("lastRequestTime", LocalDateTime.now().toString());
        newScore.getDetails().put("lastRequestUrl", log.getRequestUrl());
        newScore.getDetails().put("ip", log.getIp());
        newScore.getDetails().put("username", log.getUsername());
        
        // 保存到Redis
        redisTemplate.opsForValue().set(redisKey, newScore, cacheExpiry, TimeUnit.SECONDS);
        
        return newScore;
    }

    // 根据唯一标识获取风险评分
    public RiskScore getRiskScore(String uniqueKey) {
        String redisKey = RISK_SCORE_PREFIX + uniqueKey;
        return (RiskScore) redisTemplate.opsForValue().get(redisKey);
    }

    // 更新风险评分
    public void updateRiskScore(RiskScore riskScore) {
        String redisKey = RISK_SCORE_PREFIX + riskScore.getUniqueKey();
        redisTemplate.opsForValue().set(redisKey, riskScore, cacheExpiry, TimeUnit.SECONDS);
    }

    // 删除风险评分
    public void deleteRiskScore(String uniqueKey) {
        String redisKey = RISK_SCORE_PREFIX + uniqueKey;
        redisTemplate.delete(redisKey);
    }
}