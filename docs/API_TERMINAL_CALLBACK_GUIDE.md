# 终端回调 API 文档

## 概述

本文档描述终端设备与后端进行异步交互的回调接口。这些接口用于实现指令的异步执行模式。

**重要**: 所有指令都采用异步回调模式执行，终端设备需要定期轮询待执行指令并在执行完成后回调上报结果。

## 基础信息

**Base URL**: `http://localhost:8080/api`

**认证**: 这些接口允许匿名访问，但生产环境建议使用终端设备的Basic Auth或API Key进行身份验证。

## 1. 轮询待执行指令

### 接口描述

终端设备定期调用此接口查询是否有新的指令需要执行。

### 请求信息

```
GET /terminals/callback/pending-commands/{serialNo}
```

### 路径参数

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| serialNo | integer | 是 | 终端序列号 | 1001 |

### 请求示例

```bash
# 查询终端1001的待执行指令
curl http://localhost:8080/api/terminals/callback/pending-commands/1001
```

### 响应示例

**成功响应 (200 OK)**

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 123,
      "terminalId": 1001,
      "cmdNum": 4,
      "cmdType": "sleep",
      "value": null,
      "requestBody": "{\"command\":\"sleep\"}",
      "requestUrl": "api/action",
      "method": "POST",
      "status": "EXECUTING",
      "userId": 1,
      "createdAt": "2025-11-05T18:30:00",
      "executedAt": "2025-11-05T18:30:05"
    },
    {
      "id": 124,
      "terminalId": 1001,
      "cmdNum": 0,
      "cmdType": "brightness",
      "value": 128,
      "requestBody": "{\"brightness\":128}",
      "requestUrl": "api/brightness",
      "method": "POST",
      "status": "EXECUTING",
      "userId": 1,
      "createdAt": "2025-11-05T18:30:10",
      "executedAt": "2025-11-05T18:30:15"
    }
  ]
}
```

**无待执行指令**

```json
{
  "code": 200,
  "message": "查询成功",
  "data": []
}
```

**失败响应 (500 Internal Server Error)**

```json
{
  "code": 500,
  "message": "查询失败: 数据库连接异常"
}
```

### 终端处理逻辑（伪代码）

```javascript
// 定期轮询（每10秒）
setInterval(async () => {
    try {
        // 1. 查询待执行指令
        const response = await fetch(`/terminals/callback/pending-commands/${DEVICE_SERIAL_NO}`);
        const result = await response.json();
        
        if (result.code !== 200) {
            console.error('查询指令失败:', result.message);
            return;
        }
        
        const commands = result.data;
        
        // 2. 如果没有待执行指令，继续等待
        if (commands.length === 0) {
            console.log('暂无待执行指令');
            return;
        }
        
        console.log(`收到${commands.length}条待执行指令`);
        
        // 3. 逐个执行指令
        for (const command of commands) {
            await executeCommand(command);
        }
        
    } catch (error) {
        console.error('轮询异常:', error);
    }
}, 10000); // 每10秒轮询一次
```

## 2. 上报指令执行结果

### 接口描述

终端设备执行完指令后，调用此接口上报执行结果。这是异步指令执行的关键环节。

### 请求信息

```
POST /terminals/callback/command-result
```

### 请求头

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| Content-Type | string | 是 | application/json |

### 请求参数

| 参数 | 类型 | 必填 | 说明 | 示例 |
|------|------|------|------|------|
| commandId | long | 是 | 指令ID | 123 |
| terminalSerialNo | integer | 是 | 终端序列号 | 1001 |
| exitCode | integer | 是 | 退出码（0=成功，非0=失败） | 0 |
| stdout | string | 否 | 标准输出 | "Sleep command executed successfully" |
| stderr | string | 否 | 错误输出 | "" |
| terminalStatus | string | 否 | 终端新状态 | "SLEEP" |
| powerStatus | integer | 否 | 电源状态（0=睡眠，1=唤醒） | 0 |
| brightness | integer | 否 | 当前亮度值 | 128 |
| volume | integer | 否 | 当前音量值 | 8 |
| durationMs | long | 否 | 执行耗时（毫秒） | 1500 |
| errorMessage | string | 否 | 错误信息 | null |

**终端状态枚举值**:
- `ONLINE` - 在线
- `OFFLINE` - 离线
- `SLEEP` - 休眠
- `REBOOTING` - 重启中
- `MAINTENANCE` - 维护中
- `ERROR` - 错误
- `BUSY` - 忙碌
- `UNKNOWN` - 未知

### 请求示例

**SLEEP指令执行成功**

```bash
curl -X POST http://localhost:8080/api/terminals/callback/command-result \
  -H "Content-Type: application/json" \
  -d '{
    "commandId": 123,
    "terminalSerialNo": 1001,
    "exitCode": 0,
    "stdout": "Sleep command executed successfully",
    "stderr": "",
    "terminalStatus": "SLEEP",
    "powerStatus": 0,
    "durationMs": 1500
  }'
