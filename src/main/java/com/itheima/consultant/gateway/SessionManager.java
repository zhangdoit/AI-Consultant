package com.itheima.consultant.gateway;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {
    private final ConcurrentHashMap<String, String> sessionMap = new ConcurrentHashMap<>();

    /**
     * 获取或创建用户的会话ID，支持多会话隔离
     */
    public String getSessionId(String userId) {
        // 可扩展为支持多端/多会话，示例仅按用户隔离
        return sessionMap.computeIfAbsent(userId, k -> "session-" + k + "-" + System.currentTimeMillis());
    }

    /**
     * 清理指定用户的会话
     */
    public void clearSession(String userId) {
        sessionMap.remove(userId);
    }
}
