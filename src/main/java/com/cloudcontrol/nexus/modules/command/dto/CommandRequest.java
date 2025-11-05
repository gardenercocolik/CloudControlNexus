package com.cloudcontrol.nexus.modules.command.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 指令创建请求DTO
 *
 * @author CloudControl
 */
public class CommandRequest {

    /**
     * 终端ID - 必填
     */
    @NotNull(message = "终端ID不能为空")
    private Integer terminalId;

    /**
     * 指令类型编号 - 必填
     */
    @NotNull(message = "指令类型不能为空")
    private Integer cmdNum;

    /**
     * 指令参数值（可选）
     * 不同指令类型需要不同的值
     */
    private Object value;

    // 构造函数
    public CommandRequest() {}

    public CommandRequest(Integer terminalId, Integer cmdNum) {
        this.terminalId = terminalId;
        this.cmdNum = cmdNum;
    }

    public CommandRequest(Integer terminalId, Integer cmdNum, Object value) {
        this.terminalId = terminalId;
        this.cmdNum = cmdNum;
        this.value = value;
    }

    // Getter和Setter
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

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }
}

