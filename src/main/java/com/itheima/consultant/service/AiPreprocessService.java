package com.itheima.consultant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.itheima.consultant.aiservice.ConsultantService;
import java.util.*;

/**
 * AI数据预处理服务：集成大模型API，实现结构化转换、冗余清洗、语义校验，输出标准化JSON或实体类。
 */
@Service
public class AiPreprocessService {
  /**
   * 对原始文本进行结构化转换、冗余清洗、语义校验
   * 
   * @param rawText 原始文本
   * @return 结构化后的关键信息（示例JSON字符串）
   */
  @Autowired
  private ConsultantService consultantService;

  /**
   * 调用大模型 API，对原始文本进行结构化抽取和语义处理
   * 
   * @param rawText 原始文本
   * @return 结构化后的关键信息（JSON字符串）
   */
  public String preprocess(String rawText) {
    // 构造提示词，要求模型输出标准JSON
    String prompt = "请从以下招生文本中抽取关键信息，输出JSON格式，包括院校代码、专业名称、录取分数等字段：\n" + rawText;
    String modelResult = consultantService.chat(null, prompt).blockFirst();
    // 可进一步校验JSON格式或解析为实体类
    return modelResult;
  }

  // ...如需进一步处理模型输出，可在此补充JSON解析和实体类转换逻辑...
}
