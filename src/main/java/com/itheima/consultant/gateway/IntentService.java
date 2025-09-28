package com.itheima.consultant.gateway;

import org.springframework.stereotype.Service;

@Service
public class IntentService {
    /**
     * 意图识别：可集成大模型API或本地规则，支持多意图扩展
     */
    public String identifyIntent(String message) {
        // TODO: 可对接AI模型，如LangChain4j、OpenAI等
        if (message.contains("预约"))
            return "reservation";
        if (message.contains("分数"))
            return "score_query";
        if (message.contains("专业"))
            return "major_query";
        if (message.contains("院校"))
            return "school_query";
        if (message.contains("推荐"))
            return "recommend";
        // 可扩展更多意图
        return "general";
    }
}
