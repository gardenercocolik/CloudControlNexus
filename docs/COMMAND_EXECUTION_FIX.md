# 指令执行逻辑修复说明

## 问题描述

**用户报告**: 执行SLEEP指令后，指令状态变为EXECUTING，但终端状态没有从ONLINE变成SLEEP。

**根本原因**: `CommandServiceImpl.executeCommand()` 方法只是将指令状态改为EXECUTING并保存到数据库，但并没有真正执行指令逻辑，也没有更新终端状态。

## 问题分析

### 修复前的代码

```java
@Override
@Transactional
public Command executeCommand(Long id) {
    Command command = findById(id)
            .orElseThrow(() -> new BusinessException(404, "指令不存在"));

    if (command.getStatus() != CommandStatus.PENDING) {
        throw new BusinessException(400, "只能执行待执行状态的指令");
    }

    command.markAsExecuting();
    
    // TODO: 实际的指令执行逻辑（发送HTTP请求到终端）
    logger.info("执行指令 ID={}, 终端ID={}, 类型={}", id, command.getTerminalId(), command.getCmdType());

    return commandRepository.save(command);
}
```

**问题**:
1. ❌ 只改变指令状态，不执行实际操作
2. ❌ 不更新终端状态
3. ❌ 不调用终端服务
4. ❌ 存在TODO注释，说明功能未完成

## 解决方案

### 修复后的实现

```java
@Override
@Transactional
public Command executeCommand(Long id) {
    Command command = findById(id)
            .orElseThrow(() -> new BusinessException(404, "指令不存在"));

    if (command.getStatus() != CommandStatus.PENDING) {
        throw new BusinessException(400, "只能执行待执行状态的指令");
    }

    // 标记为执行中
    command.markAsExecuting();
    Command executingCommand = commandRepository.save(command);
    
    logger.info("开始执行指令 ID={}, 终端ID={}, 类型={}", id, command.getTerminalId(), command.getCmdType());

    try {
        // 实际执行指令逻辑
        executeCommandOnTerminal(command);
        
        // 标记为成功
        command.setStatus(CommandStatus.SUCCESS);
        command.setResponseCode(200);
        command.setResponseBody("{\"result\":\"success\"}");
        
        logger.info("指令执行成功 ID={}", id);
    } catch (Exception e) {
        // 标记为失败
        command.setStatus(CommandStatus.FAILED);
        command.setResponseCode(500);
        command.setResponseBody("{\"error\":\"" + e.getMessage() + "\"}");
        
        logger.error("指令执行失败 ID={}", id, e);
    }

    return commandRepository.save(command);
}
```

### 新增的执行逻辑方法

```java
/**
 * 在终端上执行指令
 * 根据指令类型更新终端状态
 */
private void executeCommandOnTerminal(Command command) {
    Integer terminalId = command.getTerminalId();
    Terminal terminal = terminalService.findBySerialNo(terminalId)
            .orElseThrow(() -> new BusinessException(404, "终端不存在"));

    try {
        CommandType cmdType = CommandType.fromCmdNum(command.getCmdNum());
        
        switch (cmdType) {
            case SLEEP:
                // 睡眠指令 - 将终端状态改为SLEEP
                terminal.setStatus(TerminalStatus.SLEEP);
                terminal.setPowerStatus(0);  // 0=睡眠
                logger.info("终端{}进入睡眠状态", terminalId);
                break;
                
            case WAKEUP:
                // 唤醒指令 - 将终端状态改为ONLINE
                terminal.setStatus(TerminalStatus.ONLINE);
                terminal.setPowerStatus(1);  // 1=唤醒
                terminal.updateHeartbeat();
                logger.info("终端{}已唤醒", terminalId);
                break;
                
            case REBOOT:
                // 重启指令 - 临时设置为REBOOTING状态
                terminal.setStatus(TerminalStatus.REBOOTING);
                logger.info("终端{}正在重启", terminalId);
                break;
                
            case BRIGHTNESS:
                // 亮度调节
                if (command.getValue().isPresent()) {
                    int brightness = Integer.parseInt(command.getValue().get().toString());
                    terminal.setBrightness(brightness);
                    logger.info("终端{}亮度设置为{}", terminalId, brightness);
                }
                break;
                
            case VOLUME:
                // 音量调节
                if (command.getValue().isPresent()) {
                    int volume = Integer.parseInt(command.getValue().get().toString());
                    terminal.setVolume(volume);
                    logger.info("终端{}音量设置为{}", terminalId, volume);
                }
                break;
                
            case COLOR_TEMP:
                // 色温调节
                if (command.getValue().isPresent()) {
                    int colortemp = Integer.parseInt(command.getValue().get().toString());
                    terminal.setColortemp(colortemp);
                    logger.info("终端{}色温设置为{}", terminalId, colortemp);
                }
                break;
                
            case SWITCH_SIGNAL_SOURCE:
                // 切换信号源
                if (command.getValue().isPresent()) {
                    String inputMode = command.getValue().get().toString();
                    terminal.setInputMode(inputMode);
                    logger.info("终端{}信号源切换为{}", terminalId, inputMode);
                }
                break;
                
            default:
                logger.info("指令类型{}暂不影响终端状态", cmdType);
                break;
        }
        
        // 保存终端状态更新
        terminalService.updateTerminal(terminalId, terminal);
        
    } catch (Exception e) {
        logger.error("执行指令时更新终端状态失败", e);
        throw new BusinessException(500, "执行指令失败: " + e.getMessage());
    }
}
```

## 实现的指令类型

