package com.cloudcontrol.nexus.modules.command.service;

import com.cloudcontrol.nexus.modules.command.entity.CommandResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 指令结果服务接口
 *
 * @author CloudControl
 */
public interface CommandResultService {

    /**
     * 创建指令结果
     */
    CommandResult createResult(CommandResult result);

    /**
     * 根据ID查找结果
     */
    Optional<CommandResult> findById(Long id);

    /**
     * 根据指令ID查找结果
     */
    Optional<CommandResult> findByCommandId(Long commandId);

    /**
     * 根据指令ID查找所有结果
     */
    List<CommandResult> findAllByCommandId(Long commandId);

    /**
     * 查找成功的结果
     */
    List<CommandResult> findSuccessResults();

    /**
     * 查找失败的结果
     */
    List<CommandResult> findFailedResults();

    /**
     * 删除结果
     */
    void deleteResult(Long id);

    /**
     * 删除指令的所有结果
     */
    void deleteByCommandId(Long commandId);

    /**
     * 获取所有结果
     */
    List<CommandResult> findAllResults();

    /**
     * 分页查询结果
     */
    Page<CommandResult> findResultsByPage(Pageable pageable);

    /**
     * 根据时间范围查找结果
     */
    List<CommandResult> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 统计成功的结果数量
     */
    long countSuccessResults();

    /**
     * 统计失败的结果数量
     */
    long countFailedResults();
}

