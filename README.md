# Galileo Processer

Galileo Processer是一个基于Spring Boot和Drools规则引擎的风控处理系统，用于处理和分析交易风险。

## 功能特性

- 基于Drools规则引擎的风控规则管理
- Spring Boot应用框架，提供REST API接口
- 集成Kafka消息队列
- 集成Redis缓存

## 技术栈

- Java 17
- Spring Boot 2.7.18
- Drools 7.x
- Maven
- Kafka
- Redis

## 快速开始

### 前提条件

- JDK 17或更高版本
- Maven 3.6或更高版本
- Kafka（可选，用于消息队列）
- Redis（可选，用于缓存）

### 构建项目

```bash
mvn clean package
```

### 运行应用

```bash
java -jar target/galileo-processer-0.0.1-SNAPSHOT.jar
```

### 访问测试端点

```bash
curl http://localhost:8090/test
```

## 规则管理

风控规则存储在`src/main/resources/rules/`目录下，使用Drools规则语言（DRL）编写。

主要规则文件：
- `gateway-risk-rules.drl` - 包含各种交易风险控制规则

## 配置文件

- `application.yml` - 应用程序配置文件
- `src/main/resources/META-INF/kmodule.xml` - Drools规则引擎配置

## 项目结构

```
src/
├── main/
│   ├── java/           # Java源代码
│   └── resources/      # 资源文件
│       ├── rules/      # Drools规则文件
│       └── META-INF/   # Drools配置文件
└── test/               # 测试代码
```

## 开发指南

### 添加新规则

1. 在`src/main/resources/rules/`目录下创建或修改DRL文件
2. 使用Drools规则语法编写新规则
3. 重新构建项目：`mvn clean package`
4. 运行应用程序查看效果

### 修改Drools配置

Drools配置文件位于`src/main/resources/META-INF/kmodule.xml`，可以根据需要修改KieBase和KieSession的配置。

## 注意事项

- 默认端口为8090（如果需要修改，请在application.yml中调整）
- 如果不需要Kafka或Redis功能，可以在application.yml中禁用相关配置
- Drools规则文件的语法需要符合Drools 7.x版本的要求