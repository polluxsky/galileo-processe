package com.ane56.ops.galileo.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimpleTestController {
    
    @GetMapping("/test")
    public String test() {
        return "Test successful!";
    }
}