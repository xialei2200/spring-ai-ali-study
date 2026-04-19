# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码仓库中工作时提供指导。

## 构建命令

```bash
# 构建项目
./mvnw clean package

# 运行应用
./mvnw spring-boot:run

# 运行测试
./mvnw test

# 运行单个测试类
./mvnw test -Dtest=SpringAiAliStudyApplicationTests
```

## 项目概述

这是一个 Spring Boot 3.5.13 的学习项目，用于研究 Spring AI 与阿里云集成（`spring-ai-ali-study`）。项目使用 Java 25 和 Maven 进行依赖管理。

## 代码分层

```
vip.xialei.ai
├── controller          # 控制器层 - 处理 HTTP 请求
├── service             # 服务层 - 业务逻辑
│   └── impl            # 服务实现
├── repository          # 数据访问层 - 数据持久化
├── model               # 实体模型
│   ├── entity          # 数据库实体
│   └── dto             # 数据传输对象
├── config              # 配置类
├── exception           # 异常定义
│   └── handler         # 全局异常处理
└── util                # 工具类
```

## 命名规范

### 类命名
- **控制器**: `XxxController`，如 `UserController`
- **服务接口**: `XxxService`
- **服务实现**: `XxxServiceImpl`
- **实体**: `XxxEntity`，如 `UserEntity`
- **DTO**: `XxxRequest` / `XxxResponse`
- **Repository**: `XxxRepository`

### 方法命名
- **查询**: `getXxx`、`findXxx`、`listXxx`
- **新增**: `saveXxx`、`createXxx`
- **修改**: `updateXxx`
- **删除**: `deleteXxx`、`removeXxx`

### 变量命名
- 使用驼峰命名（camelCase）
- 布尔变量使用 `is`、`has`、`can` 前缀
- 集合变量使用复数名词或 `List`、`Map` 后缀

## REST API 规范

### URL 规范
- 使用小写字母和连字符 `-` 分隔
- 资源使用复数名词：`/user-info` 而非 `/userInfo`
- 避免动词，使用 HTTP 方法表达操作

### HTTP 方法
| 方法   | 用途         | 示例              |
|--------|--------------|-------------------|
| GET    | 查询资源     | GET /users        |
| POST   | 创建资源     | POST /users       |
| PUT    | 完整更新资源 | PUT /users/{id}   |
| PATCH  | 部分更新资源 | PATCH /users/{id} |
| DELETE | 删除资源     | DELETE /users/{id} |

## 配置规范

### 配置文件
- 使用 `application.yml` 或 `application.properties`
- 环境特定配置: `application-dev.yml`、`application-prod.yml`
- 敏感配置通过环境变量或 `.env` 文件管理

### 配置类
- 使用 `@Configuration` 或 `@ConfigurationProperties`
- 配置类放在 `config` 包下
- 命名规范: `XxxConfig`，如 `AliAIConfig`

## 异常处理

- 使用自定义业务异常，继承 `RuntimeException`
- 异常定义放在 `exception` 包
- 使用 `@ControllerAdvice` 实现全局异常处理
- 统一响应格式: `{ "code": xxx, "message": "xxx", "data": xxx }`

## 数据库规范（预留）

- 实体类使用 `@Entity` 注解
- 表名使用下划线命名: `user_info`
- 字段使用驼峰命名，映射使用 `@Column(name = "user_name")`
- 主键使用 `@Id` 注解

## 环境配置

使用 `.env` 文件管理环境变量（由 `.vscode/launch.json` 引用）。API 密钥和凭证应存储在此文件中，不要写在代码里。

## IDE 集成

VS Code 调试配置位于 `.vscode/launch.json`，主类为 `vip.xialei.ai.SpringAiAliStudyApplication`。
