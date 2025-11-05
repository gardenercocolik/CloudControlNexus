package com.cloudcontrol.nexus.modules.command.repository;

import com.cloudcontrol.nexus.modules.command.entity.CommandResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 指令结果数据访问层
 * 提供指令执行结果相关的数据库操作
 *
 * @author CloudControl
 */
@Repository
public interface CommandResultRepository extends JpaRepository<CommandResult, Long> {

    /**
     * 根据指令ID查询结果
     */
    Optional<CommandResult> findByCommandId(Long commandId);

    /**
     * 根据指令ID查询所有结果
     */
    List<CommandResult> findAllByCommandId(Long commandId);

    /**
     * 根据退出码查询结果
     */
    List<CommandResult> findByExitCode(Integer exitCode);

    /**
     * 查询成功的结果（退出码为0）
     */
    @Query("SELECT cr FROM CommandResult cr WHERE cr.exitCode = 0")
    List<CommandResult> findSuccessResults();

    /**
     * 查询失败的结果（退出码不为0或有错误信息）
     */
    @Query("SELECT cr FROM CommandResult cr WHERE cr.exitCode != 0 OR cr.errorMessage IS NOT NULL")
    List<CommandResult> findFailedResults();

    /**
     * 根据创建时间范围查询
     */
    List<CommandResult> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据执行时间范围查询
     */
    List<CommandResult> findByStartedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询执行时间超过指定毫秒数的结果
     */
    @Query("SELECT cr FROM CommandResult cr WHERE cr.durationMs > :durationMs")
    List<CommandResult> findSlowResults(@Param("durationMs") Long durationMs);

    /**
     * 统计指定指令的结果数量
     */
    long countByCommandId(Long commandId);

    /**
     * 统计成功的结果数量
     */
    @Query("SELECT COUNT(cr) FROM CommandResult cr WHERE cr.exitCode = 0")
    long countSuccessResults();

    /**
     * 统计失败的结果数量
     */
    @Query("SELECT COUNT(cr) FROM CommandResult cr WHERE cr.exitCode != 0 OR cr.errorMessage IS NOT NULL")
    long countFailedResults();

    /**
     * 删除指定指令的所有结果
     */
    void deleteByCommandId(Long commandId);

    /**
     * 查询最近的结果（按创建时间倒序）
     */
    @Query("SELECT cr FROM CommandResult cr ORDER BY cr.createdAt DESC")
    List<CommandResult> findRecentResults();
}

