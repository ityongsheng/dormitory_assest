package com.dormitory.dto;

import com.dormitory.entity.User;

public class LoginResponseDTO {
    
    private String token;
    private String username;
    private String realName;
    private User.Role role;
    private String message;
    private boolean success;
    
    public LoginResponseDTO() {}
    
    public LoginResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public LoginResponseDTO(boolean success, String message, String token, String username, String realName, User.Role role) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.username = username;
        this.realName = realName;
        this.role = role;
    }
    
    public static LoginResponseDTO success(String token, User user) {
        return new LoginResponseDTO(true, "登录成功", token, user.getUsername(), user.getRealName(), user.getRole());
    }
    
    public static LoginResponseDTO failure(String message) {
        return new LoginResponseDTO(false, message);
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public User.Role getRole() {
        return role;
    }
    
    public void setRole(User.Role role) {
        this.role = role;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
}
