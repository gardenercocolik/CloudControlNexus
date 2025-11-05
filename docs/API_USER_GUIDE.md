# 用户模块 API 使用指南

本文档提供用户模块的完整 API 接口说明和使用示例。

## 目录

- [基础信息](#基础信息)
- [认证接口](#认证接口)
  - [用户注册](#1-用户注册)
  - [用户登录](#2-用户登录)
  - [刷新令牌](#3-刷新令牌)
  - [获取当前用户](#4-获取当前用户信息)
- [用户管理接口](#用户管理接口)
  - [获取用户列表](#5-获取所有用户)
  - [分页查询用户](#6-分页查询用户)
  - [获取指定用户](#7-根据id获取用户)
  - [创建用户](#8-创建用户)
  - [更新用户](#9-更新用户)
  - [删除用户](#10-删除用户)
  - [重置密码](#11-重置密码)
  - [切换用户状态](#12-启用禁用用户)
- [数据模型](#数据模型)
- [错误码说明](#错误码说明)

---

## 基础信息

### 服务地址

- **开发环境**: `http://localhost:8080/api`
- **生产环境**: 根据部署配置

### 认证方式

除了认证接口外，所有接口都需要在请求头中携带 JWT Token：

```http
Authorization: Bearer <your_jwt_token>
```

### 响应格式

所有接口统一返回格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2025-11-05T13:36:29.134"
}
```

---

## 认证接口

### 1. 用户注册

创建新用户账号（公开接口，无需认证）。

**接口地址**

```
POST /api/users/auth/register
```

**请求头**

```http
Content-Type: application/json
```

**请求参数**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| username | string | 是 | 用户名（3-50字符） | "admin" |
| email | string | 是 | 邮箱地址 | "admin@example.com" |
| password | string | 是 | 密码（8-20字符） | "Admin@123456" |
| nickname | string | 否 | 昵称 | "管理员" |
| role | string | 否 | 用户角色 | "MANAGER" |
| termId | integer | 否 | 终端组ID | 1 |
| assignedSize | long | 否 | 分配空间（字节） | 10737418240 |

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@example.com",
    "password": "Admin@123456",
    "nickname": "管理员",
    "role": "MANAGER",
    "termId": 1,
    "assignedSize": 10737418240
  }'
```

```powershell
# PowerShell
$body = @{
    username = "admin"
    email = "admin@example.com"
    password = "Admin@123456"
    nickname = "管理员"
    role = "MANAGER"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/users/auth/register" `
  -Method Post -Body $body -ContentType "application/json"
```

**成功响应**

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "result": "success",
    "code": "200"
  },
  "timestamp": "2025-11-05T13:27:43.535"
}
```

**错误响应**

```json
{
  "code": 400,
  "message": "用户名已存在",
  "timestamp": "2025-11-05T13:27:45.123"
}
```

---

### 2. 用户登录

用户登录获取 JWT 令牌（公开接口，无需认证）。

**接口地址**

```
POST /api/users/auth/login
```

**请求参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| log | string | 是 | 用户名或邮箱 |
| pwd | string | 是 | 密码 |

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "log": "admin",
    "pwd": "Admin@123456"
  }'
```

```powershell
# PowerShell
Invoke-RestMethod -Uri "http://localhost:8080/api/users/auth/login" `
  -Method Post `
  -Body '{"log":"admin","pwd":"Admin@123456"}' `
  -ContentType "application/json"
```

**成功响应**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "result": "success",
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTc2MjMyMDk4OCwiZXhwIjoxNzYyNDA3Mzg4fQ.FeFecTO5Cnd5F-d0ibb7FA9N-0hWCX2VjFlagB9n8ZY",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTc2MjMyMDk4OSwiZXhwIjoxNzYyOTI1Nzg5fQ.56kl2rDnhZ9ZqKKookmcxV5KMwoUI5U_E3AvhONrqsg",
    "user": {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com",
      "nickname": "管理员",
      "role": "MANAGER",
      "userStatus": 0,
      "termId": null,
      "assignedSize": null
    }
  },
  "timestamp": "2025-11-05T13:36:29.174"
}
```

**错误响应**

```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "timestamp": "2025-11-05T13:36:30.123"
}
```

**使用 Token**

登录成功后，将 `token` 保存，后续请求需要携带：

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTc2MjMyMDk4OCwiZXhwIjoxNzYyNDA3Mzg4fQ.FeFecTO5Cnd5F-d0ibb7FA9N-0hWCX2VjFlagB9n8ZY
```

---

### 3. 刷新令牌

使用 refresh token 获取新的 access token（公开接口）。

**接口地址**

```
POST /api/users/auth/refresh
```

**请求参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| refreshToken | string | 是 | 刷新令牌 |

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }'
```

**成功响应**

```json
{
  "code": 200,
  "message": "令牌刷新成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  },
  "timestamp": "2025-11-05T13:40:00.000"
}
```

---

### 4. 获取当前用户信息

获取已登录用户的详细信息（需要认证）。

**接口地址**

```
GET /api/users/me
```

**请求头**

```http
Authorization: Bearer <your_jwt_token>
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取用户信息成功",
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "nickname": "管理员",
    "role": "MANAGER",
    "status": "ACTIVE",
    "termId": null,
    "assignedSize": null,
    "createdAt": "2025-11-05T13:27:43.535",
    "updatedAt": "2025-11-05T13:36:29.134",
    "lastLogin": "2025-11-05T13:36:29.078",
    "enabled": true,
    "accountNonExpired": true,
    "accountNonLocked": true,
    "credentialsNonExpired": true
  },
  "timestamp": "2025-11-05T13:37:03.689"
}
```

---

## 用户管理接口

以下接口需要 **MANAGER** 权限。

### 5. 获取所有用户

获取系统中所有用户列表（需要 MANAGER 权限）。

**接口地址**

```
GET /api/users
```

**请求头**

```http
Authorization: Bearer <manager_token>
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取用户列表成功",
  "data": [
    {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com",
      "nickname": "管理员",
      "role": "MANAGER",
      "status": "ACTIVE",
      "termId": null,
      "assignedSize": null,
      "createdAt": "2025-11-05T13:27:43.535",
      "lastLogin": "2025-11-05T13:36:29.078",
      "enabled": true
    },
    {
      "id": 2,
      "username": "editor1",
      "email": "editor@example.com",
      "nickname": "编辑员",
      "role": "EDITOR",
      "status": "ACTIVE",
      "termId": 1,
      "assignedSize": 10737418240,
      "createdAt": "2025-11-05T13:36:44.316",
      "lastLogin": "2025-11-05T13:37:33.621",
      "enabled": true
    }
  ],
  "timestamp": "2025-11-05T13:37:58.029"
}
```

**权限不足响应**

```json
{
  "timestamp": "2025-11-05T05:37:55.913+00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/api/users"
}
```

---

### 6. 分页查询用户

分页查询用户列表（需要 MANAGER 权限）。

**接口地址**

```
GET /api/users/page?page=0&size=10&sort=createdAt&direction=desc
```

**查询参数**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 0 | 页码（从0开始） |
| size | int | 否 | 10 | 每页数量 |
| sort | string | 否 | createdAt | 排序字段 |
| direction | string | 否 | desc | 排序方向（asc/desc） |

**请求示例**

```bash
curl -X GET "http://localhost:8080/api/users/page?page=0&size=5&sort=username&direction=asc" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**成功响应**

```json
{
  "code": 200,
  "message": "分页查询用户成功",
  "data": {
    "content": [ /* 用户列表 */ ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 5,
      "sort": {
        "sorted": true,
        "unsorted": false
      }
    },
    "totalElements": 2,
    "totalPages": 1,
    "last": true,
    "first": true,
    "size": 5,
    "number": 0
  },
  "timestamp": "2025-11-05T14:00:00.000"
}
```

---

### 7. 根据ID获取用户

获取指定用户的详细信息（需要 MANAGER 权限或本人）。

**接口地址**

```
GET /api/users/{id}
```

**路径参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |

**请求示例**

```bash
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取用户成功",
  "data": {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "nickname": "管理员",
    "role": "MANAGER",
    "status": "ACTIVE",
    "termId": null,
    "assignedSize": null,
    "createdAt": "2025-11-05T13:27:43.535",
    "updatedAt": "2025-11-05T13:36:29.134",
    "lastLogin": "2025-11-05T13:36:29.078",
    "enabled": true
  },
  "timestamp": "2025-11-05T14:00:00.000"
}
```

**错误响应**

```json
{
  "code": 404,
  "message": "用户不存在",
  "timestamp": "2025-11-05T14:00:00.000"
}
```

---

### 8. 创建用户

创建新用户（需要 MANAGER 权限）。

**接口地址**

```
POST /api/users
```

**请求头**

```http
Content-Type: application/json
Authorization: Bearer <manager_token>
```

**请求参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| email | string | 否 | 邮箱地址 |
| password | string | 是 | 密码 |
| nickname | string | 否 | 昵称 |
| role | string | 否 | 用户角色（枚举值） |
| status | string | 否 | 用户状态（默认ACTIVE） |
| termId | integer | 否 | 终端组ID |
| assignedSize | long | 否 | 分配空间 |

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer <manager_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "operator1",
    "email": "operator@example.com",
    "password": "Operator@123",
    "nickname": "操作员1",
    "role": "OPERATOR",
    "termId": 2
  }'
```

**成功响应**

```json
{
  "code": 200,
  "message": "创建用户成功",
  "data": {
    "id": 3,
    "username": "operator1",
    "email": "operator@example.com",
    "role": "OPERATOR",
    "status": "ACTIVE",
    "enabled": true
  },
  "timestamp": "2025-11-05T14:00:00.000"
}
```

---

### 9. 更新用户

更新用户信息（需要 MANAGER 权限或本人）。

**接口地址**

```
PUT /api/users/{id}
```

**路径参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |

**请求参数**

与创建用户相同（除了 password 不在此接口更新）。

**请求示例**

```bash
curl -X PUT http://localhost:8080/api/users/2 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "editor1",
    "email": "editor@example.com",
    "nickname": "高级编辑员",
    "role": "EDITOR",
    "assignedSize": 21474836480
  }'
```

**成功响应**

```json
{
  "code": 200,
  "message": "更新用户成功",
  "data": {
    "id": 2,
    "username": "editor1",
    "nickname": "高级编辑员",
    "assignedSize": 21474836480,
    "updatedAt": "2025-11-05T14:05:00.000"
  },
  "timestamp": "2025-11-05T14:05:00.000"
}
```

---

### 10. 删除用户

删除指定用户（需要 MANAGER 权限）。

**接口地址**

```
DELETE /api/users/{id}
```

**请求示例**

```bash
curl -X DELETE http://localhost:8080/api/users/3 \
  -H "Authorization: Bearer <manager_token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "删除用户成功",
  "data": null,
  "timestamp": "2025-11-05T14:00:00.000"
}
```

---

### 11. 重置密码

重置用户密码（需要 MANAGER 权限或本人）。

**接口地址**

```
POST /api/users/{id}/reset-password
```

**请求参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| newPassword | string | 是 | 新密码 |

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users/2/reset-password \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "newPassword": "NewPassword@123"
  }'
```

**成功响应**

```json
{
  "code": 200,
  "message": "密码重置成功",
  "data": null,
  "timestamp": "2025-11-05T14:00:00.000"
}
```

---

### 12. 启用/禁用用户

切换用户的启用状态（需要 MANAGER 权限）。

**接口地址**

```
POST /api/users/{id}/toggle-status
```

**请求示例**

```bash
curl -X POST http://localhost:8080/api/users/2/toggle-status \
  -H "Authorization: Bearer <manager_token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "用户状态切换成功",
  "data": null,
  "timestamp": "2025-11-05T14:00:00.000"
}
```

**说明**

- 禁用后，用户状态变为 `BANNED`，`enabled` 设为 `false`
- 启用后，用户状态变为 `ACTIVE`，`enabled` 设为 `true`
- 被禁用的用户无法登录

---

## 数据模型

### User 用户实体

```json
{
  "id": 1,                           // 用户ID（自增）
  "username": "admin",               // 用户名（唯一）
  "password": "$2a$10$...",          // 加密后的密码（BCrypt）
  "email": "admin@example.com",      // 邮箱地址
  "nickname": "管理员",              // 昵称
  "role": "MANAGER",                 // 用户角色（枚举）
  "status": "ACTIVE",                // 用户状态（枚举）
  "termId": 1,                       // 绑定的终端组ID
  "assignedSize": 10737418240,       // 分配的存储空间（字节）
  "createdAt": "2025-11-05T13:27:43.535",    // 创建时间
  "updatedAt": "2025-11-05T13:36:29.134",    // 更新时间
  "lastLogin": "2025-11-05T13:36:29.078",    // 最后登录时间
  "enabled": true,                   // 账户是否启用
  "accountNonExpired": true,         // 账户是否未过期
  "accountNonLocked": true,          // 账户是否未锁定
  "credentialsNonExpired": true      // 凭证是否未过期
}
```

### UserRole 用户角色枚举

| 枚举值 | 说明 | 权限等级 |
|--------|------|----------|
| MANAGER | 管理员 | 最高 |
| EDITOR | 编辑者 | 高 |
| OPERATOR | 操作员 | 中 |
| CONTRIBUTOR | 节目制作员 | 中 |
| AUDITOR | 审核员 | 中 |
| SUBSCRIBER | 订阅者 | 低 |
| SUPERVISOR | 监控者 | 低 |
| INVITEE | 受邀人 | 低 |
| GUEST | 未知角色 | 最低 |
| MONITOR | 监控者 | 低 |
| STATISTICIAN | 统计员 | 低 |

### UserStatus 用户状态枚举

| 枚举值 | Code | 说明 |
|--------|------|------|
| ACTIVE | 0 | 激活（正常使用） |
| BANNED | 1 | 封禁（无法登录） |
| TRASH | 2 | 回收站（软删除） |

---

## 错误码说明

### 通用错误码

| 错误码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或认证失败 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 业务错误码

| 错误码 | 消息 | 说明 |
|--------|------|------|
| 400 | 用户名已存在 | 注册时用户名重复 |
| 400 | 邮箱已存在 | 注册时邮箱重复 |
| 401 | 用户名或密码错误 | 登录凭证不正确 |
| 401 | 无效的刷新令牌 | refresh token 过期或无效 |
| 404 | 用户不存在 | 查询的用户ID不存在 |

---

## 使用示例

### 场景1：用户注册和登录流程

```bash
# 1. 注册新用户
curl -X POST http://localhost:8080/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456",
    "nickname": "测试用户",
    "role": "EDITOR"
  }'

# 2. 使用账号登录
curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "log": "testuser",
    "pwd": "Test@123456"
  }'

# 响应中获取 token
# {
#   "code": 200,
#   "data": {
#     "token": "eyJhbGc...",
#     "refreshToken": "eyJhbGc..."
#   }
# }

# 3. 使用 token 访问受保护的接口
export TOKEN="eyJhbGc..."
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer $TOKEN"
```

### 场景2：管理员管理用户

```bash
# 1. 管理员登录
TOKEN=$(curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{"log":"admin","pwd":"Admin@123456"}' | jq -r '.data.token')

# 2. 获取所有用户列表
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN"

# 3. 创建新用户
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "new@example.com",
    "password": "New@123456",
    "role": "OPERATOR"
  }'

# 4. 禁用用户
curl -X POST http://localhost:8080/api/users/3/toggle-status \
  -H "Authorization: Bearer $TOKEN"

# 5. 重置用户密码
curl -X POST http://localhost:8080/api/users/3/reset-password \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"newPassword": "Reset@123456"}'
```

### 场景3：Token 刷新

```bash
# 当 access token 即将过期时，使用 refresh token 获取新的 token

# 1. 使用 refresh token
curl -X POST http://localhost:8080/api/users/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }'

# 2. 获取新的 token
# {
#   "code": 200,
#   "data": {
#     "token": "eyJhbGc...",  // 新的 access token
#     "refreshToken": "eyJhbGc..."  // 新的 refresh token
#   }
# }
```

---

## PowerShell 使用示例

### 注册和登录

```powershell
# 注册
$registerBody = @{
    username = "testuser"
    email = "test@example.com"
    password = "Test@123456"
    nickname = "测试用户"
    role = "EDITOR"
} | ConvertTo-Json

$registerResponse = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/users/auth/register" `
    -Method Post `
    -Body $registerBody `
    -ContentType "application/json"

Write-Host "注册结果: $($registerResponse.message)"

# 登录
$loginBody = @{
    log = "testuser"
    pwd = "Test@123456"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/users/auth/login" `
    -Method Post `
    -Body $loginBody `
    -ContentType "application/json"

$token = $loginResponse.data.token
Write-Host "Token: $token"

# 使用 Token 访问
$headers = @{
    "Authorization" = "Bearer $token"
}

$currentUser = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/users/me" `
    -Method Get `
    -Headers $headers

Write-Host "当前用户: $($currentUser.data.username)"
```

### 用户管理操作

```powershell
# 设置管理员 Token
$adminToken = "<your_admin_token>"
$headers = @{
    "Authorization" = "Bearer $adminToken"
    "Content-Type" = "application/json"
}

# 获取所有用户
$users = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/users" `
    -Method Get `
    -Headers $headers

Write-Host "用户总数: $($users.data.Count)"
$users.data | Format-Table id, username, role, status

# 创建用户
$newUserBody = @{
    username = "newuser"
    email = "new@example.com"
    password = "New@123456"
    role = "OPERATOR"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/api/users" `
    -Method Post `
    -Body $newUserBody `
    -Headers $headers
```

---

## 权限控制说明

### 接口权限表

| 接口 | 方法 | 路径 | 所需权限 |
|------|------|------|----------|
| 用户注册 | POST | /users/auth/register | 公开 |
| 用户登录 | POST | /users/auth/login | 公开 |
| 刷新令牌 | POST | /users/auth/refresh | 公开 |
| 获取当前用户 | GET | /users/me | 已认证 |
| 获取用户列表 | GET | /users | MANAGER |
| 分页查询用户 | GET | /users/page | MANAGER |
| 获取指定用户 | GET | /users/{id} | MANAGER 或本人 |
| 创建用户 | POST | /users | MANAGER |
| 更新用户 | PUT | /users/{id} | MANAGER 或本人 |
| 删除用户 | DELETE | /users/{id} | MANAGER |
| 重置密码 | POST | /users/{id}/reset-password | MANAGER 或本人 |
| 切换状态 | POST | /users/{id}/toggle-status | MANAGER |

### 权限验证示例

```java
// 在 Controller 中使用 @PreAuthorize 注解
@PreAuthorize("hasRole('MANAGER')")  // 需要 MANAGER 角色

@PreAuthorize("hasRole('MANAGER') or @userService.findById(#id).get().username == authentication.name")  
// MANAGER 或本人可访问
```

---

## 数据库表结构

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    nickname VARCHAR(100),
    role VARCHAR(50),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    last_login TIMESTAMP,
    term_id INTEGER,
    assigned_size BIGINT,
    enabled BOOLEAN DEFAULT TRUE,
    account_non_expired BOOLEAN DEFAULT TRUE,
    account_non_locked BOOLEAN DEFAULT TRUE,
    credentials_non_expired BOOLEAN DEFAULT TRUE
);

-- 索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_term_id ON users(term_id);
CREATE INDEX idx_users_created_at ON users(created_at);
```

---

## 常见问题（FAQ）

### Q1: Token 有效期是多久？

**A:** 
- Access Token: 24小时（86400000毫秒）
- Refresh Token: 7天（604800000毫秒）

配置位置：`application.yml`

```yaml
jwt:
  secret: cloud-control-nexus-secret-key-2024
  expiration: 86400000      # 24小时
  refresh-expiration: 604800000  # 7天
```

### Q2: 如何修改 JWT 密钥？

**A:** 修改 `application.yml` 中的 `jwt.secret`

```yaml
jwt:
  secret: your-custom-secret-key-here  # 建议使用强随机字符串
```

**注意：** 修改密钥后，之前签发的所有 Token 都会失效。

### Q3: 忘记密码怎么办？

**A:** 管理员可以通过重置密码接口为用户重置：

```bash
curl -X POST http://localhost:8080/api/users/{userId}/reset-password \
  -H "Authorization: Bearer <manager_token>" \
  -H "Content-Type: application/json" \
  -d '{"newPassword": "New@Password123"}'
```

或直接修改数据库（需要加密）：

```sql
-- 使用 BCrypt 加密的密码（Test@123456）
UPDATE users 
SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMye/IH8c.fCRPnxfEUmYmEe1v.lV7Rq4yG'
WHERE username = 'admin';
```

### Q4: 如何批量创建用户？

**A:** 目前需要逐个调用创建接口。如需批量创建，可以：

1. 使用脚本循环调用
2. 直接向数据库导入（需要密码加密）
3. 扩展 API 添加批量创建接口

### Q5: 用户名和邮箱可以重复吗？

**A:** 不可以。数据库层面有唯一约束，应用层也有验证：

```
- username: UNIQUE 约束
- email: 可为空，但不能重复
```

### Q6: 如何查看用户的详细权限？

**A:** 查看用户的 `role` 字段和 `authorities`：

```bash
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <token>"

# 响应中的 authorities 字段
"authorities": [{"authority": "ROLE_MANAGER"}]
```

---

## 安全建议

### 1. 密码强度要求

当前配置：
- 最小长度：8字符
- 最大长度：20字符
- 建议包含：大小写字母、数字、特殊字符

可在 `UserRegisterRequest` 中添加自定义验证：

```java
@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,20}$",
         message = "密码必须包含大小写字母、数字和特殊字符")
private String password;
```

### 2. Token 安全

- ✅ 使用 HTTPS 传输 Token
- ✅ Token 存储在内存或 httpOnly cookie
- ❌ 不要在 URL 参数中传递 Token
- ❌ 不要在客户端 localStorage 中长期存储敏感 Token

### 3. 用户锁定策略

建议实现：
- 连续登录失败5次后锁定账户
- 锁定30分钟后自动解锁
- 管理员可手动解锁

### 4. 日志记录

系统自动记录：
- ✅ 用户注册时间
- ✅ 最后登录时间
- ✅ 用户信息更新时间

建议额外记录：
- 登录失败次数
- 操作审计日志
- 敏感操作记录

---

## 测试脚本

### 完整测试流程

```powershell
# PowerShell 测试脚本
$baseUrl = "http://localhost:8080/api"

Write-Host "=== 1. 测试用户注册 ==="
$registerBody = @{
    username = "testuser"
    email = "test@example.com"
    password = "Test@123456"
    nickname = "测试用户"
    role = "EDITOR"
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod `
        -Uri "$baseUrl/users/auth/register" `
        -Method Post `
        -Body $registerBody `
        -ContentType "application/json"
    
    Write-Host "✅ 注册成功: 用户ID = $($registerResponse.data.id)"
} catch {
    Write-Host "❌ 注册失败: $_"
    exit 1
}

Write-Host "`n=== 2. 测试用户登录 ==="
$loginBody = @{
    log = "testuser"
    pwd = "Test@123456"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod `
        -Uri "$baseUrl/users/auth/login" `
        -Method Post `
        -Body $loginBody `
        -ContentType "application/json"
    
    $token = $loginResponse.data.token
    Write-Host "✅ 登录成功"
    Write-Host "   Token: $($token.Substring(0,30))..."
} catch {
    Write-Host "❌ 登录失败: $_"
    exit 1
}

Write-Host "`n=== 3. 测试获取当前用户信息 ==="
$headers = @{
    "Authorization" = "Bearer $token"
}

try {
    $userInfo = Invoke-RestMethod `
        -Uri "$baseUrl/users/me" `
        -Method Get `
        -Headers $headers
    
    Write-Host "✅ 获取成功"
    Write-Host "   用户名: $($userInfo.data.username)"
    Write-Host "   角色: $($userInfo.data.role)"
    Write-Host "   状态: $($userInfo.data.status)"
} catch {
    Write-Host "❌ 获取失败: $_"
}

Write-Host "`n=== 4. 测试权限控制（应该403） ==="
try {
    $allUsers = Invoke-RestMethod `
        -Uri "$baseUrl/users" `
        -Method Get `
        -Headers $headers
    
    Write-Host "❌ 权限控制失败：EDITOR不应该访问用户列表"
} catch {
    if ($_.Exception.Response.StatusCode -eq 403) {
        Write-Host "✅ 权限控制正常：403 Forbidden"
    } else {
        Write-Host "❌ 意外错误: $_"
    }
}

Write-Host "`n=== 测试完成 ==="
```

---

## 数据库直接操作

### 查看所有用户

```bash
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  SELECT id, username, email, nickname, role, status, 
         created_at, last_login, term_id, assigned_size 
  FROM users 
  ORDER BY id;
"
```

### 手动创建管理员

```bash
# 密码: Admin@123456（已加密）
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  INSERT INTO users (username, password, email, nickname, role, status, enabled)
  VALUES (
    'superadmin',
    '\$2a\$10\$urYx3UUwdRyWJeyjDwfVyO3W8o6Fcsod.2As6OYY4q4D4o/MN2V1S',
    'superadmin@example.com',
    '超级管理员',
    'MANAGER',
    'ACTIVE',
    true
  );
"
```

### 清空用户数据

```bash
# 谨慎操作！
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  TRUNCATE TABLE users RESTART IDENTITY CASCADE;
"
```

---

## 性能优化建议

### 1. 缓存策略

```java
// 启用缓存（需要Redis可用）
@Cacheable(value = "users:id", key = "#id")
public Optional<User> findById(Long id) { ... }

@CacheEvict(value = "users:*", allEntries = true)
public User createUser(User user) { ... }
```

### 2. 分页查询

大量用户时必须使用分页：

```bash
# 每页10条，按创建时间倒序
GET /api/users/page?page=0&size=10&sort=createdAt&direction=desc
```

### 3. 查询优化

```java
// Repository 中的优化查询
@Query("SELECT new com.cloudcontrol.nexus.modules.user.dto.UserSummary(u.id, u.username, u.role) FROM User u")
List<UserSummary> findUserSummaries();  // 只查询必要字段
```

---

## 附录

### A. 完整的接口清单

| 序号 | 接口名称 | 方法 | 路径 | 权限 |
|------|----------|------|------|------|
| 1 | 用户注册 | POST | /users/auth/register | 公开 |
| 2 | 用户登录 | POST | /users/auth/login | 公开 |
| 3 | 刷新令牌 | POST | /users/auth/refresh | 公开 |
| 4 | 获取当前用户 | GET | /users/me | 已认证 |
| 5 | 获取所有用户 | GET | /users | MANAGER |
| 6 | 分页查询用户 | GET | /users/page | MANAGER |
| 7 | 根据ID获取用户 | GET | /users/{id} | MANAGER/本人 |
| 8 | 创建用户 | POST | /users | MANAGER |
| 9 | 更新用户 | PUT | /users/{id} | MANAGER/本人 |
| 10 | 删除用户 | DELETE | /users/{id} | MANAGER |
| 11 | 重置密码 | POST | /users/{id}/reset-password | MANAGER/本人 |
| 12 | 切换状态 | POST | /users/{id}/toggle-status | MANAGER |

### B. Postman 集合

可以导入以下 JSON 创建 Postman 测试集合：

```json
{
  "info": {
    "name": "CloudControlNexus - User API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080/api"
    },
    {
      "key": "token",
      "value": ""
    }
  ],
  "item": [
    {
      "name": "1. 用户注册",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "url": "{{baseUrl}}/users/auth/register",
        "body": {
          "mode": "raw",
          "raw": "{\n  \"username\": \"testuser\",\n  \"email\": \"test@example.com\",\n  \"password\": \"Test@123456\",\n  \"nickname\": \"测试用户\",\n  \"role\": \"EDITOR\"\n}"
        }
      }
    },
    {
      "name": "2. 用户登录",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "url": "{{baseUrl}}/users/auth/login",
        "body": {
          "mode": "raw",
          "raw": "{\n  \"log\": \"testuser\",\n  \"pwd\": \"Test@123456\"\n}"
        }
      }
    }
  ]
}
```

---

## 联系方式

如有问题或建议，请联系开发团队。

---

**文档版本**: 1.0.0  
**最后更新**: 2025-11-05  
**维护者**: CloudControl Team

