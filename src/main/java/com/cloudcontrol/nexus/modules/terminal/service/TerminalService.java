package com.cloudcontrol.nexus.modules.terminal.service;

import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 终端服务接口
 *
 * @author CloudControl
 */
public interface TerminalService {

    /**
     * 注册终端
     */
    Terminal registerTerminal(Terminal terminal);

    /**
     * 终端登录（更新心跳）
     */
    Terminal loginTerminal(String accountName, String password);

    /**
     * 创建终端
     */
    Terminal createTerminal(Terminal terminal);

    /**
     * 更新终端
     */
    Terminal updateTerminal(Integer serialNo, Terminal terminal);

    /**
     * 删除终端
     */
    void deleteTerminal(Integer serialNo);

    /**
     * 根据序列号查找终端
     */
    Optional<Terminal> findBySerialNo(Integer serialNo);

    /**
     * 根据设备名称查找终端
     */
    Optional<Terminal> findByDeviceName(String deviceName);

    /**
     * 获取所有终端
     */
    List<Terminal> findAllTerminals();

    /**
     * 分页查询终端
     */
    Page<Terminal> findTerminalsByPage(Pageable pageable);

    /**
     * 根据终端组查找终端
     */
    List<Terminal> findByTerminalGroupId(Long groupId);

    /**
     * 根据状态查找终端
     */
    List<Terminal> findByStatus(TerminalStatus status);

    /**
     * 查找在线终端
     */
    List<Terminal> findOnlineTerminals();

    /**
     * 查找离线终端
     */
    List<Terminal> findOfflineTerminals();

    /**
     * 更新心跳
     */
    Terminal updateHeartbeat(Integer serialNo);

    /**
     * 检查设备名称是否存在
     */
    boolean existsByDeviceName(String deviceName);

    /**
     * 统计终端数量
     */
    long countByStatus(TerminalStatus status);
}

