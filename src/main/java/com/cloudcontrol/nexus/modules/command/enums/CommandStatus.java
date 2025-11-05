package com.cloudcontrol.nexus.modules.command.enums;

/**
 * 指令状态枚举
 * 用于跟踪指令的执行状态
 *
 * @author CloudControl
 */
public enum CommandStatus {
    PENDING("待执行"),
    EXECUTING("执行中"),
    SUCCESS("执行成功"),
    FAILED("执行失败"),
    CANCELLED("已取消");

    private final String description;

    CommandStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据字符串获取枚举值
     */
    public static CommandStatus fromString(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        try {
            return CommandStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

