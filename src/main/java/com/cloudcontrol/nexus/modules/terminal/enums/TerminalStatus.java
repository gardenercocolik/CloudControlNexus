package com.cloudcontrol.nexus.modules.terminal.enums;

/**
 * 终端状态枚举
 *
 * @author CloudControl
 */
public enum TerminalStatus {
    ONLINE("在线"),
    OFFLINE("离线"),
    SLEEP("睡眠中"),
    REBOOTING("重启中"),
    MAINTENANCE("维护中"),
    ERROR("错误"),
    UNKNOWN("未知");

    private final String description;

    TerminalStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据字符串获取枚举值
     */
    public static TerminalStatus fromString(String status) {
        if (status == null || status.isEmpty()) {
            return UNKNOWN;
        }
        try {
            return TerminalStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}

