# 异步指令执行架构说明

## 核心理念

**正确的架构**: 指令执行是一个异步过程，需要真实终端设备的参与。后端只负责指令的调度和状态管理，真正的执行由终端设备完成。

## ❌ 错误的同步模式（已废弃）

```
用户点击"执行" 
    → 后端直接修改终端状态 
    → 后端直接标记指令为SUCCESS 
    → ❌ 没有真实终端参与！
```

**问题**:
- 没有真实的终端设备参与
- 后端无法知道指令是否真正被执行
- 终端状态与实际硬件状态不同步
- 违背物联网的基本原则

## ✅ 正确的异步回调模式（当前实现）

```
1. 用户点击"执行"
   ↓
2. 后端将指令状态改为EXECUTING
   ↓
3. 终端设备定期轮询待执行指令
   GET /api/terminals/callback/pending-commands/{serialNo}
   ↓
4. 终端获取到指令，在硬件层面执行（如真正执行sleep）
   ↓
5. 终端执行完毕，回调后端上报结果
   POST /api/terminals/callback/command-result
   {
     "commandId": 1,
     "terminalSerialNo": 1001,
     "exitCode": 0,
     "stdout": "...",
     "terminalStatus": "SLEEP",
     "powerStatus": 0
   }
   ↓
6. 后端收到回调，更新指令状态为SUCCESS
   ↓
7. 后端根据上报信息更新终端状态为SLEEP
```

## 核心API接口

### 1. 执行指令（用户操作）

**端点**: `POST /api/commands/{id}/execute`

**说明**: 用户在前端点击"执行"按钮时调用此接口。

**流程**:
```java
public Command executeCommand(Long id) {
    Command command = findById(id);
    
    // 只标记为EXECUTING，不做实际执行
    command.markAsExecuting();
    
    logger.info("指令已发送到终端队列，等待终端执行并回调结果...");
    
    return commandRepository.save(command);
}
```

**关键点**:
- ✅ 只改变指令状态为EXECUTING
- ✅ **不**直接修改终端状态
- ✅ 等待终端回调

### 2. 终端轮询待执行指令

**端点**: `GET /api/terminals/callback/pending-commands/{serialNo}`

**说明**: 终端设备定期（如每5秒）调用此接口查询是否有新指令需要执行。

**请求示例**:
```bash
# 终端序列号为1001的设备轮询
curl http://localhost:8080/api/terminals/callback/pending-commands/1001
```

**响应示例**:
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
      "status": "EXECUTING",
      "createdAt": "2025-11-05T18:30:00"
    }
  ]
}
```

**终端处理逻辑**:
```javascript
// 终端设备的伪代码
setInterval(async () => {
    // 1. 轮询指令
    const response = await fetch('/terminals/callback/pending-commands/1001');
    const commands = response.data;
    
    // 2. 逐个执行
    for (const command of commands) {
        try {
            // 3. 真正执行硬件操作
            const result = await executeHardwareCommand(command);
            
            // 4. 回调上报结果
            await fetch('/terminals/callback/command-result', {
                method: 'POST',
                body: JSON.stringify({
                    commandId: command.id,
                    terminalSerialNo: 1001,
                    exitCode: result.success ? 0 : 1,
                    stdout: result.output,
                    stderr: result.error,
                    terminalStatus: result.newStatus,
                    powerStatus: result.powerStatus
                })
            });
        } catch (error) {
            // 执行失败也要上报
            await reportError(command.id, error);
        }
    }
}, 5000); // 每5秒轮询一次
```

### 3. 终端上报执行结果（回调）

**端点**: `POST /api/terminals/callback/command-result`

**说明**: 终端执行完指令后，调用此接口上报执行结果。这是整个异步流程的关键环节。

**请求示例**:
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
    "brightness": 128,
    "volume": 8
  }'
```

**请求字段说明**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| commandId | Long | ✅ | 指令ID |
| terminalSerialNo | Integer | ✅ | 终端序列号 |
| exitCode | Integer | ✅ | 退出码（0=成功，非0=失败） |
| stdout | String | ❌ | 标准输出 |
| stderr | String | ❌ | 错误输出 |
| terminalStatus | String | ❌ | 终端新状态（ONLINE/SLEEP/REBOOTING等） |
| powerStatus | Integer | ❌ | 电源状态（0=睡眠，1=唤醒） |
| brightness | Integer | ❌ | 亮度值 |
| volume | Integer | ❌ | 音量值 |
| durationMs | Long | ❌ | 执行耗时（毫秒） |
| errorMessage | String | ❌ | 错误信息 |

