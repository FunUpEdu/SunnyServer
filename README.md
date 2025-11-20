# SunnyServer

这是 RunnyPush 的 Java 实现，也是悦动金职的后端实现。

## 项目简介

SunnyServer 是一个基于 Spring Boot 的后端服务，为悦动金职应用提供 API 支持。该项目集成了微信公众号、AI 助手、数据库存储等功能。

## 技术栈

- **框架**: Spring Boot
- **数据库**: MySQL
- **ORM**: MyBatis Plus
- **微信**: WxJava
- **AI**: 智谱AI
- **文档**: Knife4j + Swagger
- **缓存**: Redis (可选)

## 主要功能

- 微信公众号消息处理
- 用户管理
- 跑步数据统计
- AI 智能对话
- 考试数据管理
- 排名系统

## 快速开始

### 环境要求

- Java 8+
- MySQL 5.7+
- Redis (可选)

### 配置说明

1. 克隆项目
```bash
git clone <repository-url>
cd SunnyServer-master
```

2. 配置数据库连接信息
在 `src/main/resources/application.yml` 中配置你的数据库连接信息

3. 运行项目
```bash
./mvnw spring-boot:run
```

## 配置项说明

项目使用 `application.yml` 进行配置，主要配置项包括：

- 服务器端口
- 数据库连接
- 微信公众号配置
- AI 接口配置
- Redis 配置 (可选)

请确保在部署前正确配置所有必要的敏感信息。

## API 文档

启动项目后，可通过以下地址访问 API 文档：

- Swagger UI: http://localhost:10420/swagger-ui.html
- Knife4j: http://localhost:10420/doc.html

## 项目结构

```
src/main/java/fun/upedu/jhc/SunnyServer/
├── common/          # 通用工具类和处理器
├── config/          # 配置类
├── controller/      # 控制器层
├── entity/          # 实体类
├── mapper/          # MyBatis 映射器
└── service/         # 业务逻辑层
```

## 许可证

本项目采用 Apache License 2.0 许可证 - 详见 [LICENSE](LICENSE) 文件
