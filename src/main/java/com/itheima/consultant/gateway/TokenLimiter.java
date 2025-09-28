package com.itheima.consultant.gateway;

import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenLimiter {
    private final ConcurrentHashMap<String, Integer> tokenMap = new ConcurrentHashMap<>();
    private static final int TOKEN_LIMIT = 1000;

    public boolean allow(String sessionId, String message) {
        int used = tokenMap.getOrDefault(sessionId, 0);
        int cost = message.length(); // 可替换为实际Token统计
        if (used + cost > TOKEN_LIMIT)
            return false;
        tokenMap.put(sessionId, used + cost);
        return true;
    }
}
