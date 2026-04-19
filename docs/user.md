# 用户管理接口

## 接口列表

| 方法   | 路径     | 描述     |
|--------|----------|----------|
| POST   | /users   | 创建用户 |
| GET    | /users   | 查询所有用户 |

---

## 创建用户

创建新用户。

### 请求信息

- **URL**: `/users`
- **方法**: `POST`
- **Content-Type**: `application/json`

### 请求参数

| 参数名   | 类型     | 必填 | 说明                       |
|----------|----------|------|----------------------------|
| username | String   | 是   | 用户名，最大50字符          |
| password | String   | 是   | 密码，最大100字符           |
| email    | String   | 否   | 邮箱，最大100字符           |
| phone    | String   | 否   | 手机号，最大20字符          |

### 请求示例

```json
{
  "username": "test001",
  "password": "123456",
  "email": "test@example.com",
  "phone": "13800138000"
}
```

### 响应参数

| 参数名    | 类型      | 说明                        |
|-----------|-----------|-----------------------------|
| code      | String    | 响应码，"0" 表示成功        |
| message   | String    | 响应信息                    |
| data      | Object    | 用户对象                    |
| data.id   | Long      | 用户ID                      |
| data.username | String | 用户名                    |
| data.password | String | 密码                     |
| data.email    | String | 邮箱                      |
| data.phone     | String | 手机号                    |
| data.status    | Integer| 状态：0-禁用，1-启用       |
| data.createTime| String | 创建时间，格式：yyyy-MM-ddTHH:mm:ss |
| data.updateTime| String | 更新时间，格式：yyyy-MM-ddTHH:mm:ss |

### 响应示例

```json
{
  "code": "0",
  "message": "用户创建成功",
  "data": {
    "id": 1,
    "username": "test001",
    "password": "123456",
    "email": "test@example.com",
    "phone": "13800138000",
    "status": 1,
    "createTime": "2026-04-18T22:11:15.184435",
    "updateTime": "2026-04-18T22:11:15.184435"
  }
}
```

### 错误码

| 错误码 | 说明                     |
|--------|--------------------------|
| 1000   | 系统内部错误             |
| 1001   | 参数无效                 |
| 2002   | 资源已存在（用户名重复） |

---

## 查询所有用户

获取用户列表。

### 请求信息

- **URL**: `/users`
- **方法**: `GET`

### 请求参数

无

### 响应参数

| 参数名    | 类型      | 说明                        |
|-----------|-----------|-----------------------------|
| code      | String    | 响应码，"0" 表示成功        |
| message   | String    | 响应信息                    |
| data      | Array     | 用户列表                    |
| data[].id | Long      | 用户ID                      |
| data[].username | String | 用户名                   |
| data[].password | String | 密码                    |
| data[].email    | String | 邮箱                   |
| data[].phone     | String | 手机号                 |
| data[].status    | Integer| 状态：0-禁用，1-启用    |
| data[].createTime| String | 创建时间                |
| data[].updateTime| String | 更新时间                |

### 响应示例

```json
{
  "code": "0",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "username": "test001",
      "password": "123456",
      "email": "test@example.com",
      "phone": "13800138000",
      "status": 1,
      "createTime": "2026-04-18T22:11:15",
      "updateTime": "2026-04-18T22:11:15"
    }
  ]
}
```

---

## 数据结构

### UserEntity

| 字段名      | 类型      | 说明                        |
|-------------|-----------|-----------------------------|
| id          | Long      | 主键ID，自增                |
| username    | String    | 用户名，唯一键              |
| password    | String    | 密码                        |
| email       | String    | 邮箱                        |
| phone       | String    | 手机号                      |
| status      | Integer   | 状态：0-禁用，1-启用       |
| createTime  | LocalDateTime | 创建时间               |
| updateTime  | LocalDateTime | 更新时间             |

### 统一响应格式

```json
{
  "code": "响应码",
  "message": "响应信息",
  "data": { }
}
```
