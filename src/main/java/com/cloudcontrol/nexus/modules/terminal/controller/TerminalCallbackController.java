package com.cloudcontrol.nexus.modules.terminal.controller;

import java.util.Map;
import com.cloudcontrol.nexus.modules.command.entity.Command;
import com.cloudcontrol.nexus.modules.command.entity.CommandResult;
import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;
import com.cloudcontrol.nexus.modules.command.service.CommandResultService;
import com.cloudcontrol.nexus.modules.command.service.CommandService;
import com.cloudcontrol.nexus.modules.terminal.dto.TerminalCommandReportRequest;
import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 终端回调控制器
 * 用于接收终端上报的指令执行结果
 * 
 * @author CloudControl
 */
@RestController
@RequestMapping("/terminals/callback")
public class TerminalCallbackController {

    private static final Logger logger = LoggerFactory.getLogger(TerminalCallbackController.class);

    @Autowired
    private CommandService commandService;

    @Autowired
    private CommandResultService commandResultService;

    @Autowired
    private TerminalService terminalService;

    /**
     * 终端上报指令执行结果
     * 
     * @param request 包含commandId, exitCode, stdout, stderr等信息
     * @return 响应结果
     */
    @PostMapping("/command-result")
    public ResponseEntity<Map<String, Object>> reportCommandResult(
            @RequestBody TerminalCommandReportRequest request) {
        
        logger.info("收到终端上报的指令执行结果: commandId={}, exitCode={}, terminalSerialNo={}", 
                request.getCommandId(), request.getExitCode(), request.getTerminalSerialNo());

        try {
            // 1. 查找指令
            Command command = commandService.findById(request.getCommandId())
                    .orElseThrow(() -> new RuntimeException("指令不存在"));

            // 2. 验证指令状态（只能更新EXECUTING状态的指令）
            if (command.getStatus() != CommandStatus.EXECUTING) {
                logger.warn("指令状态不是EXECUTING，无法接受结果上报: commandId={}, 当前状态={}", 
                        request.getCommandId(), command.getStatus());
                return ResponseEntity.badRequest()
                        .body(Map.of("code", 400, "message", "指令状态不正确"));
            }

            // 3. 更新指令状态
            if (request.getExitCode() == 0) {
                command.setStatus(CommandStatus.SUCCESS);
                command.setResponseCode(200);
            } else {
                command.setStatus(CommandStatus.FAILED);
                command.setResponseCode(500);
            }
            command.setResponseBody(request.getStdout());
            commandService.updateCommand(command.getId(), command);

            // 4. 创建或更新CommandResult
            CommandResult commandResult = new CommandResult(command.getId());
            commandResult.finish(
                    request.getExitCode(), 
                    request.getStdout(), 
                    request.getStderr()
            );
            commandResultService.createResult(commandResult);

            // 5. 更新终端状态（根据上报的状态）
            if (request.getTerminalStatus() != null) {
                Terminal terminal = terminalService.findBySerialNo(request.getTerminalSerialNo())
                        .orElseThrow(() -> new RuntimeException("终端不存在"));
                
                terminal.setStatus(request.getTerminalStatus());
                
                // 更新其他可能变化的参数
                if (request.getBrightness() != null) {
                    terminal.setBrightness(request.getBrightness());
                }
                if (request.getVolume() != null) {
                    terminal.setVolume(request.getVolume());
                }
                if (request.getPowerStatus() != null) {
                    terminal.setPowerStatus(request.getPowerStatus());
                }
                
                terminal.updateHeartbeat(); // 更新心跳时间
                terminalService.updateTerminal(terminal.getSerialNo(), terminal);
                
                logger.info("终端状态已更新: serialNo={}, status={}", 
                        terminal.getSerialNo(), terminal.getStatus());
            }

            logger.info("指令执行结果处理完成: commandId={}, status={}", 
                    request.getCommandId(), command.getStatus());

            return ResponseEntity.ok(Map.of("code", 200, "message", "上报成功"));

        } catch (Exception e) {
            logger.error("处理指令执行结果失败", e);
            return ResponseEntity.status(500)
                    .body(Map.of("code", 500, "message", "处理失败: " + e.getMessage()));
        }
    }

    /**
     * 终端获取待执行的指令列表（轮询模式）
     * 
     * @param serialNo 终端序列号
     * @return 待执行的指令列表
     */
    @GetMapping("/pending-commands/{serialNo}")
    public ResponseEntity<Map<String, Object>> getPendingCommands(
            @PathVariable Integer serialNo) {
        
        logger.info("终端查询待执行指令: serialNo={}", serialNo);

        try {
            // 查找该终端的待执行指令
            java.util.List<Command> pendingCommands = 
                    commandService.findPendingCommandsByTerminalId(serialNo);

            logger.info("找到{}条待执行指令", pendingCommands.size());

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "查询成功",
                    "data", pendingCommands
            ));

        } catch (Exception e) {
            logger.error("查询待执行指令失败", e);
            return ResponseEntity.status(500)
                    .body(Map.of("code", 500, "message", "查询失败: " + e.getMessage()));
        }
    }
}

