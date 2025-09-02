package com.ane56.ops.galileo.service;

import com.ane56.ops.galileo.model.Rule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class RuleService {

    private static final String RULES_KEY = "galileo:rules";
    private static final long CACHE_EXPIRE_TIME = 300; // 5分钟，单位秒

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private final String rulesApiUrl;

    public RuleService(RestTemplate restTemplate, 
                      RedisTemplate<String, Object> redisTemplate, 
                      @Value("${galileo-api.url}") String apiBaseUrl, 
                      @Value("${galileo-api.rules-endpoint}") String rulesEndpoint) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
        this.rulesApiUrl = apiBaseUrl + rulesEndpoint;
    }

    // 获取规则列表，优先从Redis缓存获取
    public List<Rule> getRules() {
        // 尝试从Redis获取
        List<Rule> rules = (List<Rule>) redisTemplate.opsForValue().get(RULES_KEY);
        if (rules != null && !rules.isEmpty()) {
            return rules;
        }
        
        // 缓存未命中，从API获取
        return fetchRulesFromApi();
    }

    // 从API获取规则并缓存
    private List<Rule> fetchRulesFromApi() {
        try {
            // 调用外部API获取规则
            Rule[] rulesArray = restTemplate.getForObject(rulesApiUrl, Rule[].class);
            List<Rule> rules = new ArrayList<>();
            
            if (rulesArray != null) {
                for (Rule rule : rulesArray) {
                    if (rule.isEnabled()) {
                        rules.add(rule);
                    }
                }
            }
            
            // 缓存到Redis，设置过期时间
            redisTemplate.opsForValue().set(RULES_KEY, rules, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            return rules;
        } catch (Exception e) {
            // 发生异常时返回空列表或默认规则
            return new ArrayList<>();
        }
    }

    // 定时更新规则，每隔5分钟执行一次
    @Scheduled(fixedRateString = "${drools.refresh-interval}")
    public void refreshRules() {
        fetchRulesFromApi();
    }

    // 手动刷新规则
    public void manualRefreshRules() {
        fetchRulesFromApi();
    }
}