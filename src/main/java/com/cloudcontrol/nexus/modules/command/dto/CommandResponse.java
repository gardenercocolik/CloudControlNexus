package com.cloudcontrol.nexus.modules.command.dto;

import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;

import java.time.LocalDateTime;

/**
 * 指令响应DTO
 *
 * @author CloudControl
 */
public class CommandResponse {

    private Long id;
    private Integer terminalId;
    private Integer cmdNum;
    private String cmdType;
    private CommandStatus status;
    private String method;
    private String requestUrl;
    private String requestBody;
    private String responseBody;
    private Integer responseCode;
    private LocalDateTime createdAt;
    private LocalDateTime executedAt;
    private Long userId;

    // 构造函数
    public CommandResponse() {}

    // Getter和Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getTerminalId() {
        return terminalId;
    }

    public void setTerminalId(Integer terminalId) {
        this.terminalId = terminalId;
    }

    public Integer getCmdNum() {
        return cmdNum;
    }

    public void setCmdNum(Integer cmdNum) {
        this.cmdNum = cmdNum;
    }

    public String getCmdType() {
        return cmdType;
    }

    public void setCmdType(String cmdType) {
        this.cmdType = cmdType;
    }

    public CommandStatus getStatus() {
        return status;
    }

    public void setStatus(CommandStatus status) {
        this.status = status;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }

    public Integer getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(Integer responseCode) {
        this.responseCode = responseCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}

