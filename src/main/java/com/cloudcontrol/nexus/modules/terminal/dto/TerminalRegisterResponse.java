package com.cloudcontrol.nexus.modules.terminal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 终端注册响应DTO
 *
 * @author CloudControl
 */
public class TerminalRegisterResponse {

    @JsonProperty("serialNo")
    private Integer serialNo;

    @JsonProperty("deviceName")
    private String deviceName;

    private String result;

    private String message;

    // 构造函数
    public TerminalRegisterResponse() {}

    public TerminalRegisterResponse(Integer serialNo, String deviceName) {
        this.serialNo = serialNo;
        this.deviceName = deviceName;
        this.result = "success";
        this.message = "终端注册成功";
    }

    // Getter和Setter
    public Integer getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(Integer serialNo) {
        this.serialNo = serialNo;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

