# Terminal 模块 API 文档

## 概述

Terminal 模块提供了播控终端设备管理的完整功能，包括终端注册、登录、心跳监控、设备参数管理、GPS定位以及终端分组管理。

**基础URL**: `http://localhost:8080/api`

---

## 目录

1. [终端管理 API](#终端管理-api)
   - [终端注册](#1-终端注册)
   - [终端登录](#2-终端登录)
   - [获取所有终端](#3-获取所有终端)
   - [分页查询终端](#4-分页查询终端)
   - [根据ID查询终端](#5-根据id查询终端)
   - [创建终端](#6-创建终端)
   - [更新终端](#7-更新终端)
   - [删除终端](#8-删除终端)
   - [更新心跳](#9-更新心跳)
   - [获取在线终端](#10-获取在线终端)
   - [获取离线终端](#11-获取离线终端)
   - [根据终端组查询](#12-根据终端组查询)

2. [终端组管理 API](#终端组管理-api)
   - [创建终端组](#1-创建终端组)
   - [获取所有终端组](#2-获取所有终端组)
   - [获取根终端组](#3-获取根终端组)
   - [根据ID查询终端组](#4-根据id查询终端组)
   - [更新终端组](#5-更新终端组)
   - [删除终端组](#6-删除终端组)

3. [数据模型](#数据模型)
4. [状态码说明](#状态码说明)
5. [错误处理](#错误处理)

---

## 终端管理 API

### 1. 终端注册

终端设备首次注册到系统。

**请求**
```http
POST /terminals/auth/register
Content-Type: application/json
```

**请求体**
```json
{
  "name": "terminal001",
  "password": "123456",
  "deviceName": "DEVICE_001",
  "devicestatus": "online",
  "url": "https://cloud.example.com",
  "internet": true
}
```

**请求参数说明**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | string | 是 | 终端账号名称 |
| password | string | 是 | 终端密码 |
| deviceName | string | 否 | 设备名称，为空时自动生成（格式：CLCA_XXXXXXXX）|
| devicestatus | string | 否 | 设备状态（online/offline/sleep等）|
| url | string | 否 | 云平台地址 |
| internet | boolean | 否 | 是否联网，默认true |

**响应示例**
```json
{
  "code": 200,
  "message": "终端注册成功",
  "data": {
    "serialNo": 1,
    "deviceName": "DEVICE_001",
    "result": "success",
    "message": "终端注册成功"
  },
  "timestamp": "2025-11-05T16:37:01.710"
}
```

---

### 2. 终端登录

终端设备登录系统，更新心跳时间和在线状态。

**请求**
```http
POST /terminals/auth/login
Content-Type: application/json
```

**请求体**
```json
{
  "name": "terminal001",
  "password": "123456",
  "devicestatus": "online",
  "internet": true
}
```

**响应示例**
```json
{
  "code": 200,
  "message": "终端登录成功",
  "data": {
    "serialNo": 1,
    "deviceName": "DEVICE_001",
    "accountName": "terminal001",
    "status": "ONLINE",
    "lastHeartbeat": "2025-11-05T16:37:07.277",
    "createdAt": "2025-11-05T16:37:01.693"
  },
  "timestamp": "2025-11-05T16:37:07.320"
}
```

---

### 3. 获取所有终端

获取系统中的所有终端设备。

**请求**
```http
GET /terminals
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取终端列表成功",
  "data": [
    {
      "serialNo": 1,
      "deviceName": "DEVICE_001",
      "accountName": "terminal001",
      "ledDescription": "北京海淀区广告屏",
      "lastHeartbeat": "2025-11-05T16:37:07.277",
      "status": "OFFLINE",
      "brightness": 80,
      "volume": 10,
      "lat": 39.9,
      "lng": 116.4,
      "createdAt": "2025-11-05T16:37:01.693"
    }
  ],
  "timestamp": "2025-11-05T16:38:28.445"
}
```

---

### 4. 分页查询终端

分页获取终端列表。

**请求**
```http
GET /terminals/page?page=0&size=10&sort=createdAt&direction=desc
Authorization: Bearer <token>
```

**查询参数**
| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 0 | 页码（从0开始）|
| size | int | 否 | 10 | 每页大小 |
| sort | string | 否 | createdAt | 排序字段 |
| direction | string | 否 | desc | 排序方向（asc/desc）|

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "分页查询终端成功",
  "data": {
    "content": [...],
    "totalElements": 3,
    "totalPages": 1,
    "size": 10,
    "number": 0,
    "first": true,
    "last": true
  },
  "timestamp": "2025-11-05T16:38:38.569"
}
```

---

### 5. 根据ID查询终端

查询指定序列号的终端详细信息。

**请求**
```http
GET /terminals/{serialNo}
Authorization: Bearer <token>
```

**路径参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| serialNo | int | 终端序列号 |

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取终端成功",
  "data": {
    "serialNo": 1,
    "deviceName": "DEVICE_001",
    "accountName": "terminal001",
    "ledDescription": "北京海淀区广告屏",
    "status": "OFFLINE",
    "brightness": 80,
    "volume": 10,
    "lat": 39.9,
    "lng": 116.4
  },
  "timestamp": "2025-11-05T16:38:33.123"
}
```

---

### 6. 创建终端

创建新的终端设备（管理员操作）。

**请求**
```http
POST /terminals
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**
```json
{
  "deviceName": "DEVICE_002",
  "accountName": "terminal002",
  "password": "password123",
  "ledDescription": "上海浦东广告屏",
  "brightness": 100,
  "volume": 8
}
```

**权限要求**: `MANAGER`, `OPERATOR`

**响应示例**
```json
{
  "code": 200,
  "message": "创建终端成功",
  "data": {
    "serialNo": 2,
    "deviceName": "DEVICE_002",
    "accountName": "terminal002",
    "status": "OFFLINE"
  },
  "timestamp": "2025-11-05T16:40:15.234"
}
```

---

### 7. 更新终端

更新终端设备信息。

**请求**
```http
PUT /terminals/{serialNo}
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**
```json
{
  "ledDescription": "北京海淀区广告屏",
  "brightness": 80,
  "volume": 10,
  "lat": 39.9,
  "lng": 116.4,
  "inputMode": "hdmi",
  "program": "节目01"
}
```

**权限要求**: `MANAGER`, `OPERATOR`

**响应示例**
```json
{
  "code": 200,
  "message": "更新终端成功",
  "data": {
    "serialNo": 1,
    "deviceName": "DEVICE_001",
    "ledDescription": "北京海淀区广告屏",
    "brightness": 80,
    "volume": 10,
    "lat": 39.9,
    "lng": 116.4
  },
  "timestamp": "2025-11-05T16:38:31.567"
}
```

---

### 8. 删除终端

删除指定的终端设备。

**请求**
```http
DELETE /terminals/{serialNo}
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`

**响应示例**
```json
{
  "code": 200,
  "message": "删除终端成功",
  "data": null,
  "timestamp": "2025-11-05T16:42:10.123"
}
```

---

### 9. 更新心跳

更新终端心跳时间，自动更新在线状态。

**请求**
```http
POST /terminals/{serialNo}/heartbeat
```

**说明**: 此接口为公开接口，无需认证。系统根据最后心跳时间判断终端是否在线（5分钟内有心跳视为在线）。

**响应示例**
```json
{
  "code": 200,
  "message": "心跳更新成功",
  "data": {
    "serialNo": 2,
    "deviceName": "CLCA_9ABEB9BB",
    "status": "ONLINE",
    "lastHeartbeat": "2025-11-05T16:38:09.661"
  },
  "timestamp": "2025-11-05T16:38:09.715"
}
```

---

### 10. 获取在线终端

获取当前在线的所有终端（5分钟内有心跳）。

**请求**
```http
GET /terminals/online
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取在线终端成功",
  "data": [
    {
      "serialNo": 1,
      "deviceName": "DEVICE_001",
      "status": "ONLINE",
      "lastHeartbeat": "2025-11-05T16:37:07.277"
    },
    {
      "serialNo": 2,
      "deviceName": "CLCA_9ABEB9BB",
      "status": "ONLINE",
      "lastHeartbeat": "2025-11-05T16:38:09.661"
    }
  ],
  "timestamp": "2025-11-05T16:38:29.123"
}
```

---

### 11. 获取离线终端

获取离线的终端（超过5分钟未心跳或从未心跳）。

**请求**
```http
GET /terminals/offline
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取离线终端成功",
  "data": [
    {
      "serialNo": 3,
      "deviceName": "DEVICE_003",
      "status": "OFFLINE",
      "lastHeartbeat": "2025-11-05T10:00:00.000"
    }
  ],
  "timestamp": "2025-11-05T16:40:00.000"
}
```

---

### 12. 根据终端组查询

查询指定终端组下的所有终端。

**请求**
```http
GET /terminals/group/{groupId}
Authorization: Bearer <token>
```

**路径参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| groupId | long | 终端组ID |

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取终端组的终端列表成功",
  "data": [
    {
      "serialNo": 1,
      "deviceName": "DEVICE_001",
      "accountName": "terminal001"
    }
  ],
  "timestamp": "2025-11-05T16:45:00.000"
}
```

---

## 终端组管理 API

### 1. 创建终端组

创建新的终端组，支持层级结构。

**请求**
```http
POST /terminals/groups
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**
```json
{
  "name": "北京分组",
  "description": "北京地区的终端",
  "sortOrder": 1,
  "enabled": true
}
```

**请求参数说明**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | string | 是 | 终端组名称 |
| description | string | 否 | 终端组描述 |
| sortOrder | int | 否 | 排序序号 |
| enabled | boolean | 否 | 是否启用，默认true |

**权限要求**: `MANAGER`, `OPERATOR`

**响应示例**
```json
{
  "code": 200,
  "message": "创建终端组成功",
  "data": {
    "id": 1,
    "name": "北京分组",
    "description": "北京地区的终端",
    "sortOrder": 1,
    "enabled": true,
    "createdAt": "2025-11-05T16:38:29.321"
  },
  "timestamp": "2025-11-05T16:38:29.456"
}
```

---

### 2. 获取所有终端组

获取系统中的所有终端组。

**请求**
```http
GET /terminals/groups
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取终端组列表成功",
  "data": [
    {
      "id": 1,
      "name": "北京分组",
      "description": "北京地区的终端",
      "enabled": true
    },
    {
      "id": 2,
      "name": "上海分组",
      "description": "上海地区的终端",
      "enabled": true
    }
  ],
  "timestamp": "2025-11-05T16:38:30.123"
}
```

---

### 3. 获取根终端组

获取所有根终端组（无父组的顶级组）。

**请求**
```http
GET /terminals/groups/root
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取根终端组成功",
  "data": [
    {
      "id": 1,
      "name": "北京分组",
      "description": "北京地区的终端"
    }
  ],
  "timestamp": "2025-11-05T16:45:00.000"
}
```

---

### 4. 根据ID查询终端组

查询指定ID的终端组详细信息。

**请求**
```http
GET /terminals/groups/{id}
Authorization: Bearer <token>
```

**路径参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 终端组ID |

**权限要求**: `MANAGER`, `OPERATOR`, `EDITOR`

**响应示例**
```json
{
  "code": 200,
  "message": "获取终端组成功",
  "data": {
    "id": 1,
    "name": "北京分组",
    "description": "北京地区的终端",
    "sortOrder": 1,
    "enabled": true
  },
  "timestamp": "2025-11-05T16:46:00.000"
}
```

---

### 5. 更新终端组

更新终端组信息。

**请求**
```http
PUT /terminals/groups/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**
```json
{
  "name": "北京总部",
  "description": "北京总部区域终端",
  "sortOrder": 1,
  "enabled": true
}
```

**权限要求**: `MANAGER`, `OPERATOR`

**响应示例**
```json
{
  "code": 200,
  "message": "更新终端组成功",
  "data": {
    "id": 1,
    "name": "北京总部",
    "description": "北京总部区域终端",
    "sortOrder": 1,
    "enabled": true
  },
  "timestamp": "2025-11-05T16:47:00.000"
}
```

---

### 6. 删除终端组

删除指定的终端组。

**请求**
```http
DELETE /terminals/groups/{id}
Authorization: Bearer <token>
```

**权限要求**: `MANAGER`

**响应示例**
```json
{
  "code": 200,
  "message": "删除终端组成功",
  "data": null,
  "timestamp": "2025-11-05T16:48:00.000"
}
```

---

## 数据模型

### Terminal（终端）

```json
{
  "serialNo": 1,                          // 终端序列号（主键）
  "deviceName": "DEVICE_001",             // 设备名称（唯一）
  "accountName": "terminal001",           // 终端账号名
  "ledDescription": "北京海淀区广告屏",    // 设备描述
  "lastHeartbeat": "2025-11-05T16:37:07", // 最后心跳时间
  "status": "ONLINE",                     // 终端状态
  "powerStatus": 1,                       // 电源状态（0=睡眠, 1=唤醒）
  "brightness": 80,                       // 亮度（0-255）
  "colortemp": 6500,                      // 色温（2000-10000）
  "volume": 10,                           // 音量（0-15）
  "inputMode": "hdmi",                    // 信号源（hdmi/dvi）
  "language": "zh_CN",                    // 语言设置
  "country": "CN",                        // 地区设置
  "timezoneId": "Asia/Shanghai",          // 时区ID
  "timezone": 8.0,                        // 时区偏移
  "isAutoTime": 1,                        // 自动同步时间（0=否, 1=是）
  "program": "节目01",                    // 当前播放节目
  "programType": "video",                 // 节目类型
  "gpsReportInterval": 300,               // GPS上报间隔（秒）
  "sensorReportInterval": 60,             // 监控上报间隔（秒）
  "contentReportStatus": 1,               // 内容上报开关（0=关, 1=开）
  "logReport": "on",                      // 日志上报开关
  "rotateProgramVsnsReport": "on",        // 轮播节目上报开关
  "lat": 39.9,                            // GPS纬度
  "lng": 116.4,                           // GPS经度
  "extra": "{}",                          // 扩展字段（JSON）
  "createdAt": "2025-11-05T16:37:01",     // 创建时间
  "updatedAt": "2025-11-05T16:38:31"      // 更新时间
}
```

### TerminalGroup（终端组）

```json
{
  "id": 1,                                // 终端组ID
  "name": "北京分组",                     // 终端组名称
  "description": "北京地区的终端",         // 描述
  "parentId": null,                       // 父组ID（支持层级）
  "sortOrder": 1,                         // 排序序号
  "enabled": true,                        // 是否启用
  "createdAt": "2025-11-05T16:38:29",     // 创建时间
  "updatedAt": "2025-11-05T16:38:29"      // 更新时间
}
```

### TerminalStatus（终端状态枚举）

| 状态 | 说明 |
|------|------|
| ONLINE | 在线 |
| OFFLINE | 离线 |
| SLEEP | 睡眠中 |
| REBOOTING | 重启中 |
| MAINTENANCE | 维护中 |
| ERROR | 错误 |
| UNKNOWN | 未知 |

---

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权（未登录或token无效）|
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 错误处理

所有错误响应遵循统一格式：

```json
{
  "code": 400,
  "message": "设备名称已存在",
  "data": null,
  "timestamp": "2025-11-05T16:50:00.000"
}
```

**常见错误示例**

1. **设备名称已存在**
```json
{
  "code": 400,
  "message": "设备名称已存在",
  "timestamp": "2025-11-05T16:50:00.000"
}
```

2. **终端不存在**
```json
{
  "code": 404,
  "message": "终端不存在",
  "timestamp": "2025-11-05T16:50:00.000"
}
```

3. **密码错误**
```json
{
  "code": 401,
  "message": "密码错误",
  "timestamp": "2025-11-05T16:50:00.000"
}
```

4. **权限不足**
```json
{
  "code": 403,
  "message": "权限不足",
  "timestamp": "2025-11-05T16:50:00.000"
}
```

---

## 使用示例

### PowerShell 示例

#### 1. 终端注册
```powershell
$body = @{
    name = "terminal001"
    password = "123456"
    deviceName = "DEVICE_001"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/terminals/auth/register" `
    -Method Post -ContentType "application/json" -Body $body
```

#### 2. 终端登录
```powershell
$body = @{
    name = "terminal001"
    password = "123456"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/terminals/auth/login" `
    -Method Post -ContentType "application/json" -Body $body
```

#### 3. 获取所有终端（需要token）
```powershell
$headers = @{
    "Authorization" = "Bearer YOUR_TOKEN_HERE"
}

Invoke-RestMethod -Uri "http://localhost:8080/api/terminals" `
    -Method Get -Headers $headers
```

#### 4. 更新心跳
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/terminals/1/heartbeat" `
    -Method Post
```

### cURL 示例

#### 1. 终端注册
```bash
curl -X POST http://localhost:8080/api/terminals/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "terminal001",
    "password": "123456",
    "deviceName": "DEVICE_001"
  }'
```

#### 2. 获取所有终端
```bash
curl -X GET http://localhost:8080/api/terminals \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 注意事项

1. **在线状态判断**: 系统根据最后心跳时间判断终端是否在线，5分钟内有心跳视为在线
2. **设备名称唯一性**: 设备名称必须唯一，注册时如不提供会自动生成
3. **密码加密**: 终端密码在存储前会使用BCrypt加密
4. **公开接口**: 注册、登录、心跳接口无需认证，其他接口需要JWT token
5. **权限控制**: 
   - 查询操作: MANAGER, OPERATOR, EDITOR
   - 创建/更新: MANAGER, OPERATOR
   - 删除: 仅MANAGER
6. **GPS坐标**: lat（纬度）和lng（经度）使用浮点数存储
7. **终端组层级**: 支持多级终端组结构，通过parentId关联

---

## 更新日志

### v1.0.0 (2025-11-05)
- 初始版本发布
- 实现终端注册、登录、心跳监控
- 实现终端CRUD操作
- 实现终端组管理
- 支持GPS定位
- 支持设备参数管理

---

**文档版本**: v1.0.0  
**最后更新**: 2025-11-05  
**维护者**: CloudControl Team

