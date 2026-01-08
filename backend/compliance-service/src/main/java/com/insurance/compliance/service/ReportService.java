package com.insurance.compliance.service;

import com.insurance.compliance.dto.CheckResultDetail;
import com.insurance.compliance.dto.ComplianceCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 专业合规检查报告生成服务
 * 参考美国头部法律AI产品的文档格式和排版风格
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    // 页面设置
    private static final float MARGIN_TOP = 80;
    private static final float MARGIN_BOTTOM = 60;
    private static final float MARGIN_LEFT = 60;
    private static final float MARGIN_RIGHT = 60;
    private static final float CONTENT_WIDTH = PDRectangle.A4.getWidth() - MARGIN_LEFT - MARGIN_RIGHT;
    
    // 字体大小（专业文档标准）
    private static final float COVER_TITLE_SIZE = 28;
    private static final float SECTION_TITLE_SIZE = 20;
    private static final float SUBSECTION_TITLE_SIZE = 16;
    private static final float HEADING_SIZE = 14;
    private static final float BODY_SIZE = 11;
    private static final float CAPTION_SIZE = 9;
    
    // 行高
    private static final float LINE_HEIGHT_LARGE = 28;
    private static final float LINE_HEIGHT_NORMAL = 18;
    private static final float LINE_HEIGHT_SMALL = 14;
    
    // 颜色（灰度，PDFBox支持）
    private static final float COLOR_DARK = 0.1f;      // 深色文字
    private static final float COLOR_MEDIUM = 0.4f;    // 中等文字
    private static final float COLOR_LIGHT = 0.7f;      // 浅色文字
    private static final float COLOR_BG_LIGHT = 0.95f;  // 浅色背景
    
    // 中文字体路径
    private static final String FONT_SIMHEI = "fonts/simhei.ttf";
    
    // 文档状态
    private PDDocument currentDocument;
    private int currentPageNumber = 0;
    private String reportTitle;
    private String companyName;

    /**
     * 生成专业PDF报告
     */
    public byte[] generatePdfReport(ComplianceCheckResult result, ReportOptions options) throws IOException {
        currentDocument = new PDDocument();
        reportTitle = options.getReportTitle() != null && !options.getReportTitle().isEmpty() 
            ? options.getReportTitle() : "产品合规性检查报告";
        companyName = options.getCompanyName();
        
        try {
            // 加载字体
            PDType0Font titleFont = loadChineseFont(currentDocument, FONT_SIMHEI);
            PDType0Font bodyFont = titleFont;
            
            if (titleFont == null) {
                throw new IOException("无法加载中文字体，请检查字体文件是否存在：fonts/simhei.ttf");
            }

            // 1. 专业封面
            if (options.isIncludeCover()) {
                drawProfessionalCover(result, options, titleFont, bodyFont);
            }

            // 2. 目录页
            if (options.isIncludeSummary() || options.isIncludeDetails()) {
                drawTableOfContents(options, titleFont, bodyFont);
            }

            // 3. 执行摘要（产品基本信息和合规性评估）
            if (options.isIncludeSummary()) {
                drawExecutiveSummary(result, titleFont, bodyFont);
            }

            // 4. 详细风险分析
            if (options.isIncludeDetails() && result.getCheckResults() != null) {
                drawDetailedRiskAnalysis(result, titleFont, bodyFont);
            }

            // 5. AI改进建议
            if (options.isIncludeDetails() && result.getCheckResults() != null) {
                drawAIRecommendations(result, titleFont, bodyFont);
            }

            // 6. 附录
            if (options.isIncludeAppendix()) {
                drawAppendix(result, titleFont, bodyFont);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            currentDocument.save(baos);
            return baos.toByteArray();
        } finally {
            if (currentDocument != null) {
                currentDocument.close();
            }
        }
    }

    /**
     * 绘制专业封面
     */
    private void drawProfessionalCover(ComplianceCheckResult result, ReportOptions options,
                                      PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber = 1;
        
        try (PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page)) {
            float pageHeight = PDRectangle.A4.getHeight();
            float pageWidth = PDRectangle.A4.getWidth();
            
            // 绘制顶部装饰线
            contentStream.setLineWidth(2f);
            contentStream.setStrokingColor(COLOR_DARK);
            contentStream.moveTo(MARGIN_LEFT, pageHeight - MARGIN_TOP);
            contentStream.lineTo(pageWidth - MARGIN_RIGHT, pageHeight - MARGIN_TOP);
            contentStream.stroke();
            
            float yPos = pageHeight - MARGIN_TOP - 40;
            
            // 报告标题（大号，居中）
            String title = reportTitle;
            float titleWidth = getTextWidth(title, titleFont, COVER_TITLE_SIZE);
            float titleX = (pageWidth - titleWidth) / 2;
            
            contentStream.beginText();
            contentStream.setFont(titleFont, COVER_TITLE_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(titleX, yPos);
            contentStream.showText(title);
            contentStream.endText();
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            // 副标题
            contentStream.beginText();
            contentStream.setFont(bodyFont, HEADING_SIZE);
            contentStream.setNonStrokingColor(COLOR_MEDIUM);
            float subtitleWidth = getTextWidth("Compliance Check Report", bodyFont, HEADING_SIZE);
            float subtitleX = (pageWidth - subtitleWidth) / 2;
            contentStream.newLineAtOffset(subtitleX, yPos);
            contentStream.showText("Compliance Check Report");
            contentStream.endText();
            yPos -= LINE_HEIGHT_LARGE * 3;
            
            // 信息卡片（带边框和背景）
            float cardY = yPos;
            float cardHeight = 200;
            float cardX = MARGIN_LEFT + 40;
            float cardWidth = pageWidth - MARGIN_RIGHT - MARGIN_LEFT - 80;
            
            // 卡片背景
            contentStream.setNonStrokingColor(COLOR_BG_LIGHT);
            contentStream.addRect(cardX, cardY - cardHeight, cardWidth, cardHeight);
            contentStream.fill();
            
            // 卡片边框
            contentStream.setLineWidth(0.5f);
            contentStream.setStrokingColor(COLOR_LIGHT);
            contentStream.addRect(cardX, cardY - cardHeight, cardWidth, cardHeight);
            contentStream.stroke();
            
            // 卡片内容
            float cardContentY = cardY - 30;
            contentStream.setNonStrokingColor(COLOR_DARK);
            
            // 公司名称
            contentStream.beginText();
            contentStream.setFont(bodyFont, BODY_SIZE);
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText("公司名称：" + companyName);
            contentStream.endText();
            cardContentY -= LINE_HEIGHT_NORMAL;
            
            // 产品信息
            String productName = result.getTargetName() != null ? result.getTargetName() : "未知";
            contentStream.beginText();
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText("产品名称：" + productName);
            contentStream.endText();
            cardContentY -= LINE_HEIGHT_NORMAL;
            
            // 产品代码
            contentStream.beginText();
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText("产品代码：" + (result.getTaskId() != null ? result.getTaskId() : "未知"));
            contentStream.endText();
            cardContentY -= LINE_HEIGHT_NORMAL;
            
            // 检查时间
            contentStream.beginText();
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText("检查时间：" + formatDateTime(result.getCheckTime()));
            contentStream.endText();
            cardContentY -= LINE_HEIGHT_NORMAL;
            
            // 合规性评分（突出显示）
            BigDecimal score = result.getComplianceScore() != null ? result.getComplianceScore() : BigDecimal.ZERO;
            String scoreText = String.format("合规性评分：%.2f / 100.00", score);
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText(scoreText);
            contentStream.endText();
            cardContentY -= LINE_HEIGHT_NORMAL;
            
            // 风险等级
            String riskLevel = result.getRiskLevel() != null ? result.getRiskLevel() : "未知";
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.newLineAtOffset(cardX + 20, cardContentY);
            contentStream.showText("风险等级：" + riskLevel);
            contentStream.endText();
            
            // 底部信息
            float bottomY = MARGIN_BOTTOM + 20;
            contentStream.beginText();
            contentStream.setFont(bodyFont, CAPTION_SIZE);
            contentStream.setNonStrokingColor(COLOR_MEDIUM);
            float footerWidth = getTextWidth("Generated by Compliance AI System", bodyFont, CAPTION_SIZE);
            float footerX = (pageWidth - footerWidth) / 2;
            contentStream.newLineAtOffset(footerX, bottomY);
            contentStream.showText("Generated by Compliance AI System");
            contentStream.endText();
        }
    }

    /**
     * 绘制目录页
     */
    private void drawTableOfContents(ReportOptions options, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber++;
        
        try (PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page)) {
            drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
            
            float yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
            
            // 目录标题
            contentStream.beginText();
            contentStream.setFont(titleFont, SECTION_TITLE_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(MARGIN_LEFT, yPos);
            contentStream.showText("目录");
            contentStream.endText();
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            // 绘制装饰线
            contentStream.setLineWidth(1f);
            contentStream.setStrokingColor(COLOR_LIGHT);
            contentStream.moveTo(MARGIN_LEFT, yPos);
            contentStream.lineTo(PDRectangle.A4.getWidth() - MARGIN_RIGHT, yPos);
            contentStream.stroke();
            yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            
            contentStream.setFont(bodyFont, BODY_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            
            int pageNum = currentPageNumber + 1;
            
            // 执行摘要
            if (options.isIncludeSummary()) {
                drawTOCItem(contentStream, "执行摘要", pageNum++, MARGIN_LEFT, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_NORMAL;
                drawTOCItem(contentStream, "  1.1 产品基本信息", pageNum, MARGIN_LEFT + 20, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_SMALL;
                drawTOCItem(contentStream, "  1.2 合规性评估结果", pageNum, MARGIN_LEFT + 20, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            }
            
            // 详细风险分析
            if (options.isIncludeDetails()) {
                drawTOCItem(contentStream, "合规风险点识别与分析", pageNum++, MARGIN_LEFT, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            }
            
            // AI改进建议
            if (options.isIncludeDetails()) {
                drawTOCItem(contentStream, "AI改进建议", pageNum++, MARGIN_LEFT, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            }
            
            // 附录
            if (options.isIncludeAppendix()) {
                drawTOCItem(contentStream, "附录", pageNum, MARGIN_LEFT, yPos, titleFont, bodyFont);
            }
        }
    }
    
    /**
     * 绘制目录项
     */
    private void drawTOCItem(PDPageContentStream contentStream, String text, int pageNum,
                            float x, float y, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        contentStream.beginText();
        contentStream.setFont(bodyFont, BODY_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
        
        // 页码（右对齐）
        String pageText = String.valueOf(pageNum);
        float pageTextWidth = getTextWidth(pageText, bodyFont, BODY_SIZE);
        float pageX = PDRectangle.A4.getWidth() - MARGIN_RIGHT - pageTextWidth;
        
        contentStream.beginText();
        contentStream.newLineAtOffset(pageX, y);
        contentStream.showText(pageText);
        contentStream.endText();
        
        // 点线连接
        float dotStartX = x + getTextWidth(text, bodyFont, BODY_SIZE) + 10;
        float dotEndX = pageX - 10;
        drawDottedLine(contentStream, dotStartX, y + 5, dotEndX, y + 5);
    }
    
    /**
     * 绘制点线
     */
    private void drawDottedLine(PDPageContentStream contentStream, float x1, float y1, float x2, float y2) throws IOException {
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(COLOR_LIGHT);
        float dashLength = 2f;
        float gapLength = 2f;
        contentStream.setLineDashPattern(new float[]{dashLength, gapLength}, 0);
        contentStream.moveTo(x1, y1);
        contentStream.lineTo(x2, y2);
        contentStream.stroke();
        contentStream.setLineDashPattern(new float[]{}, 0); // 重置为实线
    }

    /**
     * 绘制执行摘要
     */
    private void drawExecutiveSummary(ComplianceCheckResult result, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber++;
        
        try (PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page)) {
            drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
            
            float yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
            
            // 章节标题
            drawSectionTitle(contentStream, "执行摘要", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            // 1. 产品基本信息
            drawSubsectionTitle(contentStream, "1.1 产品基本信息", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            
            // 信息表格
            yPos = drawInfoTable(contentStream, result, MARGIN_LEFT, yPos, titleFont, bodyFont);
            yPos -= LINE_HEIGHT_NORMAL * 2;
            
            // 1.2 合规性评估结果
            drawSubsectionTitle(contentStream, "1.2 合规性评估结果", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_NORMAL * 1.5f;
            
            // 评估结果卡片
            yPos = drawAssessmentCard(contentStream, result, MARGIN_LEFT, yPos, titleFont, bodyFont);
        }
    }

    /**
     * 绘制信息表格
     */
    private float drawInfoTable(PDPageContentStream contentStream, ComplianceCheckResult result,
                               float x, float y, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        float tableWidth = CONTENT_WIDTH;
        float rowHeight = LINE_HEIGHT_NORMAL + 10;
        float cellPadding = 10;
        
        String[][] data = {
            {"产品名称", result.getTargetName() != null ? result.getTargetName() : "未知"},
            {"产品代码", result.getTaskId() != null ? result.getTaskId() : "未知"},
            {"产品类型", result.getTaskType() != null ? result.getTaskType() : "未知"},
            {"检查时间", formatDateTime(result.getCheckTime())}
        };
        
        float currentY = y;
        
        // 表头背景
        contentStream.setNonStrokingColor(COLOR_BG_LIGHT);
        contentStream.addRect(x, currentY - rowHeight, tableWidth, rowHeight);
        contentStream.fill();
        
        // 表头边框
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(COLOR_LIGHT);
        contentStream.addRect(x, currentY - rowHeight, tableWidth, rowHeight);
        contentStream.stroke();
        
        // 表头文字
        contentStream.beginText();
        contentStream.setFont(titleFont, HEADING_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        float headerTextY = currentY - rowHeight / 2 - 6;
        contentStream.newLineAtOffset(x + cellPadding, headerTextY);
        contentStream.showText("项目");
        contentStream.endText();
        
        contentStream.beginText();
        contentStream.newLineAtOffset(x + tableWidth / 2 + cellPadding, headerTextY);
        contentStream.showText("内容");
        contentStream.endText();
        
        currentY -= rowHeight;
        
        // 数据行
        for (String[] row : data) {
            // 行背景（交替颜色）
            if (currentY % (rowHeight * 2) < rowHeight) {
                contentStream.setNonStrokingColor(COLOR_BG_LIGHT);
                contentStream.addRect(x, currentY - rowHeight, tableWidth, rowHeight);
                contentStream.fill();
            }
            
            // 行边框
            contentStream.setLineWidth(0.5f);
            contentStream.setStrokingColor(COLOR_LIGHT);
            contentStream.addRect(x, currentY - rowHeight, tableWidth, rowHeight);
            contentStream.stroke();
            
            // 分隔线
            contentStream.moveTo(x + tableWidth / 2, currentY);
            contentStream.lineTo(x + tableWidth / 2, currentY - rowHeight);
            contentStream.stroke();
            
            // 单元格内容
            contentStream.beginText();
            contentStream.setFont(bodyFont, BODY_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            float cellTextY = currentY - rowHeight / 2 - 6;
            contentStream.newLineAtOffset(x + cellPadding, cellTextY);
            contentStream.showText(row[0]);
            contentStream.endText();
            
            contentStream.beginText();
            contentStream.newLineAtOffset(x + tableWidth / 2 + cellPadding, cellTextY);
            contentStream.showText(row[1]);
            contentStream.endText();
            
            currentY -= rowHeight;
        }
        
        return currentY;
    }

    /**
     * 绘制评估结果卡片
     */
    private float drawAssessmentCard(PDPageContentStream contentStream, ComplianceCheckResult result,
                                    float x, float y, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        float cardWidth = CONTENT_WIDTH;
        float cardPadding = 20;
        float cardY = y;
        
        // 计算卡片高度
        int passCount = 0;
        int failCount = 0;
        if (result.getCheckResults() != null) {
            for (CheckResultDetail detail : result.getCheckResults()) {
                if ("PASS".equals(detail.getCheckResult()) || "通过".equals(detail.getCheckResult())) {
                    passCount++;
                } else {
                    failCount++;
                }
            }
        }
        
        BigDecimal score = result.getComplianceScore() != null ? result.getComplianceScore() : BigDecimal.ZERO;
        String overallStatus = "部分通过";
        if (score.compareTo(new BigDecimal("100")) == 0) {
            overallStatus = "通过";
        } else if (score.compareTo(new BigDecimal("60")) < 0) {
            overallStatus = "不通过";
        }
        
        float cardHeight = 200; // 估算高度
        float currentY = cardY;
        
        // 卡片背景
        contentStream.setNonStrokingColor(COLOR_BG_LIGHT);
        contentStream.addRect(x, currentY - cardHeight, cardWidth, cardHeight);
        contentStream.fill();
        
        // 卡片边框
        contentStream.setLineWidth(1f);
        contentStream.setStrokingColor(COLOR_DARK);
        contentStream.addRect(x, currentY - cardHeight, cardWidth, cardHeight);
        contentStream.stroke();
        
        currentY -= 30;
        
        // 总体评估（突出显示）
        contentStream.beginText();
        contentStream.setFont(titleFont, HEADING_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x + cardPadding, currentY);
        contentStream.showText("总体评估：" + overallStatus);
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL * 1.5f;
        
        // 评分（大号显示）
        contentStream.beginText();
        contentStream.setFont(titleFont, SECTION_TITLE_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        String scoreText = String.format("%.2f", score);
        contentStream.newLineAtOffset(x + cardPadding, currentY);
        contentStream.showText(scoreText);
        contentStream.endText();
        
        contentStream.beginText();
        contentStream.setFont(bodyFont, BODY_SIZE);
        contentStream.setNonStrokingColor(COLOR_MEDIUM);
        float scoreLabelX = x + cardPadding + getTextWidth(scoreText, titleFont, SECTION_TITLE_SIZE) + 10;
        contentStream.newLineAtOffset(scoreLabelX, currentY + 5);
        contentStream.showText("/ 100.00");
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL * 2;
        
        // 规则引擎验证统计
        contentStream.beginText();
        contentStream.setFont(titleFont, HEADING_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x + cardPadding, currentY);
        contentStream.showText("规则引擎验证");
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL;
        
        // 统计信息（使用表格样式）
        float statX = x + cardPadding + 20;
        contentStream.beginText();
        contentStream.setFont(bodyFont, BODY_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(statX, currentY);
        contentStream.showText("[通过] " + passCount + " 条规则");
        contentStream.endText();
        currentY -= LINE_HEIGHT_SMALL;
        
        contentStream.beginText();
        contentStream.newLineAtOffset(statX, currentY);
        contentStream.showText("[失败] " + failCount + " 条规则");
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL * 1.5f;
        
        // 检查项详情
        contentStream.beginText();
        contentStream.setFont(titleFont, HEADING_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x + cardPadding, currentY);
        contentStream.showText("检查项详情");
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL;
        
        if (result.getCheckResults() != null && !result.getCheckResults().isEmpty()) {
            for (CheckResultDetail detail : result.getCheckResults()) {
                String checkItemName = detail.getCheckItemName() != null ? detail.getCheckItemName() : "未知检查项";
                String checkResult = detail.getCheckResult();
                String statusIcon = "[通过]";
                if ("FAIL".equals(checkResult) || "不通过".equals(checkResult)) {
                    statusIcon = "[不通过]";
                }
                
                contentStream.beginText();
                contentStream.setFont(bodyFont, BODY_SIZE);
                contentStream.setNonStrokingColor(COLOR_DARK);
                contentStream.newLineAtOffset(statX, currentY);
                contentStream.showText(statusIcon + " " + checkItemName);
                contentStream.endText();
                currentY -= LINE_HEIGHT_SMALL;
            }
        }
        
        return cardY - cardHeight - 30;
    }

    /**
     * 绘制详细风险分析
     */
    private void drawDetailedRiskAnalysis(ComplianceCheckResult result, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        List<CheckResultDetail> checkResults = result.getCheckResults();
        if (checkResults == null || checkResults.isEmpty()) {
            return;
        }
        
        // 只显示失败的风险点
        List<CheckResultDetail> riskPoints = checkResults.stream()
            .filter(detail -> "FAIL".equals(detail.getCheckResult()) || "不通过".equals(detail.getCheckResult()))
            .toList();
        
        if (riskPoints.isEmpty()) {
            return;
        }
        
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber++;
        PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page);
        
        try {
            drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
            
            float yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
            
            // 章节标题
            drawSectionTitle(contentStream, "合规风险点识别与分析", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            // 绘制每个风险点
            for (CheckResultDetail detail : riskPoints) {
                if (yPos < MARGIN_BOTTOM + 200) {
                    // 需要新页面
                    contentStream.close();
                    page = new PDPage(PDRectangle.A4);
                    currentDocument.addPage(page);
                    currentPageNumber++;
                    contentStream = new PDPageContentStream(currentDocument, page);
                    drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
                    yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
                }
                
                yPos = drawRiskPointCard(contentStream, detail, MARGIN_LEFT, yPos, titleFont, bodyFont);
                yPos -= LINE_HEIGHT_NORMAL * 2;
            }
        } finally {
            if (contentStream != null) {
                contentStream.close();
            }
        }
    }

    /**
     * 绘制风险点卡片（专业格式）
     */
    private float drawRiskPointCard(PDPageContentStream contentStream, CheckResultDetail detail,
                                   float x, float y, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        float cardWidth = CONTENT_WIDTH;
        float cardPadding = 20;
        float cardX = x;
        float cardY = y;
        
        String riskLevel = detail.getRiskLevel() != null ? detail.getRiskLevel() : "中风险";
        String riskLabel = "[高风险]";
        if (riskLevel.contains("中")) {
            riskLabel = "[中风险]";
        } else if (riskLevel.contains("低")) {
            riskLabel = "[低风险]";
        }
        
        String checkItemName = detail.getCheckItemName() != null ? detail.getCheckItemName() : "未知检查项";
        
        // 估算卡片高度
        float cardHeight = 300; // 基础高度
        if (detail.getProblemDescription() != null) {
            cardHeight += 40;
        }
        if (detail.getLegalBasis() != null && !detail.getLegalBasis().isEmpty()) {
            cardHeight += detail.getLegalBasis().size() * LINE_HEIGHT_SMALL + 20;
        }
        if (detail.getImprovementSuggestions() != null && !detail.getImprovementSuggestions().isEmpty()) {
            cardHeight += detail.getImprovementSuggestions().size() * LINE_HEIGHT_SMALL + 20;
        }
        
        float currentY = cardY;
        
        // 卡片背景
        contentStream.setNonStrokingColor(COLOR_BG_LIGHT);
        contentStream.addRect(cardX, currentY - cardHeight, cardWidth, cardHeight);
        contentStream.fill();
        
        // 卡片边框（加粗）
        contentStream.setLineWidth(1.5f);
        contentStream.setStrokingColor(COLOR_DARK);
        contentStream.addRect(cardX, currentY - cardHeight, cardWidth, cardHeight);
        contentStream.stroke();
        
        currentY -= 25;
        
        // 风险等级和标题（突出显示）
        contentStream.beginText();
        contentStream.setFont(titleFont, SUBSECTION_TITLE_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(cardX + cardPadding, currentY);
        contentStream.showText(riskLabel + " " + checkItemName);
        contentStream.endText();
        currentY -= LINE_HEIGHT_NORMAL * 1.5f;
        
        // 分隔线
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(COLOR_LIGHT);
        contentStream.moveTo(cardX + cardPadding, currentY);
        contentStream.lineTo(cardX + cardWidth - cardPadding, currentY);
        contentStream.stroke();
        currentY -= LINE_HEIGHT_NORMAL;
        
        // 问题描述
        if (detail.getProblemDescription() != null && !detail.getProblemDescription().isEmpty()) {
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(cardX + cardPadding, currentY);
            contentStream.showText("问题描述");
            contentStream.endText();
            currentY -= LINE_HEIGHT_SMALL;
            
            String problemDesc = filterUnsupportedCharacters(detail.getProblemDescription());
            currentY = drawWrappedText(contentStream, problemDesc, cardX + cardPadding + 10, currentY,
                cardWidth - cardPadding * 2 - 10, bodyFont, BODY_SIZE);
            currentY -= LINE_HEIGHT_NORMAL;
        }
        
        // 触发的规则
        if (detail.getMatchedRules() != null && !detail.getMatchedRules().isEmpty()) {
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(cardX + cardPadding, currentY);
            contentStream.showText("触发的规则");
            contentStream.endText();
            currentY -= LINE_HEIGHT_SMALL;
            
            for (CheckResultDetail.MatchedRule rule : detail.getMatchedRules()) {
                String ruleText = "• " + (rule.getRuleCode() != null ? rule.getRuleCode() : "未知规则");
                if (rule.getRuleName() != null && !rule.getRuleName().isEmpty()) {
                    ruleText += " - " + rule.getRuleName();
                }
                currentY = drawWrappedText(contentStream, ruleText, cardX + cardPadding + 10, currentY,
                    cardWidth - cardPadding * 2 - 10, bodyFont, BODY_SIZE);
            }
            currentY -= LINE_HEIGHT_NORMAL;
        }
        
        // 法规依据
        if (detail.getLegalBasis() != null && !detail.getLegalBasis().isEmpty()) {
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(cardX + cardPadding, currentY);
            contentStream.showText("法规依据");
            contentStream.endText();
            currentY -= LINE_HEIGHT_SMALL;
            
            for (String basis : detail.getLegalBasis()) {
                String basisText = "• " + filterUnsupportedCharacters(basis);
                currentY = drawWrappedText(contentStream, basisText, cardX + cardPadding + 10, currentY,
                    cardWidth - cardPadding * 2 - 10, bodyFont, BODY_SIZE);
            }
            currentY -= LINE_HEIGHT_NORMAL;
        }
        
        // 影响评估
        contentStream.beginText();
        contentStream.setFont(titleFont, HEADING_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(cardX + cardPadding, currentY);
        contentStream.showText("影响评估");
        contentStream.endText();
        currentY -= LINE_HEIGHT_SMALL;
        
        String impactText = generateImpactAssessment(riskLevel, checkItemName);
        currentY = drawWrappedText(contentStream, impactText, cardX + cardPadding + 10, currentY,
            cardWidth - cardPadding * 2 - 10, bodyFont, BODY_SIZE);
        currentY -= LINE_HEIGHT_NORMAL;
        
        // 改进建议
        if (detail.getImprovementSuggestions() != null && !detail.getImprovementSuggestions().isEmpty()) {
            contentStream.beginText();
            contentStream.setFont(titleFont, HEADING_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(cardX + cardPadding, currentY);
            contentStream.showText("改进建议");
            contentStream.endText();
            currentY -= LINE_HEIGHT_SMALL;
            
            int suggestionIndex = 1;
            for (String suggestion : detail.getImprovementSuggestions()) {
                String suggestionText = suggestionIndex + ". " + filterUnsupportedCharacters(suggestion);
                currentY = drawWrappedText(contentStream, suggestionText, cardX + cardPadding + 10, currentY,
                    cardWidth - cardPadding * 2 - 10, bodyFont, BODY_SIZE);
                suggestionIndex++;
            }
        }
        
        return cardY - cardHeight;
    }

    /**
     * 绘制AI改进建议
     */
    private void drawAIRecommendations(ComplianceCheckResult result, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        List<CheckResultDetail> checkResults = result.getCheckResults();
        if (checkResults == null || checkResults.isEmpty()) {
            return;
        }
        
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber++;
        PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page);
        
        try {
            drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
            
            float yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
            
            // 章节标题
            drawSectionTitle(contentStream, "AI改进建议", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            contentStream.beginText();
            contentStream.setFont(bodyFont, BODY_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            contentStream.newLineAtOffset(MARGIN_LEFT, yPos);
            contentStream.showText("基于合规性分析，AI提供以下改进建议：");
            contentStream.endText();
            yPos -= LINE_HEIGHT_NORMAL * 2;
            
            int recommendationIndex = 1;
            for (CheckResultDetail detail : checkResults) {
                if (detail.getImprovementSuggestions() != null && !detail.getImprovementSuggestions().isEmpty()) {
                    if (yPos < MARGIN_BOTTOM + 150) {
                        contentStream.close();
                        page = new PDPage(PDRectangle.A4);
                        currentDocument.addPage(page);
                        currentPageNumber++;
                        contentStream = new PDPageContentStream(currentDocument, page);
                        drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
                        yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
                    }
                    
                    String checkItemName = detail.getCheckItemName() != null ? detail.getCheckItemName() : "未知检查项";
                    
                    // 建议标题
                    contentStream.beginText();
                    contentStream.setFont(titleFont, HEADING_SIZE);
                    contentStream.setNonStrokingColor(COLOR_DARK);
                    contentStream.newLineAtOffset(MARGIN_LEFT, yPos);
                    contentStream.showText(recommendationIndex + ". " + checkItemName + "优化");
                    contentStream.endText();
                    yPos -= LINE_HEIGHT_NORMAL;
                    
                    // 建议内容
                    contentStream.setFont(bodyFont, BODY_SIZE);
                    for (String suggestion : detail.getImprovementSuggestions()) {
                        String suggestionText = "   • " + filterUnsupportedCharacters(suggestion);
                        yPos = drawWrappedText(contentStream, suggestionText, MARGIN_LEFT + 20, yPos,
                            CONTENT_WIDTH - 20, bodyFont, BODY_SIZE);
                    }
                    yPos -= LINE_HEIGHT_NORMAL * 1.5f;
                    recommendationIndex++;
                }
            }
        } finally {
            if (contentStream != null) {
                contentStream.close();
            }
        }
    }

    /**
     * 绘制附录
     */
    private void drawAppendix(ComplianceCheckResult result, PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        currentDocument.addPage(page);
        currentPageNumber++;
        
        try (PDPageContentStream contentStream = new PDPageContentStream(currentDocument, page)) {
            drawHeaderAndFooter(contentStream, page, titleFont, bodyFont);
            
            float yPos = PDRectangle.A4.getHeight() - MARGIN_TOP;
            
            // 章节标题
            drawSectionTitle(contentStream, "附录", MARGIN_LEFT, yPos, titleFont);
            yPos -= LINE_HEIGHT_LARGE * 2;
            
            contentStream.setFont(bodyFont, BODY_SIZE);
            contentStream.setNonStrokingColor(COLOR_DARK);
            
            yPos = drawTextLine(contentStream, "生成时间：" + formatDateTime(LocalDateTime.now()), MARGIN_LEFT, yPos);
            yPos = drawTextLine(contentStream, "任务ID：" + result.getTaskId(), MARGIN_LEFT, yPos);
            yPos = drawTextLine(contentStream, 
                "检查耗时：" + (result.getCheckDuration() != null ? result.getCheckDuration() + " 秒" : "未知"), 
                MARGIN_LEFT, yPos);
        }
    }

    /**
     * 绘制页眉和页脚
     */
    private void drawHeaderAndFooter(PDPageContentStream contentStream, PDPage page,
                                    PDType0Font titleFont, PDType0Font bodyFont) throws IOException {
        float pageWidth = PDRectangle.A4.getWidth();
        float pageHeight = PDRectangle.A4.getHeight();
        
        // 页眉
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(COLOR_LIGHT);
        contentStream.moveTo(MARGIN_LEFT, pageHeight - MARGIN_TOP + 20);
        contentStream.lineTo(pageWidth - MARGIN_RIGHT, pageHeight - MARGIN_TOP + 20);
        contentStream.stroke();
        
        // 页眉文字（右：页码）
        // 第2-6页不显示左上角的"合规检查报告"文字，避免与其他内容重合
        // 注意：第1页（封面）不会调用此方法，所以这里所有页面都不显示左上角标题
        
        // 页码（始终显示在右上角）
        String pageText = String.valueOf(currentPageNumber);
        float pageTextWidth = getTextWidth(pageText, bodyFont, CAPTION_SIZE);
        contentStream.beginText();
        contentStream.setFont(bodyFont, CAPTION_SIZE);
        contentStream.setNonStrokingColor(COLOR_MEDIUM);
        contentStream.newLineAtOffset(pageWidth - MARGIN_RIGHT - pageTextWidth, pageHeight - MARGIN_TOP + 10);
        contentStream.showText(pageText);
        contentStream.endText();
        
        // 页脚
        contentStream.setLineWidth(0.5f);
        contentStream.setStrokingColor(COLOR_LIGHT);
        contentStream.moveTo(MARGIN_LEFT, MARGIN_BOTTOM - 10);
        contentStream.lineTo(pageWidth - MARGIN_RIGHT, MARGIN_BOTTOM - 10);
        contentStream.stroke();
        
        // 页脚文字（居中：公司名称）
        String footerText = companyName + " | Compliance AI System";
        float footerTextWidth = getTextWidth(footerText, bodyFont, CAPTION_SIZE);
        contentStream.beginText();
        contentStream.setFont(bodyFont, CAPTION_SIZE);
        contentStream.setNonStrokingColor(COLOR_MEDIUM);
        contentStream.newLineAtOffset((pageWidth - footerTextWidth) / 2, MARGIN_BOTTOM - 25);
        contentStream.showText(footerText);
        contentStream.endText();
    }

    /**
     * 绘制章节标题
     */
    private void drawSectionTitle(PDPageContentStream contentStream, String title, float x, float y, PDType0Font font) throws IOException {
        contentStream.beginText();
        contentStream.setFont(font, SECTION_TITLE_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(title);
        contentStream.endText();
        
        // 标题下划线
        float titleWidth = getTextWidth(title, font, SECTION_TITLE_SIZE);
        contentStream.setLineWidth(2f);
        contentStream.setStrokingColor(COLOR_DARK);
        contentStream.moveTo(x, y - 5);
        contentStream.lineTo(x + titleWidth, y - 5);
        contentStream.stroke();
    }

    /**
     * 绘制小节标题
     */
    private void drawSubsectionTitle(PDPageContentStream contentStream, String title, float x, float y, PDType0Font font) throws IOException {
        contentStream.beginText();
        contentStream.setFont(font, SUBSECTION_TITLE_SIZE);
        contentStream.setNonStrokingColor(COLOR_DARK);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(title);
        contentStream.endText();
    }

    /**
     * 绘制文本行
     */
    private float drawTextLine(PDPageContentStream contentStream, String text, float x, float y) throws IOException {
        text = filterUnsupportedCharacters(text);
        
        contentStream.beginText();
        contentStream.newLineAtOffset(x, y);
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.length() > 80) {
                line = line.substring(0, 77) + "...";
            }
            try {
                contentStream.showText(line);
            } catch (Exception e) {
                log.warn("文本包含不支持字符: {}", line);
                contentStream.showText("[文本内容]");
            }
            if (i < lines.length - 1) {
                contentStream.newLineAtOffset(0, -LINE_HEIGHT_NORMAL);
            }
        }
        contentStream.endText();
        return y - LINE_HEIGHT_NORMAL;
    }

    /**
     * 绘制可换行的文本
     */
    private float drawWrappedText(PDPageContentStream contentStream, String text, float x, float y,
                                  float maxWidth, PDType0Font font, float fontSize) throws IOException {
        text = filterUnsupportedCharacters(text);
        
        int charsPerLine = (int)(maxWidth / (fontSize * 0.6f));
        float currentY = y;
        
        String[] lines = text.split("\n");
        for (String line : lines) {
            if (line.length() <= charsPerLine) {
                contentStream.beginText();
                contentStream.setFont(font, fontSize);
                contentStream.newLineAtOffset(x, currentY);
                try {
                    contentStream.showText(line);
                } catch (Exception e) {
                    contentStream.showText("[文本内容]");
                }
                contentStream.endText();
                currentY -= LINE_HEIGHT_SMALL;
            } else {
                int start = 0;
                while (start < line.length()) {
                    int end = Math.min(start + charsPerLine, line.length());
                    String segment = line.substring(start, end);
                    contentStream.beginText();
                    contentStream.setFont(font, fontSize);
                    contentStream.newLineAtOffset(x, currentY);
                    try {
                        contentStream.showText(segment);
                    } catch (Exception e) {
                        contentStream.showText("[文本内容]");
                    }
                    contentStream.endText();
                    currentY -= LINE_HEIGHT_SMALL;
                    start = end;
                }
            }
        }
        
        return currentY;
    }

    /**
     * 生成影响评估文本
     */
    private String generateImpactAssessment(String riskLevel, String checkItemName) {
        StringBuilder impact = new StringBuilder();
        if (riskLevel != null && riskLevel.contains("高")) {
            impact.append("• 可能导致监管处罚\n");
            impact.append("• 存在销售误导风险\n");
            impact.append("• 可能影响产品上市审批");
        } else if (riskLevel != null && riskLevel.contains("中")) {
            impact.append("• 可能影响客户对产品的理解\n");
            impact.append("• 存在客户投诉风险\n");
            impact.append("• 建议及时整改");
        } else {
            impact.append("• 影响较小，建议关注\n");
            impact.append("• 建议优化完善");
        }
        return impact.toString();
    }

    /**
     * 过滤字体不支持的特殊字符
     */
    private String filterUnsupportedCharacters(String text) {
        if (text == null) {
            return "";
        }
        return text
            .replace("✓", "[通过]")
            .replace("✗", "[失败]")
            .replace("❌", "[不通过]")
            .replace("🔴", "[高风险]")
            .replace("🟡", "[中风险]")
            .replace("🟢", "[低风险]")
            .replaceAll("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+", "")
            .replaceAll("[\\u2000-\\u206F]", "")
            .replaceAll("[\\u20A0-\\u20CF]", "");
    }

    /**
     * 获取文本宽度（估算）
     */
    private float getTextWidth(String text, PDType0Font font, float fontSize) {
        // 简单估算：中文字符宽度约为字体大小的1.0倍，英文字符约为0.6倍
        float width = 0;
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                width += fontSize; // 中文字符
            } else {
                width += fontSize * 0.6f; // 英文字符
            }
        }
        return width;
    }

    /**
     * 加载中文字体
     */
    private PDType0Font loadChineseFont(PDDocument document, String fontPath) {
        try {
            ClassPathResource resource = new ClassPathResource(fontPath);
            if (!resource.exists()) {
                log.debug("字体文件不存在: {}", fontPath);
                return null;
            }
            try (InputStream fontStream = resource.getInputStream()) {
                return PDType0Font.load(document, fontStream);
            }
        } catch (Exception e) {
            log.warn("加载中文字体失败: {}, 错误: {}", fontPath, e.getMessage());
            return null;
        }
    }

    /**
     * 格式化日期时间
     */
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "未知";
        }
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 报告选项
     */
    public static class ReportOptions {
        private String reportTitle = "合规检查报告";
        private String companyName = "保险公司";
        private boolean includeCover = true;
        private boolean includeSummary = true;
        private boolean includeDetails = true;
        private boolean includeAppendix = true;

        public String getReportTitle() { return reportTitle; }
        public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }

        public boolean isIncludeCover() { return includeCover; }
        public void setIncludeCover(boolean includeCover) { this.includeCover = includeCover; }

        public boolean isIncludeSummary() { return includeSummary; }
        public void setIncludeSummary(boolean includeSummary) { this.includeSummary = includeSummary; }

        public boolean isIncludeDetails() { return includeDetails; }
        public void setIncludeDetails(boolean includeDetails) { this.includeDetails = includeDetails; }

        public boolean isIncludeAppendix() { return includeAppendix; }
        public void setIncludeAppendix(boolean includeAppendix) { this.includeAppendix = includeAppendix; }
    }
}
