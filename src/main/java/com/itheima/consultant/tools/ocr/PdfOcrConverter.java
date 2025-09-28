package com.itheima.consultant.tools.ocr;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * PDF OCR 转换工具：将图片型 PDF 批量转换为 txt 文本文件（需本地安装 Tesseract OCR）
 */
public class PdfOcrConverter {
    /**
     * 将单个 PDF 文件转换为 txt
     * 
     * @param pdfFile      PDF 文件
     * @param txtFile      输出 txt 文件
     * @param tessDataPath Tesseract 训练数据路径（如 "tessdata" 文件夹）
     */
    public static void convertPdfToTxt(File pdfFile, File txtFile, String tessDataPath)
            throws IOException, TesseractException {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataPath);
        tesseract.setLanguage("chi_sim"); // 简体中文
        StringBuilder sb = new StringBuilder();
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            for (int page = 0; page < pageCount; ++page) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
                String result = tesseract.doOCR(image);
                sb.append(result).append("\n\n");
            }
        }
        org.apache.commons.io.FileUtils.writeStringToFile(txtFile, sb.toString(), "UTF-8");
    }
}
