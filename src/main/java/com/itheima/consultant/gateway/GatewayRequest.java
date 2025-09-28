package com.itheima.consultant.gateway;

public class GatewayRequest {
    private String userId;
    private String message;

    // ...可扩展字段
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
