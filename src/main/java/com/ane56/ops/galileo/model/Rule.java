package com.ane56.ops.galileo.model;

import lombok.Data;
import java.util.Map;

@Data
public class Rule {
    private String id;
    private String name;
    private String description;
    private String condition;
    private int score;
    private String priority;
    private boolean enabled;
    private Map<String, Object> metadata;
}