package com.cloudcontrol.nexus.modules.command.enums;

/**
 * HTTP 方法枚举
 * 用于指定指令发送时使用的HTTP方法
 *
 * @author CloudControl
 */
public enum CommandMethod {
    GET("GET请求"),
    POST("POST请求"),
    PUT("PUT请求"),
    DELETE("DELETE请求");

    private final String description;

    CommandMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据字符串获取枚举值
     */
    public static CommandMethod fromString(String method) {
        if (method == null || method.isEmpty()) {
            return null;
        }
        try {
            return CommandMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

