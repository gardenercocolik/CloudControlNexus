package com.cloudcontrol.nexus.modules.command.repository;

import com.cloudcontrol.nexus.modules.command.entity.Command;
import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 指令数据访问层
 * 提供指令相关的数据库操作
 *
 * @author CloudControl
 */
@Repository
public interface CommandRepository extends JpaRepository<Command, Long> {

    /**
     * 根据终端ID查询所有指令
     */
    List<Command> findByTerminalId(Integer terminalId);

    /**
     * 根据指令类型编号查询
     */
    List<Command> findByCmdNum(Integer cmdNum);

    /**
     * 根据指令状态查询
     */
    List<Command> findByStatus(CommandStatus status);

    /**
     * 根据终端ID和状态查询
     */
    List<Command> findByTerminalIdAndStatus(Integer terminalId, CommandStatus status);

    /**
     * 根据用户ID查询指令
     */
    List<Command> findByUserId(Long userId);

    /**
     * 根据创建时间范围查询
     */
    List<Command> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据终端ID批量删除指令
     */
    void deleteByTerminalId(Integer terminalId);

    /**
     * 查询待执行的指令（按创建时间排序）
     */
    @Query("SELECT c FROM Command c WHERE c.status = 'PENDING' ORDER BY c.createdAt ASC")
    List<Command> findPendingCommands();

    /**
     * 查询指定终端的待执行指令
     */
    @Query("SELECT c FROM Command c WHERE c.terminalId = :terminalId AND c.status = 'PENDING' ORDER BY c.createdAt ASC")
    List<Command> findPendingCommandsByTerminalId(@Param("terminalId") Integer terminalId);

    /**
     * 查询执行中的指令
     */
    List<Command> findByStatusOrderByExecutedAtDesc(CommandStatus status);

    /**
     * 统计指定状态的指令数量
     */
    long countByStatus(CommandStatus status);

    /**
     * 统计指定终端的指令数量
     */
    long countByTerminalId(Integer terminalId);

    /**
     * 查询最近的指令（限制数量）
     */
    @Query("SELECT c FROM Command c ORDER BY c.createdAt DESC")
    List<Command> findRecentCommands();
}

