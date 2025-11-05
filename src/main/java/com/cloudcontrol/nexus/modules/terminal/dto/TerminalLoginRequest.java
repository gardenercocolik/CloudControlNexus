package com.cloudcontrol.nexus.modules.terminal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * 终端登录请求DTO
 *
 * @author CloudControl
 */
public class TerminalLoginRequest {

    @JsonProperty("name")
    @NotBlank(message = "终端账号不能为空")
    private String accountName;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String url;

    @JsonProperty("devicestatus")
    private String status;

    private boolean internet = true;

    // 构造函数
    public TerminalLoginRequest() {}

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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isInternet() {
        return internet;
    }

    public void setInternet(boolean internet) {
        this.internet = internet;
    }
}

