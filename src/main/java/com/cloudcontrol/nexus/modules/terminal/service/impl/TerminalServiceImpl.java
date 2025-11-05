package com.cloudcontrol.nexus.modules.terminal.service.impl;

import com.cloudcontrol.nexus.common.exception.BusinessException;
import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import com.cloudcontrol.nexus.modules.terminal.repository.TerminalRepository;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 终端服务实现类
 *
 * @author CloudControl
 */
@Service
public class TerminalServiceImpl implements TerminalService {

    private static final Logger logger = LoggerFactory.getLogger(TerminalServiceImpl.class);

    @Autowired
    private TerminalRepository terminalRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Terminal registerTerminal(Terminal terminal) {
        // 检查设备名称
        if (terminal.getDeviceName() == null || terminal.getDeviceName().isEmpty()) {
            // 自动生成设备名称
            terminal.setDeviceName("CLCA_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        if (existsByDeviceName(terminal.getDeviceName())) {
            throw new BusinessException(400, "设备名称已存在");
        }

        // 加密密码
        if (terminal.getPassword() != null) {
            terminal.setPassword(passwordEncoder.encode(terminal.getPassword()));
        }

        // 设置默认状态
        terminal.setStatus(TerminalStatus.ONLINE);
        terminal.updateHeartbeat();

        logger.info("注册终端: {}", terminal.getDeviceName());
        return terminalRepository.save(terminal);
    }

    @Override
    @Transactional
    public Terminal loginTerminal(String accountName, String password) {
        Terminal terminal = terminalRepository.findByAccountName(accountName)
                .orElseThrow(() -> new BusinessException(401, "终端账号不存在"));

        // 验证密码
        if (!passwordEncoder.matches(password, terminal.getPassword())) {
            throw new BusinessException(401, "密码错误");
        }

        // 更新心跳和状态
        terminal.updateHeartbeat();
        terminal.setStatus(TerminalStatus.ONLINE);

        logger.info("终端登录: {} ({})", accountName, terminal.getSerialNo());
        return terminalRepository.save(terminal);
    }

    @Override
    @Transactional
    public Terminal createTerminal(Terminal terminal) {
        if (existsByDeviceName(terminal.getDeviceName())) {
            throw new BusinessException(400, "设备名称已存在");
        }

        // 加密密码
        if (terminal.getPassword() != null && !terminal.getPassword().isEmpty()) {
            terminal.setPassword(passwordEncoder.encode(terminal.getPassword()));
        }

        // 设置默认状态
        if (terminal.getStatus() == null) {
            terminal.setStatus(TerminalStatus.OFFLINE);
        }

        return terminalRepository.save(terminal);
    }

    @Override
    @Transactional
    public Terminal updateTerminal(Integer serialNo, Terminal terminal) {
        Terminal existing = findBySerialNo(serialNo)
                .orElseThrow(() -> new BusinessException(404, "终端不存在"));

        // 更新字段（不更新密码和序列号）
        if (terminal.getDeviceName() != null && !terminal.getDeviceName().equals(existing.getDeviceName())) {
            if (existsByDeviceName(terminal.getDeviceName())) {
                throw new BusinessException(400, "设备名称已存在");
            }
            existing.setDeviceName(terminal.getDeviceName());
        }

        if (terminal.getAccountName() != null) {
            existing.setAccountName(terminal.getAccountName());
        }
        if (terminal.getLedDescription() != null) {
            existing.setLedDescription(terminal.getLedDescription());
        }
        if (terminal.getStatus() != null) {
            existing.setStatus(terminal.getStatus());
        }
        if (terminal.getBrightness() != null) {
            existing.setBrightness(terminal.getBrightness());
        }
        if (terminal.getVolume() != null) {
            existing.setVolume(terminal.getVolume());
        }
        if (terminal.getInputMode() != null) {
            existing.setInputMode(terminal.getInputMode());
        }
        if (terminal.getProgram() != null) {
            existing.setProgram(terminal.getProgram());
        }
        if (terminal.getLat() != null) {
            existing.setLat(terminal.getLat());
        }
        if (terminal.getLng() != null) {
            existing.setLng(terminal.getLng());
        }

        return terminalRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteTerminal(Integer serialNo) {
        if (!terminalRepository.existsById(serialNo)) {
            throw new BusinessException(404, "终端不存在");
        }
        terminalRepository.deleteById(serialNo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Terminal> findBySerialNo(Integer serialNo) {
        return terminalRepository.findById(serialNo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Terminal> findByDeviceName(String deviceName) {
        return terminalRepository.findByDeviceName(deviceName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terminal> findAllTerminals() {
        return terminalRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Terminal> findTerminalsByPage(Pageable pageable) {
        return terminalRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terminal> findByTerminalGroupId(Long groupId) {
        return terminalRepository.findByTerminalGroupId(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terminal> findByStatus(TerminalStatus status) {
        return terminalRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terminal> findOnlineTerminals() {
        // 5分钟内有心跳的视为在线
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        return terminalRepository.findOnlineTerminals(threshold);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terminal> findOfflineTerminals() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        return terminalRepository.findOfflineTerminals(threshold);
    }

    @Override
    @Transactional
    public Terminal updateHeartbeat(Integer serialNo) {
        Terminal terminal = findBySerialNo(serialNo)
                .orElseThrow(() -> new BusinessException(404, "终端不存在"));

        terminal.updateHeartbeat();
        return terminalRepository.save(terminal);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDeviceName(String deviceName) {
        return terminalRepository.existsByDeviceName(deviceName);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(TerminalStatus status) {
        return terminalRepository.countByStatus(status);
    }
}