```

**BRIGHTNESS指令执行成功**

```bash
curl -X POST http://localhost:8080/api/terminals/callback/command-result \
  -H "Content-Type: application/json" \
  -d '{
    "commandId": 124,
    "terminalSerialNo": 1001,
    "exitCode": 0,
    "stdout": "Brightness set to 128",
    "stderr": "",
    "brightness": 128,
    "durationMs": 800
  }'
```

**指令执行失败**

```bash
curl -X POST http://localhost:8080/api/terminals/callback/command-result \
  -H "Content-Type: application/json" \
  -d '{
    "commandId": 125,
    "terminalSerialNo": 1001,
    "exitCode": 1,
    "stdout": "",
    "stderr": "Hardware error: Display not responding",
    "errorMessage": "Display hardware failure",
    "durationMs": 5000
  }'
```

### 响应示例

**成功响应 (200 OK)**

```json
{
  "code": 200,
  "message": "上报成功"
}
```

**指令状态不正确 (400 Bad Request)**

```json
{
  "code": 400,
  "message": "指令状态不正确"
}
```

**失败响应 (500 Internal Server Error)**

```json
{
  "code": 500,
  "message": "处理失败: 数据库更新异常"
}
```

### 终端执行逻辑（伪代码）

```javascript
async function executeCommand(command) {
    const startTime = Date.now();
    let exitCode = 0;
    let stdout = '';
    let stderr = '';
    let newStatus = null;
    let newPowerStatus = null;
    let newBrightness = null;
    let newVolume = null;
    
    try {
        console.log(`开始执行指令: ID=${command.id}, Type=${command.cmdType}`);
        
        switch (command.cmdNum) {
            case 4: // SLEEP
                console.log('执行SLEEP指令...');
                hardware.sleep(); // 调用硬件接口
                stdout = 'Sleep command executed successfully';
                newStatus = 'SLEEP';
                newPowerStatus = 0;
                break;
                
            case 5: // WAKEUP
                console.log('执行WAKEUP指令...');
                hardware.wakeup();
                stdout = 'Wakeup command executed successfully';
                newStatus = 'ONLINE';
                newPowerStatus = 1;
                break;
                
            case 0: // BRIGHTNESS
                const brightness = command.value;
                console.log(`执行BRIGHTNESS指令: ${brightness}`);
                hardware.setBrightness(brightness);
                stdout = `Brightness set to ${brightness}`;
                newBrightness = brightness;
                break;
                
            case 11: // VOLUME
                const volume = command.value;
                console.log(`执行VOLUME指令: ${volume}`);
                hardware.setVolume(volume);
                stdout = `Volume set to ${volume}`;
                newVolume = volume;
                break;
                
            case 2: // REBOOT
                console.log('执行REBOOT指令...');
                // 先上报正在重启
                await reportCommandResult({
                    commandId: command.id,
                    terminalSerialNo: DEVICE_SERIAL_NO,
                    exitCode: 0,
                    stdout: 'Rebooting...',
                    terminalStatus: 'REBOOTING',
                    durationMs: Date.now() - startTime
                });
                // 然后执行重启
                hardware.reboot();
                return; // 重启后自动恢复
                
            default:
                throw new Error(`未知指令类型: ${command.cmdNum}`);
        }
        
        console.log('指令执行成功');
        
    } catch (error) {
        console.error('指令执行失败:', error);
        exitCode = 1;
        stderr = error.message;
    }
    
    const durationMs = Date.now() - startTime;
    
    // 上报执行结果
    try {
        await reportCommandResult({
            commandId: command.id,
            terminalSerialNo: DEVICE_SERIAL_NO,
            exitCode,
            stdout,
            stderr,
            terminalStatus: newStatus,
            powerStatus: newPowerStatus,
            brightness: newBrightness,
            volume: newVolume,
            durationMs,
            errorMessage: exitCode !== 0 ? stderr : null
        });
        console.log('执行结果上报成功');
    } catch (error) {
        console.error('上报执行结果失败:', error);
        // 可以考虑重试机制
    }
}

async function reportCommandResult(data) {
    const response = await fetch('/terminals/callback/command-result', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(data)
    });
    
    if (!response.ok) {
        throw new Error(`上报失败: ${response.status}`);
    }
    
    return await response.json();
}
```

## 完整工作流程

### 流程图

```
┌────────────────────────────────────────────────────────────────┐
│ 第一步：后端将指令标记为EXECUTING                                │
│ POST /api/commands/{id}/execute                                │
│ → 指令状态: PENDING → EXECUTING                                 │
└────────────────────────────────────────────────────────────────┘
                          ↓
┌────────────────────────────────────────────────────────────────┐
│ 第二步：终端轮询待执行指令（每10秒）                             │
│ GET /api/terminals/callback/pending-commands/{serialNo}        │
│ → 返回状态为EXECUTING的指令列表                                 │
└────────────────────────────────────────────────────────────────┘
                          ↓
┌────────────────────────────────────────────────────────────────┐
│ 第三步：终端在硬件层面执行指令                                   │
│ 如SLEEP指令：hardware.sleep()                                   │
│ 如BRIGHTNESS指令：hardware.setBrightness(value)                 │
└────────────────────────────────────────────────────────────────┘
                          ↓
