package com.cloudcontrol.nexus.modules.command.service.impl;

import com.cloudcontrol.nexus.common.exception.BusinessException;
import com.cloudcontrol.nexus.modules.command.entity.CommandResult;
import com.cloudcontrol.nexus.modules.command.repository.CommandResultRepository;
import com.cloudcontrol.nexus.modules.command.service.CommandResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 指令结果服务实现类
 *
 * @author CloudControl
 */
@Service
public class CommandResultServiceImpl implements CommandResultService {

    @Autowired
    private CommandResultRepository commandResultRepository;

    @Override
    @Transactional
    public CommandResult createResult(CommandResult result) {
        return commandResultRepository.save(result);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CommandResult> findById(Long id) {
        return commandResultRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CommandResult> findByCommandId(Long commandId) {
        return commandResultRepository.findByCommandId(commandId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandResult> findAllByCommandId(Long commandId) {
        return commandResultRepository.findAllByCommandId(commandId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandResult> findSuccessResults() {
        return commandResultRepository.findSuccessResults();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandResult> findFailedResults() {
        return commandResultRepository.findFailedResults();
    }

    @Override
    @Transactional
    public void deleteResult(Long id) {
        if (!commandResultRepository.existsById(id)) {
            throw new BusinessException(404, "指令结果不存在");
        }
        commandResultRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByCommandId(Long commandId) {
        commandResultRepository.deleteByCommandId(commandId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandResult> findAllResults() {
        return commandResultRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommandResult> findResultsByPage(Pageable pageable) {
        return commandResultRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommandResult> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime) {
        return commandResultRepository.findByCreatedAtBetween(startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSuccessResults() {
        return commandResultRepository.countSuccessResults();
    }

    @Override
    @Transactional(readOnly = true)
    public long countFailedResults() {
        return commandResultRepository.countFailedResults();
    }
}

