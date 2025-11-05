package com.cloudcontrol.nexus.modules.terminal.service;

import com.cloudcontrol.nexus.modules.terminal.entity.TerminalGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 终端组服务接口
 *
 * @author CloudControl
 */
public interface TerminalGroupService {

    /**
     * 创建终端组
     */
    TerminalGroup createGroup(TerminalGroup group);

    /**
     * 更新终端组
     */
    TerminalGroup updateGroup(Long id, TerminalGroup group);

    /**
     * 删除终端组
     */
    void deleteGroup(Long id);

    /**
     * 根据ID查找终端组
     */
    Optional<TerminalGroup> findById(Long id);

    /**
     * 根据名称查找终端组
     */
    Optional<TerminalGroup> findByName(String name);

    /**
     * 获取所有终端组
     */
    List<TerminalGroup> findAllGroups();

    /**
     * 分页查询终端组
     */
    Page<TerminalGroup> findGroupsByPage(Pageable pageable);

    /**
     * 查找根组（无父组）
     */
    List<TerminalGroup> findRootGroups();

    /**
     * 根据父组ID查找子组
     */
    List<TerminalGroup> findByParentId(Long parentId);

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);
}

