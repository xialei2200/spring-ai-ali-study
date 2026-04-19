# Spring AI Ali Study 项目架构文档

## 1. 项目概述

- **项目名称**: spring-ai-ali-study
- **版本**: 0.0.1-SNAPSHOT
- **描述**: Spring AI 与阿里云集成学习项目
- **Java 版本**: 25
- **构建工具**: Maven

## 2. 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.5.13 | Web 框架 |
| MyBatis-Plus | 3.5.7 | ORM 框架 |
| MySQL (TiDB Cloud) | - | 数据库 |
| Lombok | - | 工具库 |
| Spring Boot Starter | - | Web/Validation/Actuator |

## 3. 项目结构

```
vip.xialei.ai
├── SpringAiAliStudyApplication.java    # 启动类
├── controller/                          # 控制器层
│   ├── HelloWorldController.java       # Hello World 示例
│   ├── UserController.java             # 用户 CRUD 接口
│   └── InitController.java             # 数据库初始化接口
├── service/                            # 服务层
│   ├── UserService.java                # 用户服务接口
│   └── impl/
│       └── UserServiceImpl.java       # 用户服务实现
├── repository/                         # 数据访问层
│   └── UserMapper.java                # MyBatis Mapper
├── model/                              # 模型层
│   ├── entity/
│   │   └── UserEntity.java            # 用户实体
│   └── dto/
│       └── Result.java                 # 统一响应格式
├── config/                             # 配置类
│   └── MyBatisPlusConfig.java        # MyBatis-Plus 配置
└── exception/                          # 异常处理
    ├── ErrorCode.java                  # 错误码枚举
    ├── BusinessException.java          # 业务异常
    └── handler/
        └── GlobalExceptionHandler.java  # 全局异常处理
```

## 4. 代码分层说明

### 4.1 控制器层 (Controller)

负责处理 HTTP 请求和响应。

| 类名 | 路径 | 功能 |
|------|------|------|
| HelloWorldController | /hello | Hello World 示例 |
| UserController | /users | 用户 CRUD |
| InitController | /init/create-table | 数据库表初始化 |

### 4.2 服务层 (Service)

负责业务逻辑处理。

| 接口 | 实现类 | 功能 |
|------|--------|------|
| UserService | UserServiceImpl | 用户业务逻辑 |

### 4.3 数据访问层 (Repository)

负责数据库操作。

| Mapper | 功能 |
|--------|------|
| UserMapper | 用户表 CRUD 操作 |

### 4.4 模型层 (Model)

- **Entity**: UserEntity - 用户实体，对应 `user` 表
- **DTO**: Result - 统一响应格式

### 4.5 配置层 (Config)

| 配置类 | 功能 |
|--------|------|
| MyBatisPlusConfig | MyBatis-Plus 扫描配置 |

### 4.6 异常处理 (Exception)

| 异常类 | 说明 |
|--------|------|
| ErrorCode | 错误码枚举（系统错误、业务错误、AI服务错误、认证授权错误） |
| BusinessException | 业务异常 |
| GlobalExceptionHandler | 全局异常处理器 |

## 5. API 端点

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /hello | Hello World |
| GET | /users | 查询所有用户 |
| POST | /users | 创建用户 |
| POST | /init/create-table | 初始化 user 表 |

## 6. 数据库设计

### 6.1 用户表 (user)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名，唯一 |
| password | VARCHAR(100) | 密码 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| status | TINYINT | 状态（0:禁用 1:启用） |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 7. 统一响应格式

```json
{
  "code": "0",
  "message": "操作成功",
  "data": {}
}
```

## 8. 错误码规范

| 范围 | 类型 |
|------|------|
| 1xxx | 系统错误 |
| 2xxx | 业务错误 |
| 3xxx | 第三方服务错误 |
| 4xxx | 认证授权错误 |

## 9. 配置说明

### 9.1 数据库配置 (application.yml)

- **驱动**: com.mysql.cj.jdbc.Driver
- **URL**: TiDB Cloud Serverless 集群
- **连接池**: HikariCP（Spring Boot 默认）

### 9.2 MyBatis-Plus 配置

- 驼峰转下划线自动映射
- 主键自增策略
- XML Mapper 路径: `classpath*:/mapper/**/*.xml`

## 10. 项目构建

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

---

*文档生成时间: 2026-04-19*
*项目路径: D:\develop\workspace\spring-ai-ali-study*
