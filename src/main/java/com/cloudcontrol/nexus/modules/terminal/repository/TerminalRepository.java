package com.cloudcontrol.nexus.modules.terminal.repository;

import com.cloudcontrol.nexus.modules.terminal.entity.Terminal;
import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 终端数据访问层
 * 提供终端相关的数据库操作
 *
 * @author CloudControl
 */
@Repository
public interface TerminalRepository extends JpaRepository<Terminal, Integer> {

    /**
     * 根据设备名称查找终端
     */
    Optional<Terminal> findByDeviceName(String deviceName);

    /**
     * 检查设备名称是否存在
     */
    boolean existsByDeviceName(String deviceName);

    /**
     * 根据账号名称查找终端
     */
    Optional<Terminal> findByAccountName(String accountName);

    /**
     * 根据终端组ID查找终端列表
     */
    @Query("SELECT t FROM Terminal t WHERE t.terminalGroup.id = :groupId")
    List<Terminal> findByTerminalGroupId(@Param("groupId") Long groupId);

    /**
     * 根据状态查找终端
     */
    List<Terminal> findByStatus(TerminalStatus status);

    /**
     * 查找在线终端（最后心跳在指定时间之后）
     */
    @Query("SELECT t FROM Terminal t WHERE t.lastHeartbeat > :time")
    List<Terminal> findOnlineTerminals(@Param("time") LocalDateTime time);

    /**
     * 查找离线终端（最后心跳在指定时间之前或为空）
     */
    @Query("SELECT t FROM Terminal t WHERE t.lastHeartbeat < :time OR t.lastHeartbeat IS NULL")
    List<Terminal> findOfflineTerminals(@Param("time") LocalDateTime time);

    /**
     * 根据设备名称模糊查询
     */
    List<Terminal> findByDeviceNameContainingIgnoreCase(String deviceName);

    /**
     * 根据当前节目查找终端
     */
    List<Terminal> findByProgram(String program);

    /**
     * 根据GPS坐标范围查找终端
     */
    @Query("SELECT t FROM Terminal t WHERE t.lat BETWEEN :minLat AND :maxLat AND t.lng BETWEEN :minLng AND :maxLng")
    List<Terminal> findByGpsRange(@Param("minLat") Float minLat, @Param("maxLat") Float maxLat,
                                   @Param("minLng") Float minLng, @Param("maxLng") Float maxLng);

    /**
     * 统计指定状态的终端数量
     */
    long countByStatus(TerminalStatus status);

    /**
     * 统计指定组的终端数量
     */
    @Query("SELECT COUNT(t) FROM Terminal t WHERE t.terminalGroup.id = :groupId")
    long countByTerminalGroupId(@Param("groupId") Long groupId);

    /**
     * 查找最近注册的终端
     */
    @Query("SELECT t FROM Terminal t ORDER BY t.createdAt DESC")
    List<Terminal> findRecentlyRegistered();

    /**
     * 查找最近活跃的终端
     */
    @Query("SELECT t FROM Terminal t WHERE t.lastHeartbeat IS NOT NULL ORDER BY t.lastHeartbeat DESC")
    List<Terminal> findRecentlyActive();

    /**
     * 根据设备名称或账号名称查找
     */
    @Query("SELECT t FROM Terminal t WHERE t.deviceName = :name OR t.accountName = :name")
    Optional<Terminal> findByDeviceNameOrAccountName(@Param("name") String name);
}

