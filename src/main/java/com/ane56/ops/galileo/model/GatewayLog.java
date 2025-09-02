package com.ane56.ops.galileo.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

@Data
public class GatewayLog {
    private String requestId;
    private String ip;
    private String sessionId;
    private String username;
    private String requestUrl;
    private String method;
    private Map<String, String> headers = new HashMap<>();
    private Map<String, Object> requestParams = new HashMap<>();
    private int statusCode;
    private long responseTime;
    private LocalDateTime timestamp;
    private String userAgent;
    
    // 从headers中获取指定字段并进行URL解码获取用户名
    public String extractUsername(String headerField) {
        if (headers != null && headers.containsKey(headerField)) {
            try {
                return java.net.URLDecoder.decode(headers.get(headerField), "UTF-8");
            } catch (Exception e) {
                return headers.get(headerField);
            }
        }
        return null;
    }
    
    // 生成唯一标识：ip+session的hash
    public String generateUniqueKey() {
        String key = ip + ":" + sessionId;
        return Integer.toHexString(key.hashCode());
    }
}