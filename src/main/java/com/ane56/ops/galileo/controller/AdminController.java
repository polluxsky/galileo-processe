package com.ane56.ops.galileo.controller;

import com.ane56.ops.galileo.model.RiskScore;
import com.ane56.ops.galileo.service.RiskScoreService;
import com.ane56.ops.galileo.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private RiskScoreService riskScoreService;

    @Autowired
    private RuleService ruleService;

    // 获取风险评分
    @GetMapping("/risk-score/{uniqueKey}")
    public ResponseEntity<RiskScore> getRiskScore(@PathVariable String uniqueKey) {
        RiskScore riskScore = riskScoreService.getRiskScore(uniqueKey);
        if (riskScore != null) {
            return ResponseEntity.ok(riskScore);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 手动刷新规则
    @PostMapping("/refresh-rules")
    public ResponseEntity<Map<String, String>> refreshRules() {
        ruleService.manualRefreshRules();
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Rules refreshed successfully");
        return ResponseEntity.ok(response);
    }

    // 删除风险评分
    @DeleteMapping("/risk-score/{uniqueKey}")
    public ResponseEntity<Map<String, String>> deleteRiskScore(@PathVariable String uniqueKey) {
        riskScoreService.deleteRiskScore(uniqueKey);
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Risk score deleted successfully");
        return ResponseEntity.ok(response);
    }

    // 应用健康检查
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("application", "galileo-processer");
        return ResponseEntity.ok(healthStatus);
    }

    // 获取应用信息
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApplicationInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "galileo-processer");
        info.put("version", "0.0.1-SNAPSHOT");
        info.put("description", "Gateway Log Processor with Drools Rule Engine");
        info.put("features", new String[]{
            "Kafka Log Processing",
            "Drools Rule Engine",
            "Redis Caching",
            "Risk Score Calculation",
            "User IP Reporting"
        });
        return ResponseEntity.ok(info);
    }
}