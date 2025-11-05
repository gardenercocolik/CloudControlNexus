package com.cloudcontrol.nexus.modules.user.dto;

/**
 * 用户登录响应DTO
 *
 * @author CloudControl
 */
public class UserLoginResponse {

    /**
     * 返回结果，固定为"success"
     */
    private String result;

    /**
     * JWT令牌
     */
    private String token;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 登录的用户对象信息
     */
    private UserInfo user;

    // 构造方法
    public UserLoginResponse() {}

    public UserLoginResponse(String result, String token, String refreshToken, UserInfo user) {
        this.result = result;
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    // Getter和Setter方法
    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    /**
     * 用户信息对象
     */
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String nickname;
        private String role;
        private Integer userStatus;
        private Integer termId;
        private Long assignedSize;

        public UserInfo() {}

        // Getter和Setter方法
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public Integer getUserStatus() {
            return userStatus;
        }

        public void setUserStatus(Integer userStatus) {
            this.userStatus = userStatus;
        }

        public Integer getTermId() {
            return termId;
        }

        public void setTermId(Integer termId) {
            this.termId = termId;
        }

        public Long getAssignedSize() {
            return assignedSize;
        }

        public void setAssignedSize(Long assignedSize) {
            this.assignedSize = assignedSize;
        }
    }
}

