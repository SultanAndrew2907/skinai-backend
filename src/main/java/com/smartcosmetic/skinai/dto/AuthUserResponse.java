package com.smartcosmetic.skinai.dto;

public class AuthUserResponse {
    private Long userId;
    private String fullName;
    private String message;

    public AuthUserResponse(Long userId, String fullName, String message) {
        this.userId = userId;
        this.fullName = fullName;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMessage() {
        return message;
    }
}
