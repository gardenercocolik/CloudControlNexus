package com.cloudcontrol.nexus.modules.terminal.dto;

import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;

/**
 * 终端指令执行结果上报请求DTO
 * 
 * @author CloudControl
 */
public class TerminalCommandReportRequest {

    /**
     * 指令ID
     */
    private Long commandId;

    /**
     * 终端序列号
     */
    private Integer terminalSerialNo;

    /**
     * 退出码（0表示成功，非0表示失败）
     */
    private Integer exitCode;

    /**
     * 标准输出
     */
    private String stdout;

    /**
     * 标准错误输出
     */
    private String stderr;

    /**
     * 终端当前状态（可选）
     */
    private TerminalStatus terminalStatus;

    /**
     * 终端电源状态（可选）
     */
    private Integer powerStatus;

    /**
     * 终端亮度（可选）
     */
    private Integer brightness;

    /**
     * 终端音量（可选）
     */
    private Integer volume;

    /**
     * 执行耗时（毫秒）
     */
    private Long durationMs;

    /**
     * 错误信息
     */
    private String errorMessage;

    // Getters and Setters
    public Long getCommandId() {
        return commandId;
    }

    public void setCommandId(Long commandId) {
        this.commandId = commandId;
    }

    public Integer getTerminalSerialNo() {
        return terminalSerialNo;
    }

    public void setTerminalSerialNo(Integer terminalSerialNo) {
        this.terminalSerialNo = terminalSerialNo;
    }

    public Integer getExitCode() {
        return exitCode;
    }

    public void setExitCode(Integer exitCode) {
        this.exitCode = exitCode;
    }

    public String getStdout() {
        return stdout;
    }

    public void setStdout(String stdout) {
        this.stdout = stdout;
    }

    public String getStderr() {
        return stderr;
    }

    public void setStderr(String stderr) {
        this.stderr = stderr;
    }

    public TerminalStatus getTerminalStatus() {
        return terminalStatus;
    }

    public void setTerminalStatus(TerminalStatus terminalStatus) {
        this.terminalStatus = terminalStatus;
    }

    public Integer getPowerStatus() {
        return powerStatus;
    }

    public void setPowerStatus(Integer powerStatus) {
        this.powerStatus = powerStatus;
    }

    public Integer getBrightness() {
        return brightness;
    }

    public void setBrightness(Integer brightness) {
        this.brightness = brightness;
    }

    public Integer getVolume() {
        return volume;
    }

    public void setVolume(Integer volume) {
        this.volume = volume;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

