package com.cloudcontrol.nexus.modules.terminal.controller;

import com.cloudcontrol.nexus.common.util.Result;
import com.cloudcontrol.nexus.modules.terminal.dto.TerminalLoginRequest;
import com.cloudcontrol.nexus.modules.terminal.dto.TerminalRegisterRequest;
import com.cloudcontrol.nexus.modules.terminal.dto.TerminalRegisterResponse;
import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.entity.TerminalGroup;
import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalGroupService;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 终端控制器
 *
 * @author CloudControl
 */
@RestController
@RequestMapping("/terminals")
@CrossOrigin(origins = "*")
public class TerminalController {

    @Autowired
    private TerminalService terminalService;

    @Autowired
    private TerminalGroupService terminalGroupService;

    /**
     * 终端注册（公开接口）
     */
    @PostMapping("/auth/register")
    public ResponseEntity<Result<TerminalRegisterResponse>> register(@Valid @RequestBody TerminalRegisterRequest request) {
        Terminal terminal = new Terminal();
        terminal.setAccountName(request.getAccountName());
        terminal.setPassword(request.getPassword());
        
        // 处理设备名称
        String deviceName = request.getDeviceName();
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = "CLCA_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        terminal.setDeviceName(deviceName);
        
        // 设置状态
        if (request.getStatus() != null) {
            terminal.setStatus(TerminalStatus.fromString(request.getStatus()));
        }

        Terminal registered = terminalService.registerTerminal(terminal);

        TerminalRegisterResponse response = new TerminalRegisterResponse(
                registered.getSerialNo(),
                registered.getDeviceName()
        );

        return ResponseEntity.ok(Result.success("终端注册成功", response));
    }

    /**
     * 终端登录（公开接口）
     */
    @PostMapping("/auth/login")
    public ResponseEntity<Result<Terminal>> login(@Valid @RequestBody TerminalLoginRequest request) {
        Terminal terminal = terminalService.loginTerminal(request.getAccountName(), request.getPassword());
        return ResponseEntity.ok(Result.success("终端登录成功", terminal));
    }

    /**
     * 获取所有终端
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Terminal>>> getAllTerminals() {
        List<Terminal> terminals = terminalService.findAllTerminals();
        return ResponseEntity.ok(Result.success("获取终端列表成功", terminals));
    }

    /**
     * 分页查询终端
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<Page<Terminal>>> getTerminalsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<Terminal> terminalPage = terminalService.findTerminalsByPage(pageable);
        return ResponseEntity.ok(Result.success("分页查询终端成功", terminalPage));
    }

    /**
     * 根据序列号获取终端
     */
    @GetMapping("/{serialNo}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<Terminal>> getTerminalBySerialNo(@PathVariable Integer serialNo) {
        Optional<Terminal> terminal = terminalService.findBySerialNo(serialNo);
        if (terminal.isPresent()) {
            return ResponseEntity.ok(Result.success("获取终端成功", terminal.get()));
        }
        return ResponseEntity.ok(Result.error(404, "终端不存在"));
    }

    /**
     * 创建终端
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<Terminal>> createTerminal(@RequestBody Terminal terminal) {
        Terminal created = terminalService.createTerminal(terminal);
        return ResponseEntity.ok(Result.success("创建终端成功", created));
    }

    /**
     * 更新终端
     */
    @PutMapping("/{serialNo}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<Terminal>> updateTerminal(@PathVariable Integer serialNo, @RequestBody Terminal terminal) {
        Terminal updated = terminalService.updateTerminal(serialNo, terminal);
        return ResponseEntity.ok(Result.success("更新终端成功", updated));
    }

    /**
     * 删除终端
     */
    @DeleteMapping("/{serialNo}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Void>> deleteTerminal(@PathVariable Integer serialNo) {
        terminalService.deleteTerminal(serialNo);
        return ResponseEntity.ok(Result.success("删除终端成功", null));
    }

    /**
     * 更新心跳
     */
    @PostMapping("/{serialNo}/heartbeat")
    public ResponseEntity<Result<Terminal>> updateHeartbeat(@PathVariable Integer serialNo) {
        Terminal terminal = terminalService.updateHeartbeat(serialNo);
        return ResponseEntity.ok(Result.success("心跳更新成功", terminal));
    }

    /**
     * 获取在线终端
     */
    @GetMapping("/online")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Terminal>>> getOnlineTerminals() {
        List<Terminal> terminals = terminalService.findOnlineTerminals();
        return ResponseEntity.ok(Result.success("获取在线终端成功", terminals));
    }

    /**
     * 获取离线终端
     */
    @GetMapping("/offline")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Terminal>>> getOfflineTerminals() {
        List<Terminal> terminals = terminalService.findOfflineTerminals();
        return ResponseEntity.ok(Result.success("获取离线终端成功", terminals));
    }

    /**
     * 根据终端组ID获取终端
     */
    @GetMapping("/group/{groupId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<Terminal>>> getTerminalsByGroupId(@PathVariable Long groupId) {
        List<Terminal> terminals = terminalService.findByTerminalGroupId(groupId);
        return ResponseEntity.ok(Result.success("获取终端组的终端列表成功", terminals));
    }

    // ============= 终端组管理接口 =============

    /**
     * 创建终端组
     */
    @PostMapping("/groups")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<TerminalGroup>> createGroup(@RequestBody TerminalGroup group) {
        TerminalGroup created = terminalGroupService.createGroup(group);
        return ResponseEntity.ok(Result.success("创建终端组成功", created));
    }

    /**
     * 获取所有终端组
     */
    @GetMapping("/groups")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<TerminalGroup>>> getAllGroups() {
        List<TerminalGroup> groups = terminalGroupService.findAllGroups();
        return ResponseEntity.ok(Result.success("获取终端组列表成功", groups));
    }

    /**
     * 获取根终端组
     */
    @GetMapping("/groups/root")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<List<TerminalGroup>>> getRootGroups() {
        List<TerminalGroup> groups = terminalGroupService.findRootGroups();
        return ResponseEntity.ok(Result.success("获取根终端组成功", groups));
    }

    /**
     * 根据ID获取终端组
     */
    @GetMapping("/groups/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR', 'EDITOR')")
    public ResponseEntity<Result<TerminalGroup>> getGroupById(@PathVariable Long id) {
        Optional<TerminalGroup> group = terminalGroupService.findById(id);
        if (group.isPresent()) {
            return ResponseEntity.ok(Result.success("获取终端组成功", group.get()));
        }
        return ResponseEntity.ok(Result.error(404, "终端组不存在"));
    }

    /**
     * 更新终端组
     */
    @PutMapping("/groups/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'OPERATOR')")
    public ResponseEntity<Result<TerminalGroup>> updateGroup(@PathVariable Long id, @RequestBody TerminalGroup group) {
        TerminalGroup updated = terminalGroupService.updateGroup(id, group);
        return ResponseEntity.ok(Result.success("更新终端组成功", updated));
    }

    /**
     * 删除终端组
     */
    @DeleteMapping("/groups/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Result<Void>> deleteGroup(@PathVariable Long id) {
        terminalGroupService.deleteGroup(id);
        return ResponseEntity.ok(Result.success("删除终端组成功", null));
    }
}

