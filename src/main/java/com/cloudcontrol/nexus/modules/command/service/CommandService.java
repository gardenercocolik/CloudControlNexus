package com.cloudcontrol.nexus.modules.command.service;

import com.cloudcontrol.nexus.modules.command.entity.Command;
import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 指令服务接口
 *
 * @author CloudControl
 */
public interface CommandService {

    /**
     * 创建指令
     */
    Command createCommand(Command command);

    /**
     * 根据ID查找指令
     */
    Optional<Command> findById(Long id);

    /**
     * 根据终端ID查找指令
     */
    List<Command> findByTerminalId(Integer terminalId);

    /**
     * 根据状态查找指令
     */
    List<Command> findByStatus(CommandStatus status);

    /**
     * 查找待执行的指令
     */
    List<Command> findPendingCommands();

    /**
     * 查找指定终端的待执行指令
     */
    List<Command> findPendingCommandsByTerminalId(Integer terminalId);

    /**
     * 更新指令
     */
    Command updateCommand(Long id, Command command);

    /**
     * 更新指令状态
     */
    Command updateStatus(Long id, CommandStatus status);

    /**
     * 删除指令
     */
    void deleteCommand(Long id);

    /**
     * 批量删除终端的所有指令
     */
    void deleteByTerminalId(Integer terminalId);

    /**
     * 执行指令
     */
    Command executeCommand(Long id);

    /**
     * 取消指令
     */
    Command cancelCommand(Long id);

    /**
     * 获取所有指令
     */
    List<Command> findAllCommands();

    /**
     * 分页查询指令
     */
    Page<Command> findCommandsByPage(Pageable pageable);

    /**
     * 根据用户ID查找指令
     */
    List<Command> findByUserId(Long userId);

    /**
     * 根据时间范围查找指令
     */
    List<Command> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计指定状态的指令数量
     */
    long countByStatus(CommandStatus status);

    /**
     * 统计指定终端的指令数量
     */
    long countByTerminalId(Integer terminalId);
}

