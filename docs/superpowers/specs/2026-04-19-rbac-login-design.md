# 用户登录与RBAC权限模块需求文档

## 1. 项目概述

**模块名称**：用户登录与RBAC权限模块  
**项目背景**：基于现有 Spring AI Ali Study 项目，扩展用户认证和基于角色的访问控制功能  
**核心需求**：支持手机号+短信验证码登录，动态RBAC权限管理，注解式权限校验

---

## 2. 功能需求

### 2.1 认证模块

#### 2.1.1 发送短信验证码

**功能描述**：用户输入手机号，系统发送6位数字验证码

**技术方案**：
- 短信发送：模拟模式（打印到日志，不真实发送）
- 验证码存储：Caffeine 内存缓存 + 数据库持久化
- 验证码有效期：5分钟
- 限制：同一手机号60秒内不能重复发送

**接口定义**：
```
POST /auth/send-code
Content-Type: application/json

{
  "phone": "13800138000"
}
```

**响应示例**：
```json
{
  "code": "0",
  "message": "验证码已发送",
  "data": null
}
```

#### 2.1.2 手机号登录

**功能描述**：用户输入手机号和验证码，完成登录获取Token

**技术方案**：
- 验证码效验：优先从 Caffeine 缓存校验，缓存不存在则查数据库
- Token生成：JWT格式，包含用户ID和角色信息
- Token过期时间：12小时
- 新用户自动注册：首次登录时自动创建用户记录

**接口定义**：
```
POST /auth/login
Content-Type: application/json

{
  "phone": "13800138000",
  "code": "123456"
}
```

**响应示例**：
```json
{
  "code": "0",
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "phone": "13800138000",
      "username": "13800138000",
      "roles": ["user"]
    }
  }
}
```

#### 2.1.3 获取当前用户信息

**功能描述**：根据Token获取当前登录用户信息

**接口定义**：
```
GET /auth/info
Authorization: Bearer <token>
```

**响应示例**：
```json
{
  "code": "0",
  "message": "操作成功",
  "data": {
    "id": 1,
    "phone": "13800138000",
    "username": "13800138000",
    "roles": ["user"]
  }
}
```

---

### 2.2 权限管理模块

#### 2.2.1 角色管理

**功能描述**：管理员可以创建、查询、删除角色

**预置角色**：
- `admin`：管理员，拥有所有权限，内置手机号 `13312341234`

**接口列表**：

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /roles | 查询所有角色 | admin |
| POST | /roles | 创建角色 | admin |
| DELETE | /roles/{id} | 删除角色 | admin |

**创建角色请求示例**：
```json
POST /roles
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "code": "editor",
  "name": "编辑",
  "description": "内容编辑人员"
}
```

**创建角色响应示例**：
```json
{
  "code": "0",
  "message": "角色创建成功",
  "data": {
    "id": 2,
    "code": "editor",
    "name": "编辑",
    "description": "内容编辑人员",
    "createTime": "2026-04-19T20:00:00"
  }
}
```

#### 2.2.2 资源管理

**功能描述**：管理接口、菜单、按钮等资源

**资源类型**：
- `api`：API接口资源
- `menu`：菜单资源
- `button`：按钮资源

**接口列表**：

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /resources | 查询所有资源 | admin |
| POST | /resources | 创建资源 | admin |

**创建资源请求示例**：
```json
POST /resources
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "code": "user:create",
  "type": "api",
  "name": "创建用户"
}
```

#### 2.2.3 角色资源绑定

**功能描述**：给角色分配可访问的资源

**接口列表**：

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /roles/{id}/resources | 获取角色已绑定的资源 | admin |
| POST | /roles/{id}/bind-resources | 绑定资源到角色 | admin |
| DELETE | /roles/{id}/unbind-resources | 解绑角色资源 | admin |

**绑定资源请求示例**：
```json
POST /roles/2/bind-resources
Authorization: Bearer <admin_token>
Content-Type: application/json

{
  "resourceIds": [1, 2, 3]
}
```

---

### 2.3 权限校验模块

#### 2.3.1 注解式权限校验

**功能描述**：在Controller方法上添加 `@RequireRoles` 注解实现权限校验

**注解定义**：
```java
@RequireRoles({"admin", "editor"})
@PostMapping("/users")
public Result<UserEntity> createUser(...) { ... }
```

**校验逻辑**：
1. 拦截带 `@RequireRoles` 注解的请求
2. 从JWT Token中解析用户角色
3. 判断用户角色是否在要求列表中
4. 无权限返回403 Forbidden

#### 2.3.2 权限校验流程

```
请求 → JwtInterceptor(解析Token) → AnnotationInterceptor(校验注解) → Controller
                                    ↓
                              检查 @RequireRoles
                                    ↓
                         从Token获取用户角色列表
                                    ↓
                        判断是否有权限 → 无权限返回403
```

---

## 3. 数据模型

### 3.1 扩展用户表（user）

