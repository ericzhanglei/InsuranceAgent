package com.insurance.parsing.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 文档解析服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentParserService {

    /**
     * 解析PDF文档
     */
    public Map<String, Object> parsePDF(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        PDDocument document = null;
        try {
            InputStream inputStream = file.getInputStream();
            // PDFBox 3.0.0+ 使用 Loader.loadPDF() 替代 PDDocument.load()
            document = Loader.loadPDF(inputStream.readAllBytes());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            int pageCount = document.getNumberOfPages();
            document.close();

            result.put("success", true);
            result.put("text", text);
            result.put("pages", pageCount);
            result.put("format", "PDF");
            
            log.info("PDF解析成功，页数: {}", pageCount);
        } catch (Exception e) {
            log.error("PDF解析失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.error("关闭PDF文档失败", e);
                }
            }
        }
        return result;
    }

    /**
     * 解析Word文档
     */
    public Map<String, Object> parseWord(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        XWPFDocument document = null;
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            document = new XWPFDocument(inputStream);
            
            StringBuilder text = new StringBuilder();
            
            // 提取段落文本
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    text.append(paragraphText).append("\n");
                }
            }
            
            // 提取表格文本（如果有）
            try {
                document.getTables().forEach(table -> {
                    table.getRows().forEach(row -> {
                        row.getTableCells().forEach(cell -> {
                            String cellText = cell.getText();
                            if (cellText != null && !cellText.trim().isEmpty()) {
                                text.append(cellText).append(" ");
                            }
                        });
                        text.append("\n");
                    });
                });
            } catch (Exception e) {
                log.warn("提取表格文本时出错，继续处理: {}", e.getMessage());
            }

            String extractedText = text.toString().trim();
            
            if (extractedText.isEmpty()) {
                result.put("success", false);
                result.put("error", "文档内容为空或无法提取文本");
                log.warn("Word文档内容为空: {}", file.getOriginalFilename());
            } else {
                result.put("success", true);
                result.put("text", extractedText);
                result.put("format", "Word");
                log.info("Word解析成功，文本长度: {}", extractedText.length());
            }
        } catch (Exception e) {
            log.error("Word解析失败: {}", file.getOriginalFilename(), e);
            result.put("success", false);
            result.put("error", "Word文档解析失败: " + e.getMessage());
        } finally {
            // 确保资源正确关闭
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.error("关闭Word文档失败", e);
                }
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    log.error("关闭输入流失败", e);
                }
            }
        }
        return result;
    }

    /**
     * 根据文件类型自动选择解析方法（从字节数组）
     */
    public Map<String, Object> parseDocument(byte[] fileBytes, String fileName, String fileFormat) {
        String extension = fileFormat != null ? fileFormat.toLowerCase() : 
                          (fileName != null ? fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase() : "");
        
        return switch (extension) {
            case "pdf" -> parsePDF(fileBytes, fileName);
            case "doc", "docx" -> parseWord(fileBytes, fileName);
            default -> {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "不支持的文件格式: " + extension);
                yield error;
            }
        };
    }

    /**
     * 根据文件类型自动选择解析方法（从MultipartFile，保持向后兼容）
     */
    public Map<String, Object> parseDocument(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String extension = fileName != null ? fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase() : "";
        
        return switch (extension) {
            case "pdf" -> parsePDF(file);
            case "doc", "docx" -> parseWord(file);
            default -> {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("error", "不支持的文件格式: " + extension);
                yield error;
            }
        };
    }

    /**
     * 解析PDF文档（从字节数组）
     */
    public Map<String, Object> parsePDF(byte[] fileBytes, String fileName) {
        Map<String, Object> result = new HashMap<>();
        PDDocument document = null;
        try {
            document = Loader.loadPDF(fileBytes);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            int pageCount = document.getNumberOfPages();

            result.put("success", true);
            result.put("text", text);
            result.put("pages", pageCount);
            result.put("format", "PDF");
            
            log.info("PDF解析成功，页数: {}, 文件名: {}", pageCount, fileName);
        } catch (Exception e) {
            log.error("PDF解析失败: {}", fileName, e);
            result.put("success", false);
            result.put("error", "PDF文档解析失败: " + e.getMessage());
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.error("关闭PDF文档失败", e);
                }
            }
        }
        return result;
    }

    /**
     * 解析Word文档（从字节数组）
     */
    public Map<String, Object> parseWord(byte[] fileBytes, String fileName) {
        Map<String, Object> result = new HashMap<>();
        XWPFDocument document = null;
        java.io.ByteArrayInputStream inputStream = null;
        try {
            inputStream = new java.io.ByteArrayInputStream(fileBytes);
            document = new XWPFDocument(inputStream);
            
            StringBuilder text = new StringBuilder();
            
            // 提取段落文本
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    text.append(paragraphText).append("\n");
                }
            }
            
            // 提取表格文本（如果有）
            try {
                document.getTables().forEach(table -> {
                    table.getRows().forEach(row -> {
                        row.getTableCells().forEach(cell -> {
                            String cellText = cell.getText();
                            if (cellText != null && !cellText.trim().isEmpty()) {
                                text.append(cellText).append(" ");
                            }
                        });
                        text.append("\n");
                    });
                });
            } catch (Exception e) {
                log.warn("提取表格文本时出错，继续处理: {}", e.getMessage());
            }

            String extractedText = text.toString().trim();
            
            if (extractedText.isEmpty()) {
                result.put("success", false);
                result.put("error", "文档内容为空或无法提取文本");
                log.warn("Word文档内容为空: {}", fileName);
            } else {
                result.put("success", true);
                result.put("text", extractedText);
                result.put("format", "Word");
                log.info("Word解析成功，文本长度: {}, 文件名: {}", extractedText.length(), fileName);
            }
        } catch (Exception e) {
            log.error("Word解析失败: {}", fileName, e);
            result.put("success", false);
            result.put("error", "Word文档解析失败: " + e.getMessage());
        } finally {
            // 确保资源正确关闭
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.error("关闭Word文档失败", e);
                }
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    log.error("关闭输入流失败", e);
                }
            }
        }
        return result;
    }

    /**
     * 保存文件到临时目录
     */
    public String saveFile(MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename();
            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Path filePath = uploadPath.resolve(fileName != null ? fileName : "temp_" + System.currentTimeMillis());
            Files.write(filePath, file.getBytes());
            return filePath.toString();
        } catch (Exception e) {
            log.error("保存文件失败", e);
            throw new RuntimeException("保存文件失败", e);
        }
    }
}

