package com.cloudcontrol.nexus.modules.command.controller;

import com.cloudcontrol.nexus.common.util.Result;
import com.cloudcontrol.nexus.modules.command.dto.CommandRequest;
import com.cloudcontrol.nexus.modules.command.entity.Command;
import com.cloudcontrol.nexus.modules.command.entity.CommandResult;
import com.cloudcontrol.nexus.modules.command.enums.CommandType;
import com.cloudcontrol.nexus.modules.command.service.CommandResultService;
import com.cloudcontrol.nexus.modules.command.service.CommandService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 指令控制器
 *
 * @author CloudControl
 */
@RestController
@RequestMapping("/commands")
@CrossOrigin(origins = "*")
public class CommandController {

    @Autowired
    private CommandService commandService;

    @Autowired
    private CommandResultService commandResultService;

    /**
     * 创建指令
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<Command>> createCommand(@Valid @RequestBody CommandRequest request) {
        // 创建指令对象
        Command command = new Command();
        command.setTerminalId(request.getTerminalId());
        command.setCmdNum(request.getCmdNum());
        
        // 设置value（用于构建请求体）
        if (request.getValue() != null) {
            command.setValue(Optional.of(request.getValue()));
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getName() != null) {
            // TODO: 从用户名获取用户ID
            // command.setUserId(userId);
        }

        Command createdCommand = commandService.createCommand(command);
        return ResponseEntity.ok(Result.success("指令创建成功", createdCommand));
    }

    /**
     * 获取所有指令
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Command>>> getAllCommands() {
        List<Command> commands = commandService.findAllCommands();
        return ResponseEntity.ok(Result.success("获取指令列表成功", commands));
    }

    /**
     * 分页查询指令
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<Page<Command>>> getCommandsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Command> commandPage = commandService.findCommandsByPage(pageable);
        return ResponseEntity.ok(Result.success("分页查询指令成功", commandPage));
    }

    /**
     * 根据ID获取指令
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<Command>> getCommandById(@PathVariable Long id) {
        Optional<Command> command = commandService.findById(id);
        if (command.isPresent()) {
            return ResponseEntity.ok(Result.success("获取指令成功", command.get()));
        }
        return ResponseEntity.ok(Result.error(404, "指令不存在"));
    }

    /**
     * 根据终端ID获取指令列表
     */
    @GetMapping("/terminal/{terminalId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Command>>> getCommandsByTerminalId(@PathVariable Integer terminalId) {
        List<Command> commands = commandService.findByTerminalId(terminalId);
        return ResponseEntity.ok(Result.success("获取终端指令列表成功", commands));
    }

    /**
     * 获取待执行的指令
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Command>>> getPendingCommands() {
        List<Command> commands = commandService.findPendingCommands();
        return ResponseEntity.ok(Result.success("获取待执行指令成功", commands));
    }

    /**
     * 获取指定终端的待执行指令
     */
    @GetMapping("/terminal/{terminalId}/pending")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Command>>> getPendingCommandsByTerminalId(@PathVariable Integer terminalId) {
        List<Command> commands = commandService.findPendingCommandsByTerminalId(terminalId);
        return ResponseEntity.ok(Result.success("获取终端待执行指令成功", commands));
    }

    /**
     * 执行指令
     */
    @PostMapping("/{id}/execute")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<Command>> executeCommand(@PathVariable Long id) {
        Command command = commandService.executeCommand(id);
        return ResponseEntity.ok(Result.success("指令执行中", command));
    }

    /**
     * 取消指令
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<Command>> cancelCommand(@PathVariable Long id) {
        Command command = commandService.cancelCommand(id);
        return ResponseEntity.ok(Result.success("指令已取消", command));
    }

    /**
     * 删除指令
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Void>> deleteCommand(@PathVariable Long id) {
        commandService.deleteCommand(id);
        return ResponseEntity.ok(Result.success("删除指令成功", null));
    }

    /**
     * 获取指令的执行结果
     */
    @GetMapping("/{id}/result")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<CommandResult>> getCommandResult(@PathVariable Long id) {
        Optional<CommandResult> result = commandResultService.findByCommandId(id);
        if (result.isPresent()) {
            return ResponseEntity.ok(Result.success("获取指令结果成功", result.get()));
        }
        return ResponseEntity.ok(Result.error(404, "指令结果不存在"));
    }

    /**
     * 获取所有指令结果
     */
    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<List<CommandResult>>> getAllResults() {
        List<CommandResult> results = commandResultService.findAllResults();
        return ResponseEntity.ok(Result.success("获取结果列表成功", results));
    }

    /**
     * 获取指令类型列表
     */
    @GetMapping("/types")
    public ResponseEntity<Result<List<CommandTypeInfo>>> getCommandTypes() {
        List<CommandTypeInfo> types = java.util.Arrays.stream(CommandType.values())
                .map(type -> new CommandTypeInfo(
                        type.getCmdNum(),
                        type.getCmdType(),
                        type.getDesc(),
                        type.getKarma(),
                        type.getAuthorUrl()
                ))
                .toList();
        
        return ResponseEntity.ok(Result.success("获取指令类型列表成功", types));
    }

    /**
     * 指令类型信息（内部类）
     */
    public static class CommandTypeInfo {
        private int cmdNum;
        private String cmdType;
        private String description;
        private int karma;
        private String authorUrl;

        public CommandTypeInfo(int cmdNum, String cmdType, String description, int karma, String authorUrl) {
            this.cmdNum = cmdNum;
            this.cmdType = cmdType;
            this.description = description;
            this.karma = karma;
            this.authorUrl = authorUrl;
        }

        // Getter和Setter
        public int getCmdNum() { return cmdNum; }
        public void setCmdNum(int cmdNum) { this.cmdNum = cmdNum; }
        public String getCmdType() { return cmdType; }
        public void setCmdType(String cmdType) { this.cmdType = cmdType; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getKarma() { return karma; }
        public void setKarma(int karma) { this.karma = karma; }
        public String getAuthorUrl() { return authorUrl; }
        public void setAuthorUrl(String authorUrl) { this.authorUrl = authorUrl; }
    }
}

