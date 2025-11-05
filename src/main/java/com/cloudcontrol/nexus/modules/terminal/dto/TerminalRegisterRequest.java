package com.cloudcontrol.nexus.modules.terminal.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * 终端注册请求DTO
 *
 * @author CloudControl
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TerminalRegisterRequest {

    @JsonProperty("name")
    @NotBlank(message = "终端账号不能为空")
    private String accountName;

    @NotBlank(message = "密码不能为空")
    private String password;

    @JsonProperty("deviceName")
    private String deviceName;

    @JsonProperty("devicestatus")
    private String status;

    private String url;

    private boolean internet = true;

    // 构造函数
    public TerminalRegisterRequest() {}

    // Getter和Setter
    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public boolean isInternet() {
        return internet;
    }

    public void setInternet(boolean internet) {
        this.internet = internet;
    }
}