┌────────────────────────────────────────────────────────────────┐
│ 第四步：终端上报执行结果                                         │
│ POST /api/terminals/callback/command-result                    │
│ → 包含exitCode, 终端状态, 硬件参数等                            │
└────────────────────────────────────────────────────────────────┘
                          ↓
┌────────────────────────────────────────────────────────────────┐
│ 第五步：后端更新指令和终端状态                                   │
│ 1. 指令状态: EXECUTING → SUCCESS/FAILED                        │
│ 2. 创建CommandResult记录                                       │
│ 3. 更新终端状态（如SLEEP）和参数（如brightness）                 │
└────────────────────────────────────────────────────────────────┘
```

### 时间线示例

```
T+0s   : 用户点击"执行SLEEP指令"
T+0.1s : 后端标记指令为EXECUTING
T+5s   : 终端轮询，获取到1条EXECUTING指令
T+5.5s : 终端开始执行SLEEP指令
T+7s   : 终端完成SLEEP，调用回调接口上报结果
T+7.1s : 后端更新指令状态为SUCCESS，终端状态为SLEEP
T+10s  : 用户刷新页面，看到指令状态已变为SUCCESS，终端状态已变为SLEEP
```

## 最佳实践

### 1. 轮询间隔建议

| 环境 | 间隔 | 说明 |
|------|------|------|
| 开发环境 | 5秒 | 快速测试 |
| 生产环境 | 10-30秒 | 平衡实时性和负载 |
| 低功耗场景 | 60秒+ | 节省电量 |

### 2. 错误处理

**网络异常**:
```javascript
let retryCount = 0;
const MAX_RETRIES = 3;

async function reportWithRetry(data) {
    while (retryCount < MAX_RETRIES) {
        try {
            return await reportCommandResult(data);
        } catch (error) {
            retryCount++;
            console.error(`上报失败，重试${retryCount}/${MAX_RETRIES}`);
            await sleep(1000 * retryCount); // 指数退避
        }
    }
    throw new Error('上报失败，已达到最大重试次数');
}
```

**超时处理**:
```javascript
async function executeCommandWithTimeout(command, timeoutMs = 60000) {
    return Promise.race([
        executeCommand(command),
        new Promise((_, reject) => 
            setTimeout(() => reject(new Error('执行超时')), timeoutMs)
        )
    ]);
}
```

### 3. 幂等性保证

回调接口应该是幂等的。如果终端因网络问题重复上报，后端应该能正确处理：

```java
// 后端代码
if (command.getStatus() == CommandStatus.SUCCESS || 
    command.getStatus() == CommandStatus.FAILED) {
    logger.warn("指令已完成，忽略重复上报");
    return ResponseEntity.ok(Map.of("code", 200, "message", "已处理"));
}
```

### 4. 日志记录

终端应该详细记录每个指令的执行过程：

```javascript
console.log(`[${new Date().toISOString()}] 收到指令: ID=${command.id}, Type=${command.cmdType}`);
console.log(`[${new Date().toISOString()}] 开始执行...`);
console.log(`[${new Date().toISOString()}] 执行耗时: ${durationMs}ms`);
console.log(`[${new Date().toISOString()}] 执行结果: exitCode=${exitCode}`);
```

## 常见问题

### Q1: 终端如何知道要执行哪些指令？

A: 终端定期调用`GET /terminals/callback/pending-commands/{serialNo}`查询待执行指令列表。

### Q2: 如果终端长时间未上报结果怎么办？

A: 后端可以实现超时机制（建议5分钟），超时后自动将指令状态改为TIMEOUT。

### Q3: 指令执行顺序如何保证？

A: 后端返回的指令列表按创建时间排序，终端应按顺序执行。如需更严格的顺序控制，可以等待上一个指令上报成功后再执行下一个。

### Q4: 是否可以取消正在执行的指令？

A: 可以。用户调用`POST /api/commands/{id}/cancel`将指令标记为CANCELLED。终端在执行前应该再次检查指令状态，如果已取消则跳过执行。

### Q5: 如何处理重启指令？

A: 重启指令比较特殊，终端应该先上报"正在重启"状态，然后执行重启。重启完成后通过心跳接口恢复在线状态。

## 安全建议

### 生产环境认证

```bash
# 使用Basic Auth
curl http://localhost:8080/api/terminals/callback/pending-commands/1001 \
  -u "device_1001:device_password"

# 使用API Key
curl http://localhost:8080/api/terminals/callback/pending-commands/1001 \
  -H "X-Terminal-API-Key: xxxxxxxxxxxxxxxx"
```

### 数据加密

生产环境建议使用HTTPS:
```
https://your-domain.com/api/terminals/callback/command-result
```

## 相关文档

- [异步指令执行架构](./ASYNC_COMMAND_ARCHITECTURE.md) - 完整架构说明
- [指令管理API](./API_COMMAND_GUIDE.md) - 用户侧指令管理接口
- [终端管理API](./API_TERMINAL_GUIDE.md) - 终端注册、登录、心跳等接口