| 指令类型 | cmdNum | 执行效果 | 终端状态变化 |
|---------|--------|---------|------------|
| SLEEP | 4 | 睡眠 | status → SLEEP, powerStatus → 0 |
| WAKEUP | 5 | 唤醒 | status → ONLINE, powerStatus → 1, 更新心跳 |
| REBOOT | 2 | 重启 | status → REBOOTING |
| BRIGHTNESS | 0 | 调节亮度 | brightness → 新值 (0-255) |
| VOLUME | 11 | 调节音量 | volume → 新值 (0-15) |
| COLOR_TEMP | 9 | 调节色温 | colortemp → 新值 (2000-10000) |
| SWITCH_SIGNAL_SOURCE | 10 | 切换信号源 | inputMode → hdmi/dvi |

## 执行流程

### 完整的指令执行流程

```
1. 用户调用 POST /api/commands/{id}/execute
       ↓
2. CommandController.executeCommand()
       ↓
3. CommandService.executeCommand()
       ↓
4. 指令状态: PENDING → EXECUTING
       ↓
5. commandRepository.save() (保存EXECUTING状态)
       ↓
6. executeCommandOnTerminal(command)
   ├─ 查找终端: terminalService.findBySerialNo()
   ├─ 根据cmdNum确定指令类型
   ├─ switch (cmdType) 执行对应逻辑
   ├─ 更新Terminal对象的状态/参数
   └─ terminalService.updateTerminal() (保存终端状态)
       ↓
7. 指令状态: EXECUTING → SUCCESS (成功) / FAILED (失败)
       ↓
8. commandRepository.save() (保存最终状态)
       ↓
9. 返回执行结果给前端
```

## 测试步骤

### 测试SLEEP指令

1. **准备工作**
   - 登录系统: http://localhost
   - 用户名: `dockeradmin`
   - 密码: `docker123456`

2. **注册终端**
   - 进入 [终端管理] → [终端列表]
   - 点击"注册终端"
   - 填写设备名称、密码等信息
   - 提交后，终端状态默认为 `ONLINE`

3. **发送SLEEP指令**
   - 进入 [指令管理] → [发送指令]
   - 选择刚注册的终端
   - 指令类型选择 "睡眠指令" (cmdNum=4)
   - 点击发送

4. **执行指令**
   - 进入 [指令管理] → [指令历史]
   - 找到刚发送的SLEEP指令 (状态为PENDING)
   - 点击"执行"按钮

5. **验证结果**
   - 指令状态应该变为: PENDING → EXECUTING → SUCCESS
   - 返回 [终端管理] → [终端列表]
   - 查看终端状态，应该显示为 `SLEEP`
   - 终端的 powerStatus 应该为 `0`

### 测试WAKEUP指令

继续上述步骤，发送"唤醒指令"(cmdNum=5)，终端状态应该从 `SLEEP` 变回 `ONLINE`。

## 改进点

### 修复前 vs 修复后

| 维度 | 修复前 | 修复后 |
|-----|-------|-------|
| **指令执行** | ❌ 只改变指令状态 | ✅ 真正执行指令逻辑 |
| **终端状态** | ❌ 不更新 | ✅ 根据指令类型更新 |
| **错误处理** | ❌ 无 | ✅ try-catch捕获异常 |
| **响应记录** | ❌ 无 | ✅ 记录responseCode和responseBody |
| **日志记录** | ⚠️ 简单 | ✅ 详细的执行日志 |
| **事务管理** | ✅ 有 | ✅ 保持 |

## 注意事项

### 1. 终端必须存在

执行指令前会检查终端是否存在，如果终端不存在会抛出404异常。

### 2. 指令状态限制

只能执行状态为 `PENDING` 的指令。如果指令已经是 `EXECUTING`、`SUCCESS`、`FAILED` 或 `CANCELLED` 状态，执行会失败。

### 3. 事务一致性

整个执行过程在一个事务中完成，确保指令状态和终端状态的一致性。如果更新终端状态失败，指令会标记为 `FAILED`。

### 4. 参数验证

对于需要参数的指令（如亮度、音量），会在 `CommandType.buildRaw()` 方法中进行参数验证。

### 5. 真实硬件集成

**当前实现**: 直接更新数据库中的终端状态（模拟）

**生产环境**: 需要通过HTTP、MQTT或WebSocket向真实终端设备发送指令，并等待设备响应。

```java
// 示例：真实环境可能需要
RestTemplate restTemplate = new RestTemplate();
String terminalApiUrl = "http://" + terminal.getIpAddress() + ":8080/api/action";
ResponseEntity<String> response = restTemplate.postForEntity(
    terminalApiUrl, 
    command.getRequestBody(), 
    String.class
);
```

## 依赖注入

新增了对 `TerminalService` 的依赖：

```java
@Autowired
private TerminalService terminalService;
```

这样可以在指令执行时调用终端服务更新终端状态。

## 相关文件

- `src/main/java/com/cloudcontrol/nexus/modules/command/service/impl/CommandServiceImpl.java` - 主要修改文件
- `src/main/java/com/cloudcontrol/nexus/modules/terminal/service/TerminalService.java` - 终端服务接口
- `src/main/java/com/cloudcontrol/nexus/modules/command/enums/CommandType.java` - 指令类型枚举
- `src/main/java/com/cloudcontrol/nexus/modules/terminal/enums/TerminalStatus.java` - 终端状态枚举

## 总结

✅ **问题已解决**: 现在执行指令会真正更新终端状态

✅ **功能完整**: 实现了7种主要指令类型的执行逻辑

✅ **错误处理**: 完善的异常捕获和错误反馈

✅ **日志记录**: 详细的执行日志便于排查问题

✅ **事务一致**: 保证数据一致性

⚠️ **后续优化**: 可考虑集成真实硬件设备通信（HTTP/MQTT/WebSocket）

