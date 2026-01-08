package com.insurance.clausegeneration.service;

import com.insurance.clausegeneration.entity.GeneratedClause;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentExportService {
    
    private final ObjectMapper objectMapper;
    
    @Value("${export.pdf.font-path:fonts/simhei.ttf}")
    private String fontPath;
    
    // 备用字体路径列表
    private static final String[] FONT_PATHS = {
        "fonts/simhei.ttf",
        "fonts/simsun.ttc",
        "fonts/msyh.ttc"
    };
    
    /**
     * 导出Word格式
     */
    public byte[] exportToWord(GeneratedClause clause) {
        try {
            XWPFDocument document = new XWPFDocument();
            
            // 添加标题
            XWPFParagraph titlePara = document.createParagraph();
            titlePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titlePara.createRun();
            titleRun.setText(clause.getProductName() + "条款");
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            
            // 添加产品信息
            addProductInfo(document, clause);
            
            // 添加条款内容
            addClauseContent(document, clause.getClauseContent());
            
            // 添加利益演示表
            if (clause.getBenefitDemo() != null && !clause.getBenefitDemo().isEmpty()) {
                addBenefitDemo(document, clause);
            }
            
            // 添加风险提示
            if (clause.getRiskPrompt() != null && !clause.getRiskPrompt().isEmpty()) {
                addRiskPrompt(document, clause.getRiskPrompt());
            }
            
            // 添加风险告知问卷
            if (clause.getRiskQuestionnaire() != null && !clause.getRiskQuestionnaire().isEmpty()) {
                addRiskQuestionnaire(document, clause.getRiskQuestionnaire());
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            document.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("导出Word失败", e);
            throw new RuntimeException("导出Word失败: " + e.getMessage(), e);
        }
    }
    
    // PDF页面常量 - A4标准尺寸 (595.28 x 841.89 points)
    // 1 point = 1/72 inch = 0.3528mm
    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();   // 595.28pt = 210mm
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight(); // 841.89pt = 297mm
    
    // 页边距设置（符合保险条款标准：左右2.5cm，上下2cm）
    private static final float MARGIN_LEFT = 71;      // 2.5cm = 71pt
    private static final float MARGIN_RIGHT = 71;     // 2.5cm = 71pt
    private static final float MARGIN_TOP = 85;        // 3cm = 85pt（包含页眉空间）
    private static final float MARGIN_BOTTOM = 57;     // 2cm = 57pt（包含页脚空间）
    private static final float HEADER_HEIGHT = 25;     // 页眉高度
    private static final float FOOTER_HEIGHT = 25;     // 页脚高度
    private static final float CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT; // 453.28pt
    
    // 字体大小（符合保险条款标准）
    private static final float TITLE_FONT_SIZE = 20;      // 主标题（20pt）
    private static final float HEADING1_FONT_SIZE = 14;   // 一级标题（第一条、第二条，14pt）
    private static final float HEADING2_FONT_SIZE = 13;    // 二级标题（一、二、，13pt）
    private static final float HEADING3_FONT_SIZE = 12;    // 三级标题（（一）、（二），12pt）
    private static final float BODY_FONT_SIZE = 11;       // 正文（11pt，符合标准）
    private static final float SMALL_FONT_SIZE = 9;       // 小字（页眉页脚，9pt）
    
    // 行距（符合保险条款标准：1.5倍行距）
    private static final float LINE_HEIGHT_BODY = 16.5f;   // 11pt * 1.5 = 16.5pt
    private static final float LINE_HEIGHT_HEADING1 = 21f; // 14pt * 1.5 = 21pt
    private static final float LINE_HEIGHT_HEADING2 = 19.5f; // 13pt * 1.5 = 19.5pt
    private static final float LINE_HEIGHT_HEADING3 = 18f; // 12pt * 1.5 = 18pt
    private static final float PARAGRAPH_SPACING = 8;     // 段落间距（8pt）
    private static final float SECTION_SPACING = 12;      // 章节间距（12pt）
    
    // 字体路径
    private static final String FONT_SIMHEI = "fonts/simhei.ttf";  // 黑体 - 标题
    private static final String FONT_SIMSUN = "fonts/simsun.ttc";  // 宋体 - 正文
    
    /**
     * PDF页面状态管理类（优化版）
     */
    private static class PdfPageState {
        PDDocument document;
        PDPage currentPage;
        PDPageContentStream contentStream;
        float currentY;
        PDType0Font titleFont;      // 黑体 - 标题
        PDType0Font bodyFont;        // 宋体 - 正文
        int pageNumber = 0;
        String productName;
        
        PdfPageState(PDDocument document, PDType0Font titleFont, PDType0Font bodyFont, String productName) throws IOException {
            this.document = document;
            this.titleFont = titleFont;
            this.bodyFont = bodyFont;
            this.productName = productName;
            // 初始Y坐标：从页面顶部减去页眉高度
            this.currentY = PAGE_HEIGHT - MARGIN_TOP;
            newPage();
        }
        
        void newPage() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
            currentPage = new PDPage(PDRectangle.A4);
            document.addPage(currentPage);
            contentStream = new PDPageContentStream(document, currentPage);
            pageNumber++;
            
            // 绘制页眉
            drawHeader();
            
            // 绘制页脚
            drawFooter();
            
            // 重置Y坐标：从页面顶部减去页眉高度
            currentY = PAGE_HEIGHT - MARGIN_TOP;
        }
        
        void drawHeader() throws IOException {
            // 页眉：产品名称（小字，右对齐）
            if (productName != null && !productName.isEmpty()) {
                try {
                    String cleanName = cleanTextForDisplay(productName);
                    // 限制产品名称长度，避免过长
                    if (cleanName.length() > 30) {
                        cleanName = cleanName.substring(0, 27) + "...";
                    }
                    contentStream.beginText();
                    contentStream.setFont(bodyFont, SMALL_FONT_SIZE);
                    // 估算文本宽度（中文字符宽度约为字体大小的0.6倍）
                    float textWidth = cleanName.length() * SMALL_FONT_SIZE * 0.6f;
                    // 页眉位置：页面顶部 - 页眉高度
                    float headerY = PAGE_HEIGHT - HEADER_HEIGHT;
                    contentStream.newLineAtOffset(PAGE_WIDTH - MARGIN_RIGHT - textWidth, headerY);
                    contentStream.showText(cleanName);
                    contentStream.endText();
                } catch (Exception e) {
                    log.warn("绘制页眉失败", e);
                    try {
                        if (contentStream != null) {
                            contentStream.endText();
                        }
                    } catch (Exception ex) {
                        // 忽略
                    }
                }
            }
        }
        
        void drawFooter() throws IOException {
            // 页脚：页码（居中）
            try {
                String pageText = "第 " + pageNumber + " 页";
                String cleanText = cleanTextForDisplay(pageText);
                contentStream.beginText();
                contentStream.setFont(bodyFont, SMALL_FONT_SIZE);
                // 估算文本宽度
                float textWidth = cleanText.length() * SMALL_FONT_SIZE * 0.6f;
                // 页脚位置：页面底部 + 页脚高度
                float footerY = FOOTER_HEIGHT;
                contentStream.newLineAtOffset((PAGE_WIDTH - textWidth) / 2, footerY);
                contentStream.showText(cleanText);
                contentStream.endText();
            } catch (Exception e) {
                log.warn("绘制页脚失败", e);
                try {
                    if (contentStream != null) {
                        contentStream.endText();
                    }
                } catch (Exception ex) {
                    // 忽略
                }
            }
        }
        
        /**
         * 清理文本用于显示（移除不可显示字符）
         */
        private String cleanTextForDisplay(String text) {
            if (text == null) {
                return "";
            }
            // 移除控制字符（包括换行符、回车符等）
            return text.replaceAll("[\\x00-\\x1F]", "").trim();
        }
        
        void checkNewPage(float requiredHeight) throws IOException {
            // 检查是否需要换页（留出安全边距）
            // 最小Y坐标 = 页脚高度 + 安全边距（10pt）
            float minY = MARGIN_BOTTOM + FOOTER_HEIGHT + 10;
            if (currentY - requiredHeight < minY) {
                newPage();
            }
        }
        
        void close() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
        }
    }
    
    /**
     * 导出PDF格式（优化版，符合保险条款标准格式）
     */
    public byte[] exportToPdf(GeneratedClause clause) {
        PDDocument document = null;
        PdfPageState state = null;
        try {
            document = new PDDocument();
            
            // 加载中文字体（标题用黑体，正文用宋体）
            PDType0Font titleFont = loadFont(document, FONT_SIMHEI);
            PDType0Font bodyFont = loadFont(document, FONT_SIMSUN);
            
            if (titleFont == null || bodyFont == null) {
                // 降级：如果加载失败，尝试使用备用字体
                PDType0Font fallbackFont = loadChineseFont(document);
                if (fallbackFont == null) {
                    throw new IOException("无法加载中文字体，请检查字体文件是否存在。已尝试的路径：" + String.join(", ", FONT_PATHS));
                }
                titleFont = fallbackFont;
                bodyFont = fallbackFont;
            }
            
            String productName = clause.getProductName() != null ? clause.getProductName() : "保险产品";
            state = new PdfPageState(document, titleFont, bodyFont, productName);
            
            try {
                // 1. 添加主标题（居中，大号黑体）
                addMainTitle(state, productName + "条款");
                
                // 2. 添加重要提示框
                addImportantNotice(state);
                
                // 3. 添加产品信息
                addProductInfoToPdf(state, clause);
                
                // 4. 添加条款内容（智能解析条款结构）
                if (clause.getClauseContent() != null && !clause.getClauseContent().isEmpty()) {
                    addClauseContentToPdf(state, clause.getClauseContent());
                }
                
                // 5. 添加利益演示表
                if (clause.getBenefitDemo() != null && !clause.getBenefitDemo().isEmpty()) {
                    addBenefitDemoToPdf(state, clause);
                }
                
                // 6. 添加风险提示
                if (clause.getRiskPrompt() != null && !clause.getRiskPrompt().isEmpty()) {
                    addRiskPromptToPdf(state, clause.getRiskPrompt());
                }
                
                // 7. 添加风险告知问卷
                if (clause.getRiskQuestionnaire() != null && !clause.getRiskQuestionnaire().isEmpty()) {
                    addRiskQuestionnaireToPdf(state, clause);
                }
                
            } finally {
                if (state != null) {
                    state.close();
                }
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            document.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("导出PDF失败", e);
            if (state != null) {
                try {
                    state.close();
                } catch (IOException ex) {
                    log.error("关闭PDF状态失败", ex);
                }
            }
            if (document != null) {
                try {
                    document.close();
                } catch (IOException ex) {
                    log.error("关闭PDF文档失败", ex);
                }
            }
            throw new RuntimeException("导出PDF失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 添加主标题（居中，大号黑体）
     */
    private void addMainTitle(PdfPageState state, String title) throws IOException {
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        title = cleanText(title);
        float requiredHeight = TITLE_FONT_SIZE + SECTION_SPACING * 2;
        state.checkNewPage(requiredHeight);
        
        // 估算文本宽度以居中显示（中文字符宽度约为字体大小的0.6倍）
        float textWidth = title.length() * TITLE_FONT_SIZE * 0.6f;
        float xPosition = (PAGE_WIDTH - textWidth) / 2;
        
        state.contentStream.beginText();
        state.contentStream.setFont(state.titleFont, TITLE_FONT_SIZE);
        state.contentStream.newLineAtOffset(xPosition, state.currentY);
        state.contentStream.showText(title);
        state.contentStream.endText();
        state.currentY -= TITLE_FONT_SIZE + SECTION_SPACING * 2;
    }
    
    /**
     * 添加重要提示框（优化版，确保在页面框内，文字正确显示）
     */
    private void addImportantNotice(PdfPageState state) throws IOException {
        // 提示框内边距
        float boxPadding = 12; // 内边距
        // 计算文本可用宽度（减去左右内边距）
        float textWidth = CONTENT_WIDTH - boxPadding * 2;
        
        // 准备提示文字
        String notice1 = "本保险合同由保险条款、保险单或其他保险凭证、投保单、与本合同有关的投保文件、合法有效的声明、批注";
        String notice2 = "等构成。凡涉及本合同的约定，均应采用书面形式。";
        String notice3 = "本产品为分红保险，其红利分配是不确定的。保单红利可能为零。";
        String notice4 = "请您仔细阅读保险条款，特别是以粗体字标注的\"责任免除\"部分。";
        
        // 计算每行文本的实际行数（考虑自动换行）
        List<String> lines1 = wrapText(notice1, textWidth, state.bodyFont, BODY_FONT_SIZE);
        List<String> lines2 = wrapText(notice2, textWidth, state.bodyFont, BODY_FONT_SIZE);
        List<String> lines3 = wrapText(notice3, textWidth, state.bodyFont, BODY_FONT_SIZE);
        List<String> lines4 = wrapText(notice4, textWidth, state.bodyFont, BODY_FONT_SIZE);
        
        // 计算提示框实际高度
        int totalLines = lines1.size() + lines2.size() + lines3.size() + lines4.size();
        float boxHeight = totalLines * LINE_HEIGHT_BODY + boxPadding * 2;
        float requiredHeight = boxHeight + SECTION_SPACING;
        
        state.checkNewPage(requiredHeight);
        
        // 计算提示框位置
        float boxY = state.currentY;
        float boxBottom = boxY - boxHeight;
        
        // 确保提示框在页面范围内
        if (boxBottom < MARGIN_BOTTOM + FOOTER_HEIGHT + 10) {
            state.newPage();
            boxY = state.currentY;
            boxBottom = boxY - boxHeight;
        }
        
        // 绘制提示框背景（浅灰色）
        state.contentStream.setNonStrokingColor(0.96f, 0.96f, 0.96f);
        state.contentStream.addRect(MARGIN_LEFT, boxBottom, CONTENT_WIDTH, boxHeight);
        state.contentStream.fill();
        
        // 绘制边框（深灰色）
        state.contentStream.setStrokingColor(0.6f, 0.6f, 0.6f);
        state.contentStream.setLineWidth(0.8f);
        state.contentStream.addRect(MARGIN_LEFT, boxBottom, CONTENT_WIDTH, boxHeight);
        state.contentStream.stroke();
        
        // 添加提示文字（使用正确的宽度）
        float textX = MARGIN_LEFT + boxPadding;
        float textY = boxY - boxPadding - BODY_FONT_SIZE;
        
        // 添加第一段文字
        for (String line : lines1) {
            state.contentStream.beginText();
            state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
            state.contentStream.newLineAtOffset(textX, textY);
            state.contentStream.showText(cleanText(line));
            state.contentStream.endText();
            textY -= LINE_HEIGHT_BODY;
        }
        
        // 添加第二段文字
        for (String line : lines2) {
            state.contentStream.beginText();
            state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
            state.contentStream.newLineAtOffset(textX, textY);
            state.contentStream.showText(cleanText(line));
            state.contentStream.endText();
            textY -= LINE_HEIGHT_BODY;
        }
        
        // 添加第三段文字
        for (String line : lines3) {
            state.contentStream.beginText();
            state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
            state.contentStream.newLineAtOffset(textX, textY);
            state.contentStream.showText(cleanText(line));
            state.contentStream.endText();
            textY -= LINE_HEIGHT_BODY;
        }
        
        // 添加第四段文字
        for (String line : lines4) {
            state.contentStream.beginText();
            state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
            state.contentStream.newLineAtOffset(textX, textY);
            state.contentStream.showText(cleanText(line));
            state.contentStream.endText();
            textY -= LINE_HEIGHT_BODY;
        }
        
        // 更新当前Y坐标
        state.currentY = boxBottom - SECTION_SPACING;
    }
    
    /**
     * 添加文本行（支持自定义位置和字体，已废弃，使用直接绘制方式）
     * 注意：此方法在重要提示框中不再使用，改为直接绘制
     */
    @Deprecated
    private void addTextLine(PdfPageState state, String text, float x, float y, float fontSize, boolean useBodyFont) throws IOException {
        PDType0Font font = useBodyFont ? state.bodyFont : state.titleFont;
        // 使用可用宽度（从x位置到右边缘）
        float availableWidth = PAGE_WIDTH - MARGIN_RIGHT - x;
        List<String> lines = wrapText(text, availableWidth, font, fontSize);
        
        for (String line : lines) {
            state.contentStream.beginText();
            state.contentStream.setFont(font, fontSize);
            state.contentStream.newLineAtOffset(x, y);
            state.contentStream.showText(cleanText(line));
            state.contentStream.endText();
            y -= fontSize + 4;
        }
    }
    
    /**
     * 添加产品信息到PDF（优化格式）
     */
    private void addProductInfoToPdf(PdfPageState state, GeneratedClause clause) throws IOException {
        addHeading2(state, "产品信息");
        
        state.currentY -= 8;
        
        if (clause.getProductName() != null && !clause.getProductName().isEmpty()) {
            addFormattedTextLine(state, "产品名称：" + clause.getProductName());
        }
        
        if (clause.getProductCode() != null && !clause.getProductCode().isEmpty()) {
            addFormattedTextLine(state, "产品代码：" + clause.getProductCode());
        }
        
        if (clause.getInsuranceCompany() != null && !clause.getInsuranceCompany().isEmpty()) {
            addFormattedTextLine(state, "保险公司：" + clause.getInsuranceCompany());
        }
        
        state.currentY -= PARAGRAPH_SPACING;
    }
    
    /**
     * 添加格式化的文本行（自动换行，无首行缩进，确保不超出右边缘）
     */
    private void addFormattedTextLine(PdfPageState state, String text) throws IOException {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        // 清理文本
        text = cleanText(text);
        
        // 使用内容宽度，确保不超出右边缘
        List<String> lines = wrapText(text, CONTENT_WIDTH, state.bodyFont, BODY_FONT_SIZE);
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                state.currentY -= LINE_HEIGHT_BODY / 2;
                continue;
            }
            
            // 检查是否需要换页
            state.checkNewPage(LINE_HEIGHT_BODY);
            
            // 再次清理
            line = cleanText(line);
            
            // 验证文本宽度，确保不超出
            float textWidth = line.length() * BODY_FONT_SIZE * 0.6f;
            int maxChars = (int) (CONTENT_WIDTH / (BODY_FONT_SIZE * 0.6f));
            if (textWidth > CONTENT_WIDTH) {
                // 如果文本仍然超出，强制截断
                if (line.length() > maxChars) {
                    line = line.substring(0, maxChars - 3) + "...";
                }
            }
            
            try {
                state.contentStream.beginText();
                state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
                state.contentStream.newLineAtOffset(MARGIN_LEFT, state.currentY);
                state.contentStream.showText(line);
                state.contentStream.endText();
            } catch (Exception e) {
                // 如果失败，确保关闭文本流
                try {
                    if (state.contentStream != null) {
                        state.contentStream.endText();
                    }
                } catch (Exception ex) {
                    // 忽略
                }
                // 使用更严格的清理后重试
                line = line.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
                if (line.length() > maxChars) {
                    line = line.substring(0, maxChars - 3) + "...";
                }
                state.contentStream.beginText();
                state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
                state.contentStream.newLineAtOffset(MARGIN_LEFT, state.currentY);
                state.contentStream.showText(line);
                state.contentStream.endText();
            }
            state.currentY -= LINE_HEIGHT_BODY;
        }
    }
    
    /**
     * 智能解析并添加条款内容（识别条款结构）
     */
    private void addClauseContentToPdf(PdfPageState state, String content) throws IOException {
        // 按段落分割
        String[] paragraphs = content.split("\n\n+");
        
        for (String paragraph : paragraphs) {
            if (paragraph.trim().isEmpty()) {
                continue;
            }
            
            paragraph = paragraph.trim();
            
            // 识别条款编号（第一条、第二条等）
            if (isClauseNumber(paragraph)) {
                addHeading1(state, paragraph);
                state.currentY -= 8;
            }
            // 识别二级标题（如"一、"、"二、"等）
            else if (isSubHeading(paragraph)) {
                addHeading2(state, paragraph);
                state.currentY -= 6;
            }
            // 识别三级标题（如"（一）"、"（二）"等）
            else if (isSubSubHeading(paragraph)) {
                addHeading3(state, paragraph);
                state.currentY -= 4;
            }
            // 普通段落
            else {
                addParagraph(state, paragraph);
            }
        }
        
        state.currentY -= PARAGRAPH_SPACING;
    }
    
    /**
     * 判断是否为条款编号（第一条、第二条等）
     */
    private boolean isClauseNumber(String text) {
        return Pattern.matches("^第[一二三四五六七八九十]+条.*", text) || 
               Pattern.matches("^第\\d+条.*", text);
    }
    
    /**
     * 判断是否为二级标题（一、二、等）
     */
    private boolean isSubHeading(String text) {
        return Pattern.matches("^[一二三四五六七八九十]+[、．].*", text) ||
               Pattern.matches("^\\d+[、．].*", text);
    }
    
    /**
     * 判断是否为三级标题（（一）、（二）等）
     */
    private boolean isSubSubHeading(String text) {
        return Pattern.matches("^[（(][一二三四五六七八九十]+[）)].*", text) ||
               Pattern.matches("^[（(]\\d+[）)].*", text);
    }
    
    /**
     * 添加一级标题（第一条、第二条等，黑体）
     */
    private void addHeading1(PdfPageState state, String heading) throws IOException {
        if (heading == null || heading.trim().isEmpty()) {
            return;
        }
        heading = cleanText(heading);
        float requiredHeight = LINE_HEIGHT_HEADING1 + PARAGRAPH_SPACING;
        state.checkNewPage(requiredHeight);
        
        state.contentStream.beginText();
        state.contentStream.setFont(state.titleFont, HEADING1_FONT_SIZE);
        state.contentStream.newLineAtOffset(MARGIN_LEFT, state.currentY);
        state.contentStream.showText(heading);
        state.contentStream.endText();
        state.currentY -= LINE_HEIGHT_HEADING1 + PARAGRAPH_SPACING;
    }
    
    /**
     * 添加二级标题（一、二、等，黑体）
     */
    private void addHeading2(PdfPageState state, String heading) throws IOException {
        if (heading == null || heading.trim().isEmpty()) {
            return;
        }
        heading = cleanText(heading);
        float requiredHeight = LINE_HEIGHT_HEADING2 + PARAGRAPH_SPACING;
        state.checkNewPage(requiredHeight);
        
        state.contentStream.beginText();
        state.contentStream.setFont(state.titleFont, HEADING2_FONT_SIZE);
        state.contentStream.newLineAtOffset(MARGIN_LEFT, state.currentY);
        state.contentStream.showText(heading);
        state.contentStream.endText();
        state.currentY -= LINE_HEIGHT_HEADING2 + PARAGRAPH_SPACING;
    }
    
    /**
     * 添加三级标题（（一）、（二）等，黑体）
     */
    private void addHeading3(PdfPageState state, String heading) throws IOException {
        if (heading == null || heading.trim().isEmpty()) {
            return;
        }
        heading = cleanText(heading);
        float requiredHeight = LINE_HEIGHT_HEADING3 + PARAGRAPH_SPACING;
        state.checkNewPage(requiredHeight);
        
        state.contentStream.beginText();
        state.contentStream.setFont(state.titleFont, HEADING3_FONT_SIZE);
        state.contentStream.newLineAtOffset(MARGIN_LEFT, state.currentY);
        state.contentStream.showText(heading);
        state.contentStream.endText();
        state.currentY -= LINE_HEIGHT_HEADING3 + PARAGRAPH_SPACING;
    }
    
    /**
     * 添加段落（正文，宋体，首行缩进，确保不超出右边缘）
     */
    private void addParagraph(PdfPageState state, String text) throws IOException {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        // 清理文本：移除或替换不可显示的字符
        text = cleanText(text);
        
        // 首行缩进：2个字符（约22pt）
        float indent = BODY_FONT_SIZE * 2;
        // 首行可用宽度
        float firstLineWidth = CONTENT_WIDTH - indent;
        // 其他行可用宽度
        float otherLineWidth = CONTENT_WIDTH;
        
        // 对文本进行换行处理
        List<String> lines = new java.util.ArrayList<>();
        // 先按段落分割
        String[] paragraphs = text.split("[\n\r]+");
        
        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) {
                continue;
            }
            
            // 首行使用较小的宽度
            List<String> firstLineWrapped = wrapText(paragraph, firstLineWidth, state.bodyFont, BODY_FONT_SIZE);
            if (!firstLineWrapped.isEmpty()) {
                lines.add(firstLineWrapped.get(0));
                // 其余行使用正常宽度
                if (firstLineWrapped.size() > 1) {
                    String remaining = paragraph.substring(firstLineWrapped.get(0).length()).trim();
                    if (!remaining.isEmpty()) {
                        List<String> remainingLines = wrapText(remaining, otherLineWidth, state.bodyFont, BODY_FONT_SIZE);
                        lines.addAll(remainingLines);
                    }
                }
            }
        }
        
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.trim().isEmpty()) {
                state.currentY -= LINE_HEIGHT_BODY / 2; // 空行间距
                continue;
            }
            
            // 检查是否需要换页
            state.checkNewPage(LINE_HEIGHT_BODY);
            
            // 再次清理，确保没有不可显示的字符
            line = cleanText(line);
            
            // 验证文本宽度，确保不超出
            float lineWidth = (i == 0 ? firstLineWidth : otherLineWidth);
            float textWidth = line.length() * BODY_FONT_SIZE * 0.6f;
            if (textWidth > lineWidth) {
                // 如果文本仍然超出，强制截断
                int maxChars = (int) (lineWidth / (BODY_FONT_SIZE * 0.6f));
                if (line.length() > maxChars) {
                    line = line.substring(0, maxChars - 3) + "...";
                }
            }
            
            try {
                state.contentStream.beginText();
                state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
                // 首行缩进，其他行不缩进
                float xPos = MARGIN_LEFT + (i == 0 ? indent : 0);
                state.contentStream.newLineAtOffset(xPos, state.currentY);
                state.contentStream.showText(line);
                state.contentStream.endText();
            } catch (Exception e) {
                // 如果显示失败，尝试清理后重试
                log.warn("显示文本失败，尝试清理后重试: {}", 
                    line.length() > 20 ? line.substring(0, 20) : line, e);
                try {
                    if (state.contentStream != null) {
                        state.contentStream.endText(); // 确保关闭
                    }
                } catch (Exception ex) {
                    // 忽略
                }
                // 使用更严格的清理
                line = line.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", ""); // 移除控制字符
                int maxChars = (int) (lineWidth / (BODY_FONT_SIZE * 0.6f));
                if (line.length() > maxChars) {
                    line = line.substring(0, maxChars - 3) + "...";
                }
                state.contentStream.beginText();
                state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE);
                float xPos = MARGIN_LEFT + (i == 0 ? indent : 0);
                state.contentStream.newLineAtOffset(xPos, state.currentY);
                state.contentStream.showText(line);
                state.contentStream.endText();
            }
            state.currentY -= LINE_HEIGHT_BODY;
        }
        
        state.currentY -= PARAGRAPH_SPACING; // 段落间距
    }
    
    /**
     * 清理文本，移除不可显示的字符
     */
    private String cleanText(String text) {
        if (text == null) {
            return "";
        }
        // 将换行符、回车符等转换为空格
        text = text.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
        // 移除其他控制字符（保留可打印字符，包括空格）
        text = text.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
        // 合并多个连续空格为单个空格
        text = text.replaceAll(" +", " ");
        return text.trim();
    }
    
    /**
     * 添加利益演示表到PDF（优化表格显示）
     */
    private void addBenefitDemoToPdf(PdfPageState state, GeneratedClause clause) throws IOException {
        addHeading2(state, "利益演示说明书");
        
        state.currentY -= 8;
        
        // 添加声明
        String declaration = "本利益演示基于公司的精算假设，不代表公司的历史经营业绩，也不代表对公司未来经营业绩的预期。";
        addFormattedTextLine(state, declaration);
        state.currentY -= PARAGRAPH_SPACING;
        
        try {
            Map<String, Object> benefitDemo = objectMapper.readValue(clause.getBenefitDemo(), Map.class);
            
            // 如果有表格数据，尝试绘制表格
            if (benefitDemo.containsKey("data") && benefitDemo.get("data") instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> data = (List<Map<String, Object>>) benefitDemo.get("data");
                if (!data.isEmpty()) {
                    addBenefitTable(state, data);
                }
            } else {
                // 否则显示为文本
                String demoText = objectMapper.writeValueAsString(benefitDemo);
                addParagraph(state, demoText);
            }
        } catch (Exception e) {
            log.warn("解析利益演示表失败，使用原始文本", e);
            addParagraph(state, clause.getBenefitDemo());
        }
    }
    
    /**
     * 添加利益演示表格（优化版，确保在页面框内）
     */
    private void addBenefitTable(PdfPageState state, List<Map<String, Object>> data) throws IOException {
        if (data.isEmpty()) return;
        
        // 获取表头（从第一条数据中提取所有key）
        Map<String, Object> firstRow = data.get(0);
        String[] headers = firstRow.keySet().toArray(new String[0]);
        int colCount = headers.length;
        if (colCount == 0) return;
        
        // 计算表格尺寸
        float cellPadding = 5; // 单元格内边距
        float rowHeight = 20; // 行高
        float colWidth = (CONTENT_WIDTH - cellPadding * 2) / colCount;
        float tableHeight = rowHeight * (data.size() + 1); // 表头 + 数据行
        
        // 检查是否需要换页
        float requiredHeight = tableHeight + SECTION_SPACING;
        state.checkNewPage(requiredHeight);
        
        float tableY = state.currentY;
        float tableX = MARGIN_LEFT;
        float tableBottom = tableY - tableHeight;
        
        // 确保表格在页面范围内
        if (tableBottom < MARGIN_BOTTOM + FOOTER_HEIGHT + 10) {
            state.newPage();
            tableY = state.currentY;
            tableBottom = tableY - tableHeight;
        }
        
        // 绘制表头背景
        state.contentStream.setNonStrokingColor(0.92f, 0.92f, 0.92f);
        state.contentStream.addRect(tableX, tableBottom, CONTENT_WIDTH, rowHeight);
        state.contentStream.fill();
        
        // 绘制表头文字
        float headerTextY = tableY - rowHeight / 2 + BODY_FONT_SIZE / 2 - 2;
        for (int i = 0; i < headers.length; i++) {
            String header = cleanTextForDisplay(headers[i]);
            if (header.length() > 12) {
                header = header.substring(0, 9) + "...";
            }
            float x = tableX + i * colWidth + cellPadding;
            
            state.contentStream.beginText();
            state.contentStream.setFont(state.titleFont, BODY_FONT_SIZE - 1);
            state.contentStream.newLineAtOffset(x, headerTextY);
            state.contentStream.showText(header);
            state.contentStream.endText();
        }
        
        // 绘制表格边框和分隔线
        state.contentStream.setStrokingColor(0.5f, 0.5f, 0.5f);
        state.contentStream.setLineWidth(0.5f);
        
        // 外边框
        state.contentStream.addRect(tableX, tableBottom, CONTENT_WIDTH, tableHeight);
        state.contentStream.stroke();
        
        // 表头下边框（加粗）
        state.contentStream.setLineWidth(0.8f);
        state.contentStream.moveTo(tableX, tableY - rowHeight);
        state.contentStream.lineTo(tableX + CONTENT_WIDTH, tableY - rowHeight);
        state.contentStream.stroke();
        state.contentStream.setLineWidth(0.5f);
        
        // 列分隔线
        for (int i = 1; i < colCount; i++) {
            float x = tableX + i * colWidth;
            state.contentStream.moveTo(x, tableY);
            state.contentStream.lineTo(x, tableBottom);
            state.contentStream.stroke();
        }
        
        // 绘制数据行
        float currentTableY = tableY - rowHeight;
        for (int rowIndex = 0; rowIndex < data.size(); rowIndex++) {
            Map<String, Object> row = data.get(rowIndex);
            float cellTextY = currentTableY - rowHeight / 2 + (BODY_FONT_SIZE - 1) / 2 - 2;
            
            for (int i = 0; i < headers.length; i++) {
                Object value = row.get(headers[i]);
                String cellText = value != null ? cleanTextForDisplay(value.toString()) : "";
                // 限制单元格文本长度
                if (cellText.length() > 12) {
                    cellText = cellText.substring(0, 9) + "...";
                }
                float x = tableX + i * colWidth + cellPadding;
                
                state.contentStream.beginText();
                state.contentStream.setFont(state.bodyFont, BODY_FONT_SIZE - 1);
                state.contentStream.newLineAtOffset(x, cellTextY);
                state.contentStream.showText(cellText);
                state.contentStream.endText();
            }
            
            // 绘制行分隔线
            if (rowIndex < data.size() - 1) {
                state.contentStream.moveTo(tableX, currentTableY - rowHeight);
                state.contentStream.lineTo(tableX + CONTENT_WIDTH, currentTableY - rowHeight);
                state.contentStream.stroke();
            }
            
            currentTableY -= rowHeight;
        }
        
        // 更新当前Y坐标
        state.currentY = tableBottom - SECTION_SPACING;
    }
    
    /**
     * 清理文本用于显示（辅助方法）
     */
    private String cleanTextForDisplay(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("[\\x00-\\x1F]", "").trim();
    }
    
    /**
     * 添加风险提示
     */
    private void addRiskPromptToPdf(PdfPageState state, String riskPrompt) throws IOException {
        addHeading2(state, "风险提示");
        state.currentY -= 8;
        
        // 解析风险提示内容
        String[] lines = riskPrompt.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                state.currentY -= LINE_HEIGHT_BODY / 2;
                continue;
            }
            // 识别编号（1. 2. 等）
            if (Pattern.matches("^\\d+[.、].*", line)) {
                addFormattedTextLine(state, line);
            } else {
                addParagraph(state, line);
            }
        }
        
        state.currentY -= PARAGRAPH_SPACING;
    }
    
    /**
     * 添加风险告知问卷到PDF（优化格式）
     */
    private void addRiskQuestionnaireToPdf(PdfPageState state, GeneratedClause clause) throws IOException {
        addHeading2(state, "风险告知问卷");
        state.currentY -= 8;
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> q = objectMapper.readValue(clause.getRiskQuestionnaire(), Map.class);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> questions = (List<Map<String, Object>>) q.get("questions");
            
            if (questions != null) {
                for (int i = 0; i < questions.size(); i++) {
                    Map<String, Object> question = questions.get(i);
                    String questionText = (i + 1) + ". " + question.get("question");
                    addFormattedTextLine(state, questionText);
                    
                    @SuppressWarnings("unchecked")
                    List<String> options = (List<String>) question.get("options");
                    if (options != null) {
                        for (String option : options) {
                            addFormattedTextLine(state, "   " + option);
                        }
                    }
                    state.currentY -= 4; // 问题间距
                }
            }
        } catch (Exception e) {
            log.warn("解析风险告知问卷失败，使用原始文本", e);
            addParagraph(state, clause.getRiskQuestionnaire());
        }
        
        state.currentY -= PARAGRAPH_SPACING;
    }
    
    /**
     * 文本换行处理（优化版，考虑字体宽度，确保不超出边界）
     */
    private List<String> wrapText(String text, float maxWidth, PDType0Font font, float fontSize) {
        List<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        
        // 首先处理换行符：按换行符分割，然后对每段进行自动换行
        String[] paragraphs = text.split("[\n\r]+");
        
        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) {
                continue;
            }
            
            // 估算每个字符的平均宽度（中文字符通常比英文字符宽）
            // 使用更保守的估算，确保不超出
            float avgCharWidth = fontSize * 0.65f; // 稍微增加字符宽度估算，更保守
            int maxChars = (int) (maxWidth / avgCharWidth);
            // 留出安全边距，减少5%的字符数
            maxChars = (int) (maxChars * 0.95);
            if (maxChars < 10) maxChars = 35; // 默认值，更保守
            
            int start = 0;
            while (start < paragraph.length()) {
                int end = Math.min(start + maxChars, paragraph.length());
                
                if (end < paragraph.length()) {
                    // 优先在标点符号处断开
                    int lastPunct = findLastPunctuation(paragraph, start, end);
                    if (lastPunct > start) {
                        end = lastPunct + 1;
                    } else {
                        // 其次在空格处断开
                        int lastSpace = paragraph.lastIndexOf(' ', end);
                        if (lastSpace > start) {
                            end = lastSpace;
                        } else {
                            // 如果找不到合适的断开点，强制在maxChars处断开
                            end = start + maxChars;
                        }
                    }
                }
                
                String line = paragraph.substring(start, end).trim();
                if (!line.isEmpty()) {
                    // 再次验证宽度，确保不超出
                    float lineWidth = line.length() * avgCharWidth;
                    if (lineWidth > maxWidth) {
                        // 如果仍然超出，进一步截断
                        int safeChars = (int) (maxWidth / avgCharWidth);
                        if (line.length() > safeChars) {
                            line = line.substring(0, safeChars - 3) + "...";
                        }
                    }
                    lines.add(line);
                }
                
                start = end;
                // 跳过空格和标点
                while (start < paragraph.length() && 
                       (paragraph.charAt(start) == ' ' || 
                        paragraph.charAt(start) == '，' || 
                        paragraph.charAt(start) == '。' ||
                        paragraph.charAt(start) == '；')) {
                    start++;
                }
            }
        }
        
        return lines;
    }
    
    /**
     * 查找最后一个标点符号位置
     */
    private int findLastPunctuation(String text, int start, int end) {
        String puncts = "，。；：！？、";
        int lastPos = -1;
        for (int i = end - 1; i >= start; i--) {
            if (puncts.indexOf(text.charAt(i)) >= 0) {
                lastPos = i;
                break;
            }
        }
        return lastPos;
    }
    
    /**
     * 加载指定字体
     */
    private PDType0Font loadFont(PDDocument document, String fontPath) {
        try {
            ClassPathResource resource = new ClassPathResource(fontPath);
            if (!resource.exists()) {
                log.debug("字体文件不存在: {}", fontPath);
                return null;
            }
            try (InputStream fontStream = resource.getInputStream()) {
                PDType0Font font = PDType0Font.load(document, fontStream);
                log.debug("成功加载字体: {}", fontPath);
                return font;
            }
        } catch (Exception e) {
            log.warn("加载字体失败: {}, 错误: {}", fontPath, e.getMessage());
            return null;
        }
    }
    
    private void addProductInfo(XWPFDocument document, GeneratedClause clause) {
        XWPFParagraph para = document.createParagraph();
        XWPFRun run = para.createRun();
        run.setText("产品名称：" + clause.getProductName());
        run.addBreak();
        if (clause.getProductCode() != null) {
            run.setText("产品代码：" + clause.getProductCode());
            run.addBreak();
        }
        if (clause.getInsuranceCompany() != null) {
            run.setText("保险公司：" + clause.getInsuranceCompany());
            run.addBreak();
        }
    }
    
    private void addClauseContent(XWPFDocument document, String content) {
        if (content == null || content.isEmpty()) {
            return;
        }
        
        String[] sections = content.split("\n\n");
        for (String section : sections) {
            XWPFParagraph para = document.createParagraph();
            XWPFRun run = para.createRun();
            run.setText(section);
        }
    }
    
    private void addBenefitDemo(XWPFDocument document, GeneratedClause clause) {
        try {
            XWPFParagraph para = document.createParagraph();
            XWPFRun run = para.createRun();
            run.setText("利益演示表");
            run.setBold(true);
            run.addBreak();
            
            // 解析利益演示数据（暂不显示，仅用于验证）
            @SuppressWarnings("unchecked")
            Map<String, Object> benefitDemo = objectMapper.readValue(clause.getBenefitDemo(), Map.class);
            // 这里可以添加表格生成逻辑
            run.setText("（利益演示表内容）");
            
        } catch (Exception e) {
            log.error("添加利益演示表失败", e);
        }
    }
    
    private void addRiskPrompt(XWPFDocument document, String riskPrompt) {
        XWPFParagraph para = document.createParagraph();
        XWPFRun run = para.createRun();
        run.setText(riskPrompt);
    }
    
    private void addRiskQuestionnaire(XWPFDocument document, String questionnaire) {
        try {
            XWPFParagraph para = document.createParagraph();
            XWPFRun run = para.createRun();
            run.setText("风险告知问卷");
            run.setBold(true);
            run.addBreak();
            
            Map<String, Object> q = objectMapper.readValue(questionnaire, Map.class);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> questions = (List<Map<String, Object>>) q.get("questions");
            
            if (questions != null) {
                for (Map<String, Object> question : questions) {
                    run.setText((String) question.get("question"));
                    run.addBreak();
                }
            }
            
        } catch (Exception e) {
            log.error("添加风险告知问卷失败", e);
        }
    }
    
    /**
     * 加载中文字体（尝试多个字体路径）
     */
    private PDType0Font loadChineseFont(PDDocument document) {
        // 首先尝试配置的字体路径
        if (fontPath != null && !fontPath.isEmpty()) {
            PDType0Font font = tryLoadFont(document, fontPath);
            if (font != null) {
                log.info("成功加载中文字体: {}", fontPath);
                return font;
            }
        }
        
        // 尝试备用字体路径
        for (String path : FONT_PATHS) {
            PDType0Font font = tryLoadFont(document, path);
            if (font != null) {
                log.info("成功加载中文字体: {}", path);
                return font;
            }
        }
        
        log.error("所有字体路径都加载失败");
        return null;
    }
    
    /**
     * 尝试加载指定路径的字体
     */
    private PDType0Font tryLoadFont(PDDocument document, String fontPath) {
        try {
            ClassPathResource resource = new ClassPathResource(fontPath);
            if (!resource.exists()) {
                log.debug("字体文件不存在: {}", fontPath);
                return null;
            }
            try (InputStream fontStream = resource.getInputStream()) {
                PDType0Font font = PDType0Font.load(document, fontStream);
                log.debug("成功加载字体: {}", fontPath);
                return font;
            }
        } catch (Exception e) {
            log.warn("加载中文字体失败: {}, 错误: {}", fontPath, e.getMessage());
            return null;
        }
    }
}