**后端处理逻辑**:
```java
@PostMapping("/command-result")
public ResponseEntity<Map<String, Object>> reportCommandResult(
        @RequestBody TerminalCommandReportRequest request) {
    
    // 1. 查找指令
    Command command = commandService.findById(request.getCommandId());
    
    // 2. 验证状态（必须是EXECUTING）
    if (command.getStatus() != CommandStatus.EXECUTING) {
        return ResponseEntity.badRequest()
                .body(Map.of("code", 400, "message", "指令状态不正确"));
    }
    
    // 3. 根据exitCode更新指令状态
    if (request.getExitCode() == 0) {
        command.setStatus(CommandStatus.SUCCESS);
        command.setResponseCode(200);
    } else {
        command.setStatus(CommandStatus.FAILED);
        command.setResponseCode(500);
    }
    command.setResponseBody(request.getStdout());
    commandService.updateCommand(command.getId(), command);
    
    // 4. 创建CommandResult记录
    CommandResult commandResult = new CommandResult(command.getId());
    commandResult.finish(
        request.getExitCode(),
        request.getStdout(),
        request.getStderr()
    );
    commandResultService.createResult(commandResult);
    
    // 5. 更新终端状态（根据上报的信息）
    if (request.getTerminalStatus() != null) {
        Terminal terminal = terminalService.findBySerialNo(request.getTerminalSerialNo());
        terminal.setStatus(request.getTerminalStatus());
        terminal.setPowerStatus(request.getPowerStatus());
        terminal.setBrightness(request.getBrightness());
        terminal.setVolume(request.getVolume());
        terminal.updateHeartbeat();
        terminalService.updateTerminal(terminal.getSerialNo(), terminal);
    }
    
    return ResponseEntity.ok(Map.of("code", 200, "message", "上报成功"));
}
```

## 完整时序图

```
┌──────┐         ┌─────────┐         ┌─────────┐         ┌──────────┐
│ 用户 │         │  前端   │         │  后端   │         │  终端    │
└──┬───┘         └────┬────┘         └────┬────┘         └────┬─────┘
   │                  │                   │                   │
   │ 1.点击"执行"      │                   │                   │
   ├─────────────────>│                   │                   │
   │                  │                   │                   │
   │                  │ 2.POST /commands/{id}/execute        │
   │                  ├──────────────────>│                   │
   │                  │                   │                   │
   │                  │   3.标记EXECUTING  │                   │
   │                  │<──────────────────┤                   │
   │                  │   返回指令对象     │                   │
   │                  │                   │                   │
   │                  │                   │   4.定期轮询       │
   │                  │                   │<──────────────────┤
   │                  │                   │   GET /pending-   │
   │                  │                   │   commands/{id}   │
   │                  │                   │                   │
   │                  │                   │   5.返回待执行     │
   │                  │                   │   指令列表        │
   │                  │                   ├──────────────────>│
   │                  │                   │                   │
   │                  │                   │                   │  6.执行
   │                  │                   │                   │  sleep
   │                  │                   │                   │  操作
   │                  │                   │                   │
   │                  │                   │   7.回调上报结果   │
   │                  │                   │<──────────────────┤
   │                  │                   │   POST /command-  │
   │                  │                   │   result          │
   │                  │                   │   {exitCode: 0,   │
   │                  │                   │    status: SLEEP} │
   │                  │                   │                   │
   │                  │   8.更新指令状态    │                   │
   │                  │   SUCCESS         │                   │
   │                  │   更新终端状态      │                   │
   │                  │   SLEEP           │                   │
   │                  │                   ├──────────────────>│
   │                  │                   │   返回成功         │
   │                  │                   │                   │
   │ 9.前端轮询刷新     │                   │                   │
   │ 看到状态已更新     │                   │                   │
   │<─────────────────│                   │                   │
   │                  │                   │                   │
```

## 所有指令类型都使用此模式

**是的！所有指令都遵循这个异步回调模式**:

### 1. SLEEP 指令（睡眠）
```javascript
// 终端执行
function executeSleep() {
    // 真实硬件操作：进入睡眠模式
    hardware.sleep();
    
    // 回调
    reportResult({
        exitCode: 0,
        terminalStatus: 'SLEEP',
        powerStatus: 0
    });
}
```

### 2. WAKEUP 指令（唤醒）
```javascript
function executeWakeup() {
    hardware.wakeup();
    
    reportResult({
        exitCode: 0,
        terminalStatus: 'ONLINE',
        powerStatus: 1
    });
}
```

### 3. BRIGHTNESS 指令（亮度）
```javascript
function executeBrightness(value) {
    hardware.setBrightness(value);
    
    reportResult({
        exitCode: 0,
        brightness: value
    });
}
```

