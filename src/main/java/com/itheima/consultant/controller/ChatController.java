package com.itheima.consultant.controller;

import com.itheima.consultant.aiservice.ConsultantService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import java.io.File;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

@RestController
public class ChatController {
    // content目录路径，可根据实际部署调整
    private static final String CONTENT_DIR = "src/main/resources/content";
    @Autowired
    private ConsultantService consultantService;

    @RequestMapping(value = "/chat", produces = "text/html;charset=utf-8")
    public Flux<String> chat(String memoryId, String message) {
        // 1. 自动提取用户问题关键词（简单分词，可扩展）
        List<String> keywords = extractKeywords(message);
        StringBuilder knowledgeBuilder = new StringBuilder();
        try {
            Map<String, String> filteredMap = com.itheima.consultant.tools.FileKnowledgeExtractor
                    .extractKnowledgeByKeywords(new File(CONTENT_DIR).getAbsolutePath(), keywords);
            if (filteredMap.isEmpty()) {
                // 若无相关内容，降级为全量抽取
                Map<String, String> allMap = com.itheima.consultant.tools.FileKnowledgeExtractor
                        .extractAllKnowledge(new File(CONTENT_DIR).getAbsolutePath());
                for (Map.Entry<String, String> entry : allMap.entrySet()) {
                    knowledgeBuilder.append("\n---\n【知识来源：").append(entry.getKey()).append("】\n");
                    String content = entry.getValue();
                    if (content.length() > 2000) {
                        content = content.substring(0, 2000) + "...（内容已截断）";
                    }
                    knowledgeBuilder.append(content).append("\n");
                }
            } else {
                for (Map.Entry<String, String> entry : filteredMap.entrySet()) {
                    knowledgeBuilder.append("\n---\n【知识来源：").append(entry.getKey()).append("】\n");
                    String content = entry.getValue();
                    if (content.length() > 2000) {
                        content = content.substring(0, 2000) + "...（内容已截断）";
                    }
                    knowledgeBuilder.append(content).append("\n");
                }
            }
        } catch (Exception e) {
            knowledgeBuilder.append("[知识库解析异常] ").append(e.getMessage());
        }

        // 2. 拼接知识到用户问题
        String enhancedMessage = message + "\n\n【南京邮电大学知识库补充】\n" + knowledgeBuilder.toString();
        // 3. 发送给大模型
        Flux<String> result = consultantService.chat(memoryId, enhancedMessage);
        return result;
    }

    /**
     * 提取关键词方法示例实现
     */
    public List<String> extractKeywords(String text) {
        // 简单分词实现，可根据实际需求替换为更复杂的分词或NLP
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        // 以空格分词，去重
        return Arrays.stream(text.split("\\s+"))
                .distinct()
                .collect(Collectors.toList());
    }
}