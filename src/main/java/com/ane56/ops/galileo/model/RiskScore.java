package com.ane56.ops.galileo.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

@Data
public class RiskScore {
    private String uniqueKey;
    private int totalScore;
    private LocalDateTime lastUpdated;
    private Map<String, Integer> matchedRules = new HashMap<>(); // 规则ID -> 得分
    private Map<String, String> details = new HashMap<>(); // 额外详情
    
    public RiskScore() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    public RiskScore(String uniqueKey) {
        this.uniqueKey = uniqueKey;
        this.lastUpdated = LocalDateTime.now();
    }
    
    // 添加规则匹配得分
    public void addRuleScore(String ruleId, int score) {
        matchedRules.put(ruleId, score);
        totalScore += score;
        lastUpdated = LocalDateTime.now();
    }
    
    // 更新现有规则的得分
    public void updateRuleScore(String ruleId, int score) {
        if (matchedRules.containsKey(ruleId)) {
            totalScore -= matchedRules.get(ruleId);
        }
        matchedRules.put(ruleId, score);
        totalScore += score;
        lastUpdated = LocalDateTime.now();
    }
    
    // 合并另一个RiskScore对象的得分
    public void merge(RiskScore other) {
        if (other != null && other.getMatchedRules() != null) {
            for (Map.Entry<String, Integer> entry : other.getMatchedRules().entrySet()) {
                updateRuleScore(entry.getKey(), entry.getValue());
            }
            if (other.getDetails() != null) {
                details.putAll(other.getDetails());
            }
        }
    }
}