### 4. VOLUME 指令（音量）
```javascript
function executeVolume(value) {
    hardware.setVolume(value);
    
    reportResult({
        exitCode: 0,
        volume: value
    });
}
```

### 5. REBOOT 指令（重启）
```javascript
function executeReboot() {
    // 上报即将重启
    reportResult({
        exitCode: 0,
        terminalStatus: 'REBOOTING'
    });
    
    // 执行重启
    hardware.reboot();
    
    // 重启后自动心跳，状态会变回ONLINE
}
```

## 指令状态流转

```
PENDING (待执行)
    ↓
    用户点击"执行"
    ↓
EXECUTING (执行中)
    ↓
    终端轮询获取
    ↓
    终端执行
    ↓
    终端回调
    ↓
SUCCESS (成功) 或 FAILED (失败)
```

## 异常处理

### 1. 终端长时间未上报

**问题**: 指令一直处于EXECUTING状态，终端可能故障或网络中断。

**解决方案**: 
- 添加超时机制（如5分钟）
- 超时后自动将指令状态改为TIMEOUT
- 可以使用Spring的@Scheduled定时任务

```java
@Scheduled(fixedRate = 60000) // 每分钟检查一次
public void checkTimeoutCommands() {
    LocalDateTime timeout = LocalDateTime.now().minusMinutes(5);
    List<Command> executingCommands = commandRepository.findByStatus(CommandStatus.EXECUTING);
    
    for (Command command : executingCommands) {
        if (command.getExecutedAt().isBefore(timeout)) {
            command.setStatus(CommandStatus.TIMEOUT);
            command.setResponseBody("{\"error\":\"执行超时\"}");
            commandRepository.save(command);
        }
    }
}
```

### 2. 终端上报执行失败

**场景**: exitCode != 0

**处理**:
- 指令状态 → FAILED
- 记录错误信息到stdout/stderr
- 终端状态保持不变或根据实际情况更新

### 3. 网络中断后恢复

**场景**: 终端执行完成，但上报时网络中断，重连后重新上报。

**处理**:
- 回调接口应该是幂等的
- 检查指令当前状态，如果已经是SUCCESS/FAILED，可以忽略或更新时间戳

## 轮询间隔建议

- **开发环境**: 5秒（快速测试）
- **生产环境**: 10-30秒（减少服务器负载）
- **低功耗场景**: 60秒甚至更长

## WebSocket推送模式（未来优化）

当前使用轮询模式，未来可以优化为WebSocket推送：

```
后端：指令状态 → EXECUTING
    ↓
通过WebSocket主动推送到终端
    ↓
终端立即执行
    ↓
通过WebSocket或HTTP回调上报结果
```

**优点**:
- 实时性更好
- 减少不必要的轮询请求
- 降低服务器负载

## 安全性考虑

### 1. 回调接口认证

虽然回调接口在SecurityConfig中设置为permitAll()，但生产环境应该：

**选项1**: 使用终端的Basic Auth
```java
@PostMapping("/command-result")
public ResponseEntity<Map<String, Object>> reportCommandResult(
        @RequestBody TerminalCommandReportRequest request,
        HttpServletRequest httpRequest) {
    
    // 验证终端身份
    String terminalDeviceName = (String) httpRequest.getAttribute("terminalDeviceName");
    // ...
}
```

**选项2**: 使用API Key
```java
@PostMapping("/command-result")
public ResponseEntity<Map<String, Object>> reportCommandResult(
        @RequestBody TerminalCommandReportRequest request,
        @RequestHeader("X-Terminal-API-Key") String apiKey) {
    
    // 验证API Key
    if (!terminalService.validateApiKey(request.getTerminalSerialNo(), apiKey)) {
        return ResponseEntity.status(401)
                .body(Map.of("code", 401, "message", "未授权"));
    }
    // ...
}
```

### 2. 防止重放攻击

添加时间戳和签名验证：

```java
@RequestBody TerminalCommandReportRequest request,
@RequestHeader("X-Timestamp") Long timestamp,
@RequestHeader("X-Signature") String signature
```

## 总结

✅ **所有指令都使用异步回调模式**

✅ **关键点**:
1. executeCommand只标记EXECUTING，不执行实际操作
2. 终端轮询获取待执行指令
3. 终端在硬件层面真正执行
4. 终端回调上报结果
5. 后端根据回调更新指令和终端状态

✅ **优势**:
- 符合物联网架构
- 真实反映硬件状态
- 支持异步执行
- 可扩展性强
- 易于监控和调试

✅ **适用场景**:
- 所有需要硬件执行的指令
- 远程控制场景
- 分布式终端管理
- 需要执行结果反馈的场景