在现有user表基础上扩展：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 用户名（默认=手机号） |
| password | VARCHAR(100) | 密码（默认空，短信登录不需要） |
| phone | VARCHAR(20) | 手机号（唯一） |
| roles | VARCHAR(500) | 角色列表，JSON格式，如 `["admin","user"]` |
| status | TINYINT | 状态：0禁用 1启用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 3.2 角色表（role）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| code | VARCHAR(50) | 角色编码（唯一） |
| name | VARCHAR(100) | 角色名称 |
| description | VARCHAR(500) | 描述 |
| create_time | DATETIME | 创建时间 |

### 3.3 资源表（resource）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| code | VARCHAR(100) | 资源编码，如 `user:create` |
| type | VARCHAR(20) | 资源类型：api/menu/button |
| name | VARCHAR(100) | 资源名称 |
| create_time | DATETIME | 创建时间 |

### 3.4 角色资源关联表（role_resource）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| role_id | BIGINT | 角色ID |
| resource_id | BIGINT | 资源ID |

### 3.5 短信验证码表（sms_code）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| phone | VARCHAR(20) | 手机号 |
| code | VARCHAR(10) | 验证码 |
| expire_time | DATETIME | 过期时间 |
| used | TINYINT | 是否已使用：0否 1是 |
| create_time | DATETIME | 创建时间 |

---

## 4. 技术方案

### 4.1 技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot 3.5.13 | 基础框架 |
| Spring Security | 安全框架 |
| JJWT | JWT Token生成和解析 |
| Caffeine | 内存缓存（验证码） |
| MyBatis-Plus | ORM框架 |
| 自定义注解 | `@RequireRoles` |

### 4.2 项目结构

```
vip.xialei.ai
├── controller
│   ├── AuthController.java        # 认证接口
│   ├── RoleController.java        # 角色管理
│   └── ResourceController.java    # 资源管理
├── service
│   ├── AuthService.java           # 认证服务
│   ├── RoleService.java          # 角色服务
│   └── ResourceService.java      # 资源服务
├── model/entity
│   ├── UserEntity.java           # 用户实体（扩展）
│   ├── RoleEntity.java           # 角色实体
│   ├── ResourceEntity.java       # 资源实体
│   ├── RoleResourceEntity.java   # 角色资源关联
│   └── SmsCodeEntity.java        # 短信验证码
├── model/dto
│   ├── LoginRequest.java         # 登录请求
│   ├── SendCodeRequest.java      # 发送验证码请求
│   └── JwtUser.java             # JWT用户信息
├── config
│   ├── SecurityConfig.java       # Spring Security配置
│   ├── JwtConfig.java            # JWT配置
│   └── CaffeineConfig.java       # Caffeine配置
├── annotation
│   └── RequireRoles.java         # 权限注解
├── interceptor
│   ├── JwtInterceptor.java       # JWT解析拦截器
│   └── PermissionInterceptor.java # 权限校验拦截器
└── util
    ├── JwtUtil.java              # JWT工具类
    └── SmsCodeUtil.java          # 短信验证码工具类
```

### 4.3 JWT Token结构

**Payload内容**：
```json
{
  "sub": "1",
  "phone": "13800138000",
  "roles": ["user"],
  "iat": 1713542400,
  "exp": 1713585600
}
```

**Token前缀**：`Bearer `

---

## 5. API 汇总

### 认证接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /auth/send-code | 发送短信验证码 | 公开 |
| POST | /auth/login | 手机号登录 | 公开 |
| GET | /auth/info | 获取当前用户信息 | 需登录 |

### 角色管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /roles | 查询所有角色 | admin |
| POST | /roles | 创建角色 | admin |
| DELETE | /roles/{id} | 删除角色 | admin |

### 资源管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /resources | 查询所有资源 | admin |
| POST | /resources | 创建资源 | admin |

### 角色资源绑定接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /roles/{id}/resources | 获取角色资源 | admin |
| POST | /roles/{id}/bind-resources | 绑定资源 | admin |
| DELETE | /roles/{id}/unbind-resources | 解绑资源 | admin |

---

## 6. 错误码

| 错误码 | 说明 |
|--------|------|
| 0 | 成功 |
| 1001 | 系统错误 |
| 1002 | 参数无效 |
| 2001 | 资源不存在 |
| 2002 | 资源已存在 |
| 3001 | 验证码错误 |
| 3002 | 验证码已过期 |
| 3003 | 验证码已使用 |
| 4001 | 未登录 |
| 4002 | 无权限访问 |

---

## 7. 验收标准

1. ✅ 手机号+验证码登录成功，返回有效JWT Token
2. ✅ 验证码5分钟内有效，过期不可使用
3. ✅ Token包含用户角色信息，12小时过期
4. ✅ `@RequireRoles` 注解正确拦截无权限请求
5. ✅ 管理员(admin)可创建角色和资源
6. ✅ 角色可绑定/解绑资源
7. ✅ 内置管理员手机号 `13312341234` 默认拥有admin角色
8. ✅ 所有接口返回统一 Result 格式
