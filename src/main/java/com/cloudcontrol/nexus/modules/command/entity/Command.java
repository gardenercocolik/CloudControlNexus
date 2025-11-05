package com.cloudcontrol.nexus.modules.command.entity;

import com.cloudcontrol.nexus.modules.command.enums.CommandMethod;
import com.cloudcontrol.nexus.modules.command.enums.CommandStatus;
import com.cloudcontrol.nexus.modules.command.enums.CommandType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 指令实体类
 * 用于存储发送给终端的指令信息
 *
 * @author CloudControl
 */
@Entity
@Table(name = "commands")
public class Command {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Long id;

    /**
     * 终端ID（关联终端表）
     */
    @Column(name = "terminal_id", nullable = false)
    @JsonProperty("post")
    private Integer terminalId;

    /**
     * 指令类型编号
     */
    @Column(name = "cmd_num", nullable = false)
    private Integer cmdNum;

    /**
     * 指令类型名称
     */
    @Column(name = "cmd_type", length = 50)
    private String cmdType;

    /**
     * 指令状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private CommandStatus status = CommandStatus.PENDING;

    /**
     * HTTP方法
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 10)
    private CommandMethod method;

    /**
     * 请求URL
     */
    @Column(name = "request_url", length = 500)
    private String requestUrl;

    /**
     * 请求体内容
     */
    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    /**
     * 响应体内容
     */
    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    /**
     * HTTP响应码
     */
    @Column(name = "response_code")
    private Integer responseCode;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 执行时间
     */
    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    /**
     * 创建指令的用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 指令值（仅用于业务逻辑，不持久化）
     */
    @Transient
    private Optional<Object> value;

    // 构造函数
    public Command() {
        this.value = Optional.empty();
    }

    public Command(Integer terminalId, Integer cmdNum) {
        this.terminalId = terminalId;
        this.cmdNum = cmdNum;
        this.status = CommandStatus.PENDING;
        this.value = Optional.empty();
    }

    public Command(Integer terminalId, CommandType commandType) {
        this.terminalId = terminalId;
        this.cmdNum = commandType.getCmdNum();
        this.cmdType = commandType.getCmdType();
        this.status = CommandStatus.PENDING;
        this.value = Optional.empty();
    }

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

    public CommandMethod getMethod() {
        return method;
    }

    public void setMethod(CommandMethod method) {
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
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

    public Optional<Object> getValue() {
        return value;
    }

    public void setValue(Optional<Object> value) {
        this.value = value;
    }

    /**
     * 根据CommandType构建请求体
     */
    public String buildRequestBody() {
        if (cmdNum != null) {
            CommandType type = CommandType.fromCmdNum(cmdNum);
            return type.buildRaw(value);
        }
        return null;
    }

    /**
     * 标记为执行中
     */
    public void markAsExecuting() {
        this.status = CommandStatus.EXECUTING;
        this.executedAt = LocalDateTime.now();
    }

    /**
     * 标记为成功
     */
    public void markAsSuccess(String responseBody, Integer responseCode) {
        this.status = CommandStatus.SUCCESS;
        this.responseBody = responseBody;
        this.responseCode = responseCode;
    }

    /**
     * 标记为失败
     */
    public void markAsFailed(String errorMessage, Integer responseCode) {
        this.status = CommandStatus.FAILED;
        this.responseBody = errorMessage;
        this.responseCode = responseCode;
    }

    /**
     * 标记为取消
     */
    public void markAsCancelled() {
        this.status = CommandStatus.CANCELLED;
    }
}

