package com.itheima.consultant.tools;

import java.util.*;

/**
 * 向量化模型工具，支持多模型切换与分片策略。
 */
public class EmbeddingModel {
  public enum ModelType {
    OPENAI, ALI, ZHIPU, LOCAL
  }

  private ModelType currentModel = ModelType.OPENAI;
  private int chunkSize = 500;
  private int overlap = 100;

  public void setModel(ModelType type) {
    this.currentModel = type;
  }

  public void setChunkStrategy(int chunkSize, int overlap) {
    this.chunkSize = chunkSize;
    this.overlap = overlap;
  }

  /**
   * 向量化文本，分片处理
   */
  public List<float[]> embed(String text) {
    List<String> chunks = splitText(text, chunkSize, overlap);
    List<float[]> vectors = new ArrayList<>();
    for (String chunk : chunks) {
      vectors.add(embedding(chunk));
    }
    return vectors;
  }

  // 分片策略
  private List<String> splitText(String text, int chunkSize, int overlap) {
    List<String> chunks = new ArrayList<>();
    int len = text.length();
    for (int i = 0; i < len; i += chunkSize - overlap) {
      int end = Math.min(i + chunkSize, len);
      chunks.add(text.substring(i, end));
    }
    return chunks;
  }

  // 向量化（示例，实际应调用外部API）
  private float[] embedding(String chunk) {
    // TODO: 根据 currentModel 调用不同模型API
    // 示例：返回伪向量
    float[] vec = new float[8];
    Arrays.fill(vec, chunk.hashCode() % 100 / 100.0f);
    return vec;
  }
}
