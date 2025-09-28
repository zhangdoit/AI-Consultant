package com.itheima.consultant.tools;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import java.io.*;
import java.util.*;
import java.nio.file.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/**
 * 文件知识抽取工具：支持PDF、Excel、TXT、PPT自动解析，生成结构化文本/Markdown，便于AI检索。
 */

public class FileKnowledgeExtractor {
  /**
   * 提取PDF文本内容
   */
  public static String extractPdfText(File file) throws IOException {
    try (PDDocument document = PDDocument.load(file)) {
      PDFTextStripper stripper = new PDFTextStripper();
      return stripper.getText(document);
    }
  }

  /**
   * 提取Excel表格内容为Markdown表格
   */
  public static String extractExcelTable(File file) throws IOException {
    StringBuilder sb = new StringBuilder();
    Workbook workbook;
    try (InputStream is = new FileInputStream(file)) {
      if (file.getName().endsWith(".xlsx")) {
        workbook = new XSSFWorkbook(is);
      } else {
        workbook = new HSSFWorkbook(is);
      }
      Sheet sheet = workbook.getSheetAt(0);
      Iterator<Row> rowIterator = sheet.iterator();
      List<String> headers = new ArrayList<>();
      boolean firstRow = true;
      while (rowIterator.hasNext()) {
        Row row = rowIterator.next();
        List<String> cells = new ArrayList<>();
        for (Cell cell : row) {
          cell.setCellType(CellType.STRING);
          cells.add(cell.getStringCellValue().trim());
        }
        if (firstRow) {
          headers.addAll(cells);
          sb.append("| ").append(String.join(" | ", cells)).append(" |\n");
          sb.append("| ");
          for (int i = 0; i < cells.size(); i++)
            sb.append("--- | ");
          sb.append("\n");
          firstRow = false;
        } else {
          sb.append("| ").append(String.join(" | ", cells)).append(" |\n");
        }
      }
    }
    return sb.toString();
  }

  /**
   * 提取TXT文本内容
   */
  public static String extractTxtText(File file) throws IOException {
    return new String(Files.readAllBytes(file.toPath()));
  }

  /**
   * 提取PPT文本内容
   */
  public static String extractPptText(File file) throws IOException {
    StringBuilder sb = new StringBuilder();
    try (FileInputStream fis = new FileInputStream(file);
        XMLSlideShow ppt = new XMLSlideShow(fis)) {
      for (XSLFSlide slide : ppt.getSlides()) {
        sb.append("[幻灯片] ").append(slide.getTitle()).append("\n");
        for (XSLFShape shape : slide.getShapes()) {
          if (shape instanceof XSLFTextShape) {
            sb.append(((XSLFTextShape) shape).getText()).append("\n");
          }
        }
        sb.append("\n");
      }
    }
    return sb.toString();
  }

  /**
   * 扫描目录下所有文件，按关键词筛选内容，返回 Map<文件名, 匹配内容>
   */
  public static Map<String, String> extractKnowledgeByKeywords(String contentDirPath, List<String> keywords)
      throws IOException {
    Map<String, String> result = new LinkedHashMap<>();
    Files.walk(Paths.get(contentDirPath)).forEach(path -> {
      File file = path.toFile();
      if (file.isFile()) {
        try {
          String name = file.getName().toLowerCase();
          String text = null;
          if (name.endsWith(".pdf")) {
            text = extractPdfText(file);
            String[] paragraphs = text.split("\r?\n\r?\n|");
            StringBuilder filtered = new StringBuilder();
            for (String para : paragraphs) {
              for (String kw : keywords) {
                if (para.contains(kw)) {
                  filtered.append(para.trim()).append("\n\n");
                  break;
                }
              }
            }
            if (filtered.length() > 0) {
              result.put(file.getName(), filtered.toString());
            }
          } else if (name.endsWith(".xls") || name.endsWith(".xlsx")) {
            text = extractExcelTable(file);
            String[] rows = text.split("\n");
            StringBuilder filtered = new StringBuilder();
            for (String row : rows) {
              for (String kw : keywords) {
                if (row.contains(kw)) {
                  filtered.append(row.trim()).append("\n");
                  break;
                }
              }
            }
            if (filtered.length() > 0) {
              result.put(file.getName(), filtered.toString());
            }
          } else if (name.endsWith(".txt")) {
            text = extractTxtText(file);
            String[] lines = text.split("\n");
            StringBuilder filtered = new StringBuilder();
            for (String line : lines) {
              for (String kw : keywords) {
                if (line.contains(kw)) {
                  filtered.append(line.trim()).append("\n");
                  break;
                }
              }
            }
            if (filtered.length() > 0) {
              result.put(file.getName(), filtered.toString());
            }
          } else if (name.endsWith(".pptx")) {
            text = extractPptText(file);
            String[] slides = text.split("\n\n");
            StringBuilder filtered = new StringBuilder();
            for (String slide : slides) {
              for (String kw : keywords) {
                if (slide.contains(kw)) {
                  filtered.append(slide.trim()).append("\n\n");
                  break;
                }
              }
            }
            if (filtered.length() > 0) {
              result.put(file.getName(), filtered.toString());
            }
          }
        } catch (Exception e) {
          result.put(file.getName(), "[解析失败] " + e.getMessage());
        }
      }
    });
    return result;
  }

  /**
   * 扫描目录下所有文件，提取全部内容，返回 Map<文件名, 内容>
   */
  public static Map<String, String> extractAllKnowledge(String contentDirPath) throws IOException {
    Map<String, String> result = new LinkedHashMap<>();
    Files.walk(Paths.get(contentDirPath)).forEach(path -> {
      File file = path.toFile();
      if (file.isFile()) {
        try {
          String name = file.getName().toLowerCase();
          if (name.endsWith(".pdf")) {
            result.put(file.getName(), extractPdfText(file));
          } else if (name.endsWith(".xls") || name.endsWith(".xlsx")) {
            result.put(file.getName(), extractExcelTable(file));
          } else if (name.endsWith(".txt")) {
            result.put(file.getName(), extractTxtText(file));
          } else if (name.endsWith(".pptx")) {
            result.put(file.getName(), extractPptText(file));
          }
        } catch (Exception e) {
          result.put(file.getName(), "[解析失败] " + e.getMessage());
        }
      }
    });
    return result;
  }

  /**
   * 提取单个文件的内容，根据文件类型自动选择对应解析方式
   * 
   * @param file
   *             要提取内容的文件
   * 
   * @return
   *         文件内容字符串，解析失败时返回错误信息
   */
  public String extractSingleFile(File file) {
    if (!file.exists()) {
      return "[错误] 文件不存在: " + file.getAbsolutePath();
    }

    if (!file.isFile()) {
      return "[错误] 不是有效的文件: " + file.getAbsolutePath();
    }

    String fileName = file.getName().toLowerCase();
    try {
      if (fileName.endsWith(".pdf")) {
        return extractPdfText(file);
      } else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
        return extractExcelTable(file);
      } else if (fileName.endsWith(".txt")) {
        return extractTxtText(file);
      } else if (fileName.endsWith(".pptx")) {
        return extractPptText(file);
      } else {
        return "[错误] 不支持的文件类型: " + fileName;
      }
    } catch (IOException e) {
      return "[解析失败] " + e.getMessage() + " (文件: " + fileName + ")";
    }
  }
}
