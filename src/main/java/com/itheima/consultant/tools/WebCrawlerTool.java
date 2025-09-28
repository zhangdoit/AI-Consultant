package com.itheima.consultant.tools;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 多模态数据爬虫工具，支持定时/手动爬取招生考试院、高校官网数据。
 */
@Component
public class WebCrawlerTool {
  private static final Logger logger = LoggerFactory.getLogger(WebCrawlerTool.class);
  private final OkHttpClient client = new OkHttpClient();

  /**
   * 手动爬取指定URL列表
   */
  public void crawlUrls(List<String> urls) {
    for (String url : urls) {
      try {
        String content = fetchContent(url);
        // TODO: 解析并存储内容，可扩展为多模态处理
        logger.info("爬取成功: {} 内容长度: {}", url, content.length());
      } catch (Exception e) {
        logger.error("爬取失败: {}", url, e);
      }
    }
  }

  /**
   * 定时任务：每天凌晨自动爬取核心数据源
   */
  @Scheduled(cron = "0 0 1 * * ?")
  public void scheduledCrawl() {
    List<String> coreUrls = List.of(
        "https://jyt.henan.gov.cn/", // 示例：河南省考试院
        "https://zs.whu.edu.cn/" // 示例：武汉大学招生网
    // 可扩展更多核心数据源
    );
    crawlUrls(coreUrls);
  }

  /**
   * 获取网页内容
   */
  private String fetchContent(String url) throws IOException {
    Request request = new Request.Builder().url(url).build();
    try (Response response = client.newCall(request).execute()) {
      if (!response.isSuccessful())
        throw new IOException("请求失败: " + response);
      return response.body().string();
    }
  }
}