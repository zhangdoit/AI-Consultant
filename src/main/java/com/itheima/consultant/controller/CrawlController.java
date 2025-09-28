package com.itheima.consultant.controller;

import com.itheima.consultant.tools.WebCrawlerTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 爬虫控制器：提供手动触发爬虫的API接口
 */
@RestController
@RequestMapping("/crawl")
public class CrawlController {
    
    @Autowired
    private WebCrawlerTool webCrawlerTool;
    
    /**
     * 手动触发爬虫任务
     * @param urls 要爬取的URL列表
     * @return 操作结果
     */
    @PostMapping("/manual")
    public String manualCrawl(@RequestBody List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return "请提供要爬取的URL列表";
        }
        
        try {
            webCrawlerTool.crawlUrls(urls);
            return "爬取任务已启动，正在处理" + urls.size() + "个URL";
        } catch (Exception e) {
            return "爬取任务启动失败：" + e.getMessage();
        }
    }
}