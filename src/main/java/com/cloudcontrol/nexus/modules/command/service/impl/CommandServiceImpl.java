package com.cloudcontrol.nexus.modules.command.service.impl;

import com.cloudcontrol.nexus.common.exception.BusinessException;
import com.cloudcontrol.nexus.modules.command.entity.Command;
import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;
import com.cloudcontrol.nexus.modules.command.enums.CommandType;
import com.cloudcontrol.nexus.modules.command.repository.CommandRepository;
import com.cloudcontrol.nexus.modules.command.service.CommandService;
import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 指令服务实现类
 *
 * @author CloudControl
 */
@Service
public class CommandServiceImpl implements CommandService {

    private static final Logger logger = LoggerFactory.getLogger(CommandServiceImpl.class);

    @Autowired
    private CommandRepository commandRepository;

    @Autowired
    private TerminalService terminalService;

    @Override
    @Transactional
    public Command createCommand(Command command) {
        // 设置默认值
        if (command.getStatus() == null) {
            command.setStatus(CommandStatus.PENDING);
        }

        // 如果有cmdNum但没有cmdType，自动填充
        if (command.getCmdNum() != null && command.getCmdType() == null) {
            try {
                CommandType type = CommandType.fromCmdNum(command.getCmdNum());
                command.setCmdType(type.getCmdType());
            } catch (Exception e) {
                logger.warn("无法识别的指令类型编号: {}", command.getCmdNum());
            }
        }

        // 构建请求体
        if (command.getRequestBody() == null && command.getCmdNum() != null) {
            try {
                String requestBody = command.buildRequestBody();
                command.setRequestBody(requestBody);
            } catch (Exception e) {
                logger.error("构建请求体失败", e);
                throw new BusinessException(400, "构建请求体失败: " + e.getMessage());
            }
        }

        return commandRepository.save(command);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Command> findById(Long id) {
        return commandRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findByTerminalId(Integer terminalId) {
        return commandRepository.findByTerminalId(terminalId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findByStatus(CommandStatus status) {
        return commandRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findPendingCommands() {
        return commandRepository.findPendingCommands();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findPendingCommandsByTerminalId(Integer terminalId) {
        return commandRepository.findPendingCommandsByTerminalId(terminalId);
    }

    @Override
    @Transactional
    public Command updateCommand(Long id, Command command) {
        Command existingCommand = findById(id)
                .orElseThrow(() -> new BusinessException(404, "指令不存在"));

        // 更新可修改的字段
        if (command.getStatus() != null) {
            existingCommand.setStatus(command.getStatus());
        }
        if (command.getResponseBody() != null) {
            existingCommand.setResponseBody(command.getResponseBody());
        }
        if (command.getResponseCode() != null) {
            existingCommand.setResponseCode(command.getResponseCode());
        }
        if (command.getExecutedAt() != null) {
            existingCommand.setExecutedAt(command.getExecutedAt());
        }

        return commandRepository.save(existingCommand);
    }

    @Override
    @Transactional
    public Command updateStatus(Long id, CommandStatus status) {
        Command command = findById(id)
                .orElseThrow(() -> new BusinessException(404, "指令不存在"));

        command.setStatus(status);
        
        // 如果设置为执行中，记录执行时间
        if (status == CommandStatus.EXECUTING && command.getExecutedAt() == null) {
            command.setExecutedAt(LocalDateTime.now());
        }

        return commandRepository.save(command);
    }

    @Override
    @Transactional
    public void deleteCommand(Long id) {
        if (!commandRepository.existsById(id)) {
            throw new BusinessException(404, "指令不存在");
        }
        commandRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByTerminalId(Integer terminalId) {
        commandRepository.deleteByTerminalId(terminalId);
    }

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
        
        logger.info("指令已发送到终端队列: ID={}, 终端ID={}, 类型={}", 
                id, command.getTerminalId(), command.getCmdType());
        
        logger.info("等待终端执行并回调结果...");

        // 注意：这里不直接更新终端状态
        // 终端会通过 POST /terminals/callback/command-result 上报执行结果
        // 届时再更新指令状态和终端状态

        return commandRepository.save(command);
    }

    // 已删除executeCommandOnTerminal方法
    // 现在使用异步回调模式，终端执行完成后主动上报结果

    @Override
    @Transactional
    public Command cancelCommand(Long id) {
        Command command = findById(id)
                .orElseThrow(() -> new BusinessException(404, "指令不存在"));

        if (command.getStatus() == CommandStatus.SUCCESS || command.getStatus() == CommandStatus.FAILED) {
            throw new BusinessException(400, "已完成的指令无法取消");
        }

        command.markAsCancelled();
        return commandRepository.save(command);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findAllCommands() {
        return commandRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Command> findCommandsByPage(Pageable pageable) {
        return commandRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findByUserId(Long userId) {
        return commandRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Command> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return commandRepository.findByCreatedAtBetween(startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(CommandStatus status) {
        return commandRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByTerminalId(Integer terminalId) {
        return commandRepository.countByTerminalId(terminalId);
    }
}
