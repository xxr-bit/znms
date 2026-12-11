package com.zhimian.resume.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 从 PDF / DOCX 中抽取纯文本。
 * 扫描件（图片型 PDF）无法抽取，会返回空串，由业务层转手动填写。
 */
@Component
public class ResumeTextExtractor {

    public String extract(Path path, String fileType) {
        try {
            if ("pdf".equalsIgnoreCase(fileType)) {
                return extractPdf(path);
            }
            if ("docx".equalsIgnoreCase(fileType)) {
                return extractDocx(path);
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    private String extractPdf(Path path) throws Exception {
        try (PDDocument doc = PDDocument.load(path.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return normalize(stripper.getText(doc));
        }
    }

    private String extractDocx(Path path) throws Exception {
        try (InputStream in = Files.newInputStream(path);
             XWPFDocument doc = new XWPFDocument(in);
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            return normalize(extractor.getText());
        }
    }

    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\r\n", "\n").replace(' ', ' ').trim();
    }
}