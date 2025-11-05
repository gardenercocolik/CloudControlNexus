# 指令模块 API 使用指南

本文档提供指令（Command）模块的完整 API 接口说明和使用示例。

## 目录

- [基础信息](#基础信息)
- [指令管理接口](#指令管理接口)
- [指令结果接口](#指令结果接口)
- [指令类型说明](#指令类型说明)
- [数据模型](#数据模型)
- [使用示例](#使用示例)

---

## 基础信息

### 服务地址

- **开发环境**: `http://localhost:8080/api`
- **生产环境**: 根据部署配置

### 认证方式

所有接口都需要在请求头中携带 JWT Token：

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
  "timestamp": "2025-11-05T16:23:15.324"
}
```

---

## 指令管理接口

### 1. 创建指令

向指定终端发送指令。

**接口地址**

```
POST /api/commands
```

**请求头**

```http
Content-Type: application/json
Authorization: Bearer <token>
```

**权限要求**

需要 `MANAGER`、`OPERATOR` 或 `EDITOR` 角色。

**请求参数**

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| terminalId | integer | 是 | 终端ID | 1001 |
| cmdNum | integer | 是 | 指令类型编号 | 0 |
| value | object | 否 | 指令参数值 | 128 |

**指令类型编号说明** (详见[指令类型说明](#指令类型说明))

| cmdNum | 指令类型 | value示例 |
|--------|----------|-----------|
| 0 | brightness（亮度） | 0-255 |
| 1 | upgrade（升级） | "http://update.url" |
| 2 | reboot（重启） | null |
| 11 | volume（音量） | 0-15 |

**请求示例**

```bash
# 调节亮度到128
curl -X POST http://localhost:8080/api/commands \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "terminalId": 1001,
    "cmdNum": 0,
    "value": 128
  }'
```

```powershell
# PowerShell
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

$body = @{
    terminalId = 1001
    cmdNum = 0
    value = 128
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/commands" `
  -Method Post -Body $body -Headers $headers
```

**成功响应**

```json
{
  "code": 200,
  "message": "指令创建成功",
  "data": {
    "id": 1,
    "terminalId": 1001,
    "cmdNum": 0,
    "cmdType": "brightness",
    "status": "PENDING",
    "requestBody": "{\"brightness\":128}",
    "createdAt": "2025-11-05T16:20:30.123",
    "userId": null
  },
  "timestamp": "2025-11-05T16:20:30.123"
}
```

---

### 2. 获取所有指令

获取系统中所有指令列表。

**接口地址**

```
GET /api/commands
```

**权限要求**

需要 `MANAGER`、`OPERATOR` 或 `EDITOR` 角色。

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取指令列表成功",
  "data": [
    {
      "id": 1,
      "terminalId": 1001,
      "cmdNum": 0,
      "cmdType": "brightness",
      "status": "EXECUTING",
      "requestBody": "{\"brightness\":128}",
      "executedAt": "2025-11-05T16:23:15.324"
    },
    {
      "id": 2,
      "terminalId": 1001,
      "cmdNum": 2,
      "cmdType": "reboot",
      "status": "CANCELLED"
    }
  ],
  "timestamp": "2025-11-05T16:24:00.000"
}
```

---

### 3. 分页查询指令

分页查询指令列表。

**接口地址**

```
GET /api/commands/page?page=0&size=10&sort=createdAt&direction=desc
```

**查询参数**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 0 | 页码（从0开始） |
| size | int | 否 | 10 | 每页数量 |
| sort | string | 否 | createdAt | 排序字段 |
| direction | string | 否 | desc | 排序方向 |

**请求示例**

```bash
curl -X GET "http://localhost:8080/api/commands/page?page=0&size=5" \
  -H "Authorization: Bearer <token>"
```

---

### 4. 根据ID获取指令

获取指定指令的详细信息。

**接口地址**

```
GET /api/commands/{id}
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/1 \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取指令成功",
  "data": {
    "id": 1,
    "terminalId": 1001,
    "cmdNum": 0,
    "cmdType": "brightness",
    "status": "EXECUTING",
    "method": null,
    "requestUrl": null,
    "requestBody": "{\"brightness\":128}",
    "responseBody": null,
    "responseCode": null,
    "createdAt": "2025-11-05T16:20:30.123",
    "updatedAt": "2025-11-05T16:23:15.324",
    "executedAt": "2025-11-05T16:23:15.324",
    "userId": null
  },
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

### 5. 根据终端ID获取指令

获取指定终端的所有指令。

**接口地址**

```
GET /api/commands/terminal/{terminalId}
```

**路径参数**

| 参数 | 类型 | 说明 |
|------|------|------|
| terminalId | integer | 终端ID |

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/terminal/1001 \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取终端指令列表成功",
  "data": [
    {
      "id": 1,
      "terminalId": 1001,
      "cmdType": "brightness",
      "status": "EXECUTING"
    },
    {
      "id": 2,
      "terminalId": 1001,
      "cmdType": "reboot",
      "status": "CANCELLED"
    },
    {
      "id": 3,
      "terminalId": 1001,
      "cmdType": "volume",
      "status": "PENDING"
    }
  ],
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

### 6. 获取待执行的指令

获取所有状态为 PENDING 的指令。

**接口地址**

```
GET /api/commands/pending
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/pending \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取待执行指令成功",
  "data": [
    {
      "id": 3,
      "terminalId": 1001,
      "cmdType": "volume",
      "status": "PENDING",
      "requestBody": "{\"musicvolume\":10}"
    },
    {
      "id": 4,
      "terminalId": 1002,
      "cmdType": "brightness",
      "status": "PENDING",
      "requestBody": "{\"brightness\":200}"
    }
  ],
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

### 7. 获取指定终端的待执行指令

**接口地址**

```
GET /api/commands/terminal/{terminalId}/pending
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/terminal/1001/pending \
  -H "Authorization: Bearer <token>"
```

---

### 8. 执行指令

将指令状态从 PENDING 改为 EXECUTING。

**接口地址**

```
POST /api/commands/{id}/execute
```

**权限要求**

需要 `MANAGER` 或 `OPERATOR` 角色。

**请求示例**

```bash
curl -X POST http://localhost:8080/api/commands/1/execute \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "指令执行中",
  "data": {
    "id": 1,
    "status": "EXECUTING",
    "executedAt": "2025-11-05T16:23:15.324"
  },
  "timestamp": "2025-11-05T16:23:15.324"
}
```

**错误响应**

```json
{
  "code": 400,
  "message": "只能执行待执行状态的指令",
  "timestamp": "2025-11-05T16:23:15.324"
}
```

---

### 9. 取消指令

取消待执行或执行中的指令。

**接口地址**

```
POST /api/commands/{id}/cancel
```

**权限要求**

需要 `MANAGER` 或 `OPERATOR` 角色。

**请求示例**

```bash
curl -X POST http://localhost:8080/api/commands/2/cancel \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "指令已取消",
  "data": {
    "id": 2,
    "status": "CANCELLED"
  },
  "timestamp": "2025-11-05T16:23:20.000"
}
```

**错误响应**

```json
{
  "code": 400,
  "message": "已完成的指令无法取消",
  "timestamp": "2025-11-05T16:23:20.000"
}
```

---

### 10. 删除指令

删除指定的指令。

**接口地址**

```
DELETE /api/commands/{id}
```

**权限要求**

需要 `MANAGER` 角色。

**请求示例**

```bash
curl -X DELETE http://localhost:8080/api/commands/3 \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "删除指令成功",
  "data": null,
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

### 11. 获取指令类型列表

获取系统支持的所有指令类型（公开接口）。

**接口地址**

```
GET /api/commands/types
```

**权限要求**

无需认证（公开接口）。

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/types
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取指令类型列表成功",
  "data": [
    {
      "cmdNum": 0,
      "cmdType": "brightness",
      "description": "亮度指令",
      "karma": 2,
      "authorUrl": "api/brightness"
    },
    {
      "cmdNum": 1,
      "cmdType": "upgrade",
      "description": "升级指令",
      "karma": 0,
      "authorUrl": "api/update"
    },
    {
      "cmdNum": 2,
      "cmdType": "reboot",
      "description": "重启指令",
      "karma": 1,
      "authorUrl": "api/action"
    }
    // ... 更多指令类型
  ],
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

## 指令结果接口

### 12. 获取指令执行结果

获取指定指令的执行结果。

**接口地址**

```
GET /api/commands/{id}/result
```

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/1/result \
  -H "Authorization: Bearer <token>"
```

**成功响应**

```json
{
  "code": 200,
  "message": "获取指令结果成功",
  "data": {
    "id": 1,
    "commandId": 1,
    "exitCode": 0,
    "stdout": "命令执行成功",
    "stderr": "",
    "startedAt": "2025-11-05T16:23:15.324",
    "finishedAt": "2025-11-05T16:23:16.456",
    "durationMs": 1132,
    "errorMessage": null,
    "environment": "{\"os\":\"linux\",\"version\":\"1.0\"}",
    "createdAt": "2025-11-05T16:23:15.324"
  },
  "timestamp": "2025-11-05T16:25:00.000"
}
```

**不存在响应**

```json
{
  "code": 404,
  "message": "指令结果不存在",
  "timestamp": "2025-11-05T16:25:00.000"
}
```

---

### 13. 获取所有指令结果

获取系统中所有指令执行结果。

**接口地址**

```
GET /api/commands/results
```

**权限要求**

需要 `MANAGER` 或 `OPERATOR` 角色。

**请求示例**

```bash
curl -X GET http://localhost:8080/api/commands/results \
  -H "Authorization: Bearer <token>"
```

---

## 指令类型说明

### 完整指令类型列表

| cmdNum | cmdType | 描述 | karma | value 类型 | value 说明 |
|--------|---------|------|-------|------------|------------|
| 0 | brightness | 亮度指令 | 2 | integer | 0-255 |
| 1 | upgrade | 升级指令 | 0 | string | 升级包URL |
| 2 | reboot | 重启指令 | 1 | null | 无需参数 |
| 3 | screenshot | 截屏指令 | 0 | null | 无需参数 |
| 4 | sleep | 睡眠指令 | 1 | null | 无需参数 |
| 5 | wakeup | 唤醒指令 | 1 | null | 无需参数 |
| 6 | boardRelay | 板载继电器控制 | 2 | array | JSON数组 |
| 7 | relay | 继电器控制 | 2 | array | JSON数组 |
| 8 | clearCache | 清理缓存 | 3 | null | 无需参数 |
| 9 | colortemp | 色温调节 | 2 | integer | 2000-10000 |
| 10 | switchSignalSource | 切换信号源 | 2 | string | "hdmi"或"dvi" |
| 11 | volume | 音量控制 | 2 | integer | 0-15 |
| 12 | localeSetting | 语言地区设置 | 2 | object | JSON对象 |
| 13 | timezoneSetting | 时区设置 | 2 | object | JSON对象 |
| 14 | gpsReportInterval | GPS上报间隔 | 1 | integer | ≥0 |
| 15 | sensorReportInterval | 监控上报间隔 | 1 | string | JSON字符串 |
| 16 | contentReportSwitch | 内容上报开关 | 2 | integer | 0或1 |
| 17 | logReportSwitch | 日志上报开关 | 2 | string | "on"或"off" |
| 18 | networkStatusReport | 网络状态上报 | 0 | null | 无需参数 |
| 19 | rotateProgramReportSwitch | 轮播节目上报开关 | 2 | string | "on"或"off" |
| 20 | updateProgram | 更新节目 | 0 | string | 节目信息 |
| 21 | switchProgram | 切换节目 | 2 | object | 节目参数 |
| 22 | clearPrograms | 清空节目 | 3 | null | 无需参数 |
| 23 | deleteProgram | 删除节目 | 3 | object | 节目标识 |
| 24 | currentLogReport | 日志上报 | 0 | null | 无需参数 |

### 指令参数示例

#### 亮度调节 (cmdNum=0)
```json
{
  "terminalId": 1001,
  "cmdNum": 0,
  "value": 128  // 0-255
}
// 生成请求体: {"brightness":128}
```

#### 音量控制 (cmdNum=11)
```json
{
  "terminalId": 1001,
  "cmdNum": 11,
  "value": 10  // 0-15
}
// 生成请求体: {"musicvolume":10}
```

#### 重启 (cmdNum=2)
```json
{
  "terminalId": 1001,
  "cmdNum": 2
  // 无需value
}
// 生成请求体: {"command":"reboot"}
```

#### 切换信号源 (cmdNum=10)
```json
{
  "terminalId": 1001,
  "cmdNum": 10,
  "value": "hdmi"  // "hdmi" 或 "dvi"
}
// 生成请求体: {"inputmode":"hdmi"}
```

#### 继电器控制 (cmdNum=7)
```json
{
  "terminalId": 1001,
  "cmdNum": 7,
  "value": "[{\"relay\":1,\"delay\":0,\"status\":1}]"
}
// 生成请求体: [{"relay":1,"delay":0,"status":1}]
```

---

## 数据模型

### Command 指令实体

```json
{
  "id": 1,                           // 指令ID（自增）
  "terminalId": 1001,               // 终端ID
  "cmdNum": 0,                      // 指令类型编号
  "cmdType": "brightness",          // 指令类型名称
  "status": "PENDING",              // 指令状态（枚举）
  "method": "POST",                 // HTTP方法
  "requestUrl": "api/brightness",   // 请求URL
  "requestBody": "{\"brightness\":128}",  // 请求体
  "responseBody": null,             // 响应体
  "responseCode": null,             // HTTP响应码
  "createdAt": "2025-11-05T16:20:30.123",   // 创建时间
  "updatedAt": "2025-11-05T16:23:15.324",   // 更新时间
  "executedAt": "2025-11-05T16:23:15.324",  // 执行时间
  "userId": 1                       // 创建者ID
}
```

### CommandResult 指令结果实体

```json
{
  "id": 1,                          // 结果ID
  "commandId": 1,                   // 关联的指令ID
  "exitCode": 0,                    // 退出码（0=成功）
  "stdout": "执行成功",              // 标准输出
  "stderr": "",                     // 标准错误
  "startedAt": "2025-11-05T16:23:15.324",   // 开始时间
  "finishedAt": "2025-11-05T16:23:16.456",  // 完成时间
  "durationMs": 1132,               // 耗时（毫秒）
  "errorMessage": null,             // 错误信息
  "environment": "{...}",           // 环境信息（JSON）
  "createdAt": "2025-11-05T16:23:15.324"    // 创建时间
}
```

### CommandStatus 指令状态枚举

| 状态值 | 说明 |
|--------|------|
| PENDING | 待执行 |
| EXECUTING | 执行中 |
| SUCCESS | 执行成功 |
| FAILED | 执行失败 |
| CANCELLED | 已取消 |

---

## 使用示例

### 场景1：发送亮度调节指令

```bash
# 1. 登录获取Token
TOKEN=$(curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{"log":"admin","pwd":"Admin@123456"}' | jq -r '.data.token')

# 2. 创建亮度指令（设置为200）
curl -X POST http://localhost:8080/api/commands \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "terminalId": 1001,
    "cmdNum": 0,
    "value": 200
  }' | jq '.'

# 3. 查看终端1001的所有指令
curl -X GET http://localhost:8080/api/commands/terminal/1001 \
  -H "Authorization: Bearer $TOKEN" | jq '.data'
```

### 场景2：批量发送指令

```powershell
# PowerShell 批量发送脚本
$token = "<your_token>"
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 定义要发送的指令
$commands = @(
    @{terminalId=1001; cmdNum=0; value=128},   # 亮度
    @{terminalId=1001; cmdNum=11; value=8},    # 音量
    @{terminalId=1001; cmdNum=2},              # 重启
    @{terminalId=1002; cmdNum=0; value=255}    # 亮度
)

# 批量创建指令
$createdIds = @()
foreach ($cmd in $commands) {
    $body = $cmd | ConvertTo-Json
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8080/api/commands" `
        -Method Post `
        -Body $body `
        -Headers $headers
    
    $createdIds += $response.data.id
    Write-Host "创建指令 ID=$($response.data.id), 类型=$($response.data.cmdType)"
}

Write-Host "`n创建了 $($createdIds.Count) 个指令"
```

### 场景3：监控指令执行

```powershell
# 获取所有待执行的指令
$pending = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/commands/pending" `
    -Method Get `
    -Headers $headers

Write-Host "待执行指令数量: $($pending.data.Count)"

# 执行第一个待执行的指令
if ($pending.data.Count -gt 0) {
    $commandId = $pending.data[0].id
    
    $executeResponse = Invoke-RestMethod `
        -Uri "http://localhost:8080/api/commands/$commandId/execute" `
        -Method Post `
        -Headers $headers
    
    Write-Host "指令 $commandId 已开始执行"
    Write-Host "状态: $($executeResponse.data.status)"
}
```

### 场景4：查询指令统计

```powershell
# 获取所有指令
$allCommands = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/commands" `
    -Method Get `
    -Headers $headers

# 统计各状态的指令数量
$stats = $allCommands.data | Group-Object status | Select-Object Name, Count

Write-Host "`n指令状态统计:"
$stats | Format-Table -AutoSize

# 按终端分组
$byTerminal = $allCommands.data | Group-Object terminalId | Select-Object Name, Count

Write-Host "`n按终端统计:"
$byTerminal | Format-Table -AutoSize
```

---

## 完整API测试流程

### 测试脚本

```powershell
# PowerShell 完整测试脚本
$baseUrl = "http://localhost:8080/api"

Write-Host "=== Command模块API测试 ===`n"

# 1. 登录
Write-Host "1. 用户登录..."
$loginResponse = Invoke-RestMethod `
    -Uri "$baseUrl/users/auth/login" `
    -Method Post `
    -Body '{"log":"admin","pwd":"Admin@123456"}' `
    -ContentType "application/json"

$token = $loginResponse.data.token
Write-Host "✅ 登录成功`n"

$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 2. 获取指令类型列表
Write-Host "2. 获取指令类型列表..."
$types = Invoke-RestMethod `
    -Uri "$baseUrl/commands/types" `
    -Method Get `
    -Headers @{"Authorization" = "Bearer $token"}

Write-Host "✅ 支持 $($types.data.Count) 种指令类型`n"

# 3. 创建亮度指令
Write-Host "3. 创建亮度指令（value=150）..."
$cmd1 = Invoke-RestMethod `
    -Uri "$baseUrl/commands" `
    -Method Post `
    -Body '{"terminalId":1001,"cmdNum":0,"value":150}' `
    -Headers $headers

Write-Host "✅ 指令创建成功，ID=$($cmd1.data.id)`n"
Write-Host "   请求体: $($cmd1.data.requestBody)`n"

# 4. 创建重启指令
Write-Host "4. 创建重启指令..."
$cmd2 = Invoke-RestMethod `
    -Uri "$baseUrl/commands" `
    -Method Post `
    -Body '{"terminalId":1001,"cmdNum":2}' `
    -Headers $headers

Write-Host "✅ 重启指令创建成功，ID=$($cmd2.data.id)`n"

# 5. 获取所有指令
Write-Host "5. 获取所有指令..."
$allCommands = Invoke-RestMethod `
    -Uri "$baseUrl/commands" `
    -Method Get `
    -Headers $headers

Write-Host "✅ 当前共有 $($allCommands.data.Count) 个指令`n"

# 6. 获取终端1001的指令
Write-Host "6. 获取终端1001的指令..."
$terminal1001Commands = Invoke-RestMethod `
    -Uri "$baseUrl/commands/terminal/1001" `
    -Method Get `
    -Headers $headers

Write-Host "✅ 终端1001有 $($terminal1001Commands.data.Count) 个指令`n"

# 7. 获取待执行的指令
Write-Host "7. 获取待执行的指令..."
$pendingCommands = Invoke-RestMethod `
    -Uri "$baseUrl/commands/pending" `
    -Method Get `
    -Headers $headers

Write-Host "✅ 待执行指令: $($pendingCommands.data.Count) 个`n"

# 8. 执行第一个指令
Write-Host "8. 执行指令 ID=$($cmd1.data.id)..."
$executeResult = Invoke-RestMethod `
    -Uri "$baseUrl/commands/$($cmd1.data.id)/execute" `
    -Method Post `
    -Headers $headers

Write-Host "✅ 指令状态: $($executeResult.data.status)`n"

# 9. 取消第二个指令
Write-Host "9. 取消指令 ID=$($cmd2.data.id)..."
$cancelResult = Invoke-RestMethod `
    -Uri "$baseUrl/commands/$($cmd2.data.id)/cancel" `
    -Method Post `
    -Headers $headers

Write-Host "✅ 指令状态: $($cancelResult.data.status)`n"

# 10. 查看最终状态
Write-Host "10. 查看最终状态..."
$finalCommands = Invoke-RestMethod `
    -Uri "$baseUrl/commands" `
    -Method Get `
    -Headers $headers

Write-Host "`n指令列表:"
$finalCommands.data | Format-Table id, terminalId, cmdType, status -AutoSize

Write-Host "`n=== 测试完成 ==="
```

---

## 数据库表结构

### commands 表

```sql
CREATE TABLE commands (
    id BIGSERIAL PRIMARY KEY,
    terminal_id INTEGER NOT NULL,
    cmd_num INTEGER NOT NULL,
    cmd_type VARCHAR(50),
    status VARCHAR(20) DEFAULT 'PENDING',
    method VARCHAR(10),
    request_url VARCHAR(500),
    request_body TEXT,
    response_body TEXT,
    response_code INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    executed_at TIMESTAMP,
    user_id BIGINT
);

-- 索引
CREATE INDEX idx_commands_terminal_id ON commands(terminal_id);
CREATE INDEX idx_commands_cmd_num ON commands(cmd_num);
CREATE INDEX idx_commands_status ON commands(status);
CREATE INDEX idx_commands_created_at ON commands(created_at);
CREATE INDEX idx_commands_user_id ON commands(user_id);
```

### command_results 表

```sql
CREATE TABLE command_results (
    id BIGSERIAL PRIMARY KEY,
    command_id BIGINT NOT NULL,
    exit_code INTEGER,
    stdout TEXT,
    stderr TEXT,
    started_at TIMESTAMP,
    finished_at TIMESTAMP,
    duration_ms BIGINT,
    error_message VARCHAR(1000),
    environment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_command_result_command 
        FOREIGN KEY (command_id) REFERENCES commands(id) ON DELETE CASCADE
);
```

---

## 常见问题（FAQ）

### Q1: 如何验证指令参数？

**A:** `CommandType` 枚举中的 `buildRaw()` 方法会自动验证参数：

```java
// 亮度值验证
if (v < 0 || v > 255) 
    throw new IllegalArgumentException("亮度值必须在0-255之间");

// 信号源验证
if (!"hdmi".equals(mode) && !"dvi".equals(mode)) 
    throw new IllegalArgumentException("信号源类型必须为hdmi或dvi");
```

### Q2: 指令执行失败怎么办？

**A:** 指令支持多种状态管理：

1. 执行前取消：使用 `/commands/{id}/cancel`
2. 查看执行结果：使用 `/commands/{id}/result`
3. 重新创建指令

### Q3: 如何批量取消指令？

**A:** 目前需要逐个取消，可以使用脚本：

```powershell
# 取消终端1001的所有待执行指令
$pending = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/commands/terminal/1001/pending" `
    -Method Get -Headers $headers

foreach ($cmd in $pending.data) {
    Invoke-RestMethod `
        -Uri "http://localhost:8080/api/commands/$($cmd.id)/cancel" `
        -Method Post -Headers $headers
}
```

### Q4: karma字段是什么意思？

**A:** `karma` 表示指令的优先级或重要程度：
- 0: 查询类指令（低影响）
- 1: 操作类指令（中等影响）
- 2: 配置类指令（中等影响）
- 3: 危险操作（高影响，如清空缓存）

可用于指令调度排序。

### Q5: 如何查看历史指令？

**A:** 使用分页查询并按时间排序：

```bash
# 查看最近100条指令
GET /api/commands/page?page=0&size=100&sort=createdAt&direction=desc
```

---

## 权限控制说明

### 接口权限表

| 接口 | 方法 | 路径 | 所需权限 |
|------|------|------|----------|
| 获取指令类型 | GET | /commands/types | 公开 |
| 创建指令 | POST | /commands | MANAGER/OPERATOR/EDITOR |
| 获取指令列表 | GET | /commands | MANAGER/OPERATOR/EDITOR |
| 分页查询 | GET | /commands/page | MANAGER/OPERATOR/EDITOR |
| 获取指定指令 | GET | /commands/{id} | MANAGER/OPERATOR/EDITOR |
| 获取终端指令 | GET | /commands/terminal/{id} | MANAGER/OPERATOR/EDITOR |
| 获取待执行指令 | GET | /commands/pending | MANAGER/OPERATOR/EDITOR |
| 执行指令 | POST | /commands/{id}/execute | MANAGER/OPERATOR |
| 取消指令 | POST | /commands/{id}/cancel | MANAGER/OPERATOR |
| 删除指令 | DELETE | /commands/{id} | MANAGER |
| 获取执行结果 | GET | /commands/{id}/result | MANAGER/OPERATOR/EDITOR |
| 获取所有结果 | GET | /commands/results | MANAGER/OPERATOR |

---

## 错误码说明

| 错误码 | 消息 | 说明 |
|--------|------|------|
| 200 | 操作成功 | 请求处理成功 |
| 400 | 参数错误 | 请求参数不合法 |
| 400 | 只能执行待执行状态的指令 | 指令状态不对 |
| 400 | 已完成的指令无法取消 | 不能取消已完成的指令 |
| 401 | 未认证 | Token无效或过期 |
| 403 | 权限不足 | 角色权限不够 |
| 404 | 指令不存在 | 指令ID不存在 |
| 404 | 指令结果不存在 | 该指令没有执行结果 |
| 500 | 服务器错误 | 系统内部错误 |

---

## 数据库直接操作

### 查看指令统计

```bash
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  SELECT 
    status, 
    COUNT(*) as count,
    COUNT(DISTINCT terminal_id) as terminals
  FROM commands 
  GROUP BY status;
"
```

### 查看最近的指令

```bash
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  SELECT 
    id, 
    terminal_id, 
    cmd_type, 
    status, 
    created_at 
  FROM commands 
  ORDER BY created_at DESC 
  LIMIT 10;
"
```

### 清空指令数据

```bash
# 谨慎操作！
docker exec cloud-control-nexus-postgres psql -U nexus_user -d cloud_control_nexus -c "
  TRUNCATE TABLE command_results CASCADE;
  TRUNCATE TABLE commands RESTART IDENTITY CASCADE;
"
```

---

## 性能优化建议

### 1. 分页查询

大量指令时必须使用分页：

```bash
# 每页20条
GET /api/commands/page?page=0&size=20
```

### 2. 按终端查询

避免查询所有指令，按需查询：

```bash
# 只查询特定终端的指令
GET /api/commands/terminal/1001
```

### 3. 定期清理

建议定期清理已完成的旧指令：

```sql
-- 删除30天前已完成的指令
DELETE FROM commands 
WHERE status IN ('SUCCESS', 'FAILED', 'CANCELLED')
  AND created_at < NOW() - INTERVAL '30 days';
```

---

## 与终端的集成

### 指令执行流程

```
1. 后端创建指令 → commands表（status=PENDING）
2. 终端轮询       → GET /commands/terminal/{id}/pending
3. 终端执行指令   → 本地执行
4. 上报结果       → POST /commands/{id}/result (TODO)
5. 更新状态       → commands表（status=SUCCESS/FAILED）
```

### 终端轮询示例

```python
# Python 终端代理示例
import requests
import time

TERMINAL_ID = 1001
API_BASE = "http://backend:8080/api"

while True:
    # 获取待执行的指令
    response = requests.get(
        f"{API_BASE}/commands/terminal/{TERMINAL_ID}/pending",
        headers={"Authorization": f"Bearer {token}"}
    )
    
    if response.status_code == 200:
        commands = response.json()['data']
        
        for cmd in commands:
            # 执行指令
            execute_command(cmd)
    
    time.sleep(5)  # 每5秒轮询一次
```

---

## 附录

### A. 完整接口清单

| 序号 | 接口名称 | 方法 | 路径 | 权限 |
|------|----------|------|------|------|
| 1 | 创建指令 | POST | /commands | MANAGER/OPERATOR/EDITOR |
| 2 | 获取所有指令 | GET | /commands | MANAGER/OPERATOR/EDITOR |
| 3 | 分页查询指令 | GET | /commands/page | MANAGER/OPERATOR/EDITOR |
| 4 | 获取指定指令 | GET | /commands/{id} | MANAGER/OPERATOR/EDITOR |
| 5 | 获取终端指令 | GET | /commands/terminal/{id} | MANAGER/OPERATOR/EDITOR |
| 6 | 获取待执行指令 | GET | /commands/pending | MANAGER/OPERATOR/EDITOR |
| 7 | 获取终端待执行指令 | GET | /commands/terminal/{id}/pending | MANAGER/OPERATOR/EDITOR |
| 8 | 执行指令 | POST | /commands/{id}/execute | MANAGER/OPERATOR |
| 9 | 取消指令 | POST | /commands/{id}/cancel | MANAGER/OPERATOR |
| 10 | 删除指令 | DELETE | /commands/{id} | MANAGER |
| 11 | 获取指令结果 | GET | /commands/{id}/result | MANAGER/OPERATOR/EDITOR |
| 12 | 获取所有结果 | GET | /commands/results | MANAGER/OPERATOR |
| 13 | 获取指令类型 | GET | /commands/types | 公开 |

### B. Postman 测试集合

导入以下JSON到Postman：

```json
{
  "info": {
    "name": "CloudControlNexus - Command API"
  },
  "variable": [
    {"key": "baseUrl", "value": "http://localhost:8080/api"},
    {"key": "token", "value": ""}
  ],
  "item": [
    {
      "name": "1. 获取指令类型",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/commands/types"
      }
    },
    {
      "name": "2. 创建亮度指令",
      "request": {
        "method": "POST",
        "header": [{"key": "Authorization", "value": "Bearer {{token}}"}],
        "url": "{{baseUrl}}/commands",
        "body": {
          "mode": "raw",
          "raw": "{\"terminalId\":1001,\"cmdNum\":0,\"value\":128}"
        }
      }
    },
    {
      "name": "3. 获取所有指令",
      "request": {
        "method": "GET",
        "header": [{"key": "Authorization", "value": "Bearer {{token}}"}],
        "url": "{{baseUrl}}/commands"
      }
    }
  ]
}
```

---

**文档版本**: 1.0.0  
**最后更新**: 2025-11-05  
**维护者**: CloudControl Team

