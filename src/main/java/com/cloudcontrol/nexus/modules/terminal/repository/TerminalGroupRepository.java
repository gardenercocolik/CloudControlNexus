package com.cloudcontrol.nexus.modules.terminal.repository;

import com.cloudcontrol.nexus.modules.terminal.entity.TerminalGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 终端组数据访问层
 * 提供终端组相关的数据库操作
 *
 * @author CloudControl
 */
@Repository
public interface TerminalGroupRepository extends JpaRepository<TerminalGroup, Long> {

    /**
     * 根据名称查找终端组
     */
    Optional<TerminalGroup> findByName(String name);

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据父组ID查找子组列表
     */
    List<TerminalGroup> findByParentId(Long parentId);

    /**
     * 查找根组（无父组的组）
     */
    @Query("SELECT tg FROM TerminalGroup tg WHERE tg.parent IS NULL")
    List<TerminalGroup> findRootGroups();

    /**
     * 根据启用状态查找
     */
    List<TerminalGroup> findByEnabled(Boolean enabled);

    /**
     * 按排序字段查询
     */
    List<TerminalGroup> findAllByOrderBySortOrderAsc();

    /**
     * 根据名称模糊查询
     */
    List<TerminalGroup> findByNameContainingIgnoreCase(String name);

    /**
     * 统计子组数量
     */
    @Query("SELECT COUNT(tg) FROM TerminalGroup tg WHERE tg.parent.id = :parentId")
    long countChildrenByParentId(@Param("parentId") Long parentId);
}

