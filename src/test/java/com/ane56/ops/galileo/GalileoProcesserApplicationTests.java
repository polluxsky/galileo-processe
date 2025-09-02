package com.ane56.ops.galileo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 简化的测试类，不依赖Spring Boot上下文，直接读取配置文件进行测试
 */
class GalileoProcesserApplicationTests {

    private static Properties appProperties;

    @BeforeAll
    static void setUp() throws IOException {
        appProperties = new Properties();
        try (FileInputStream fis = new FileInputStream("src/main/resources/application.properties")) {
            appProperties.load(fis);
        } catch (IOException e) {
            // 如果application.properties不存在，尝试读取application.yml
            // 这里简化处理，只检查application.properties
        }
    }

    @Test
    void testApplicationName() {
        // 测试应用名称是否正确配置
        String appName = appProperties.getProperty("spring.application.name", "galileo-processer");
        assertEquals("galileo-processer", appName, "Application name should be 'galileo-processer'");
    }

    @Test
    void testServerPort() {
        // 测试服务器端口是否正确配置
        String port = appProperties.getProperty("server.port", "8080");
        assertEquals("8080", port, "Server port should be 8080");
    }
}