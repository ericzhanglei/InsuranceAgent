package com.insurance.regulation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.regulation.client.ParsingServiceClient;
import com.insurance.regulation.entity.RegulationArticle;
import com.insurance.regulation.entity.RegulationDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 导入服务
 * 从解析任务导入法规文档到法规知识库
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ImportService {

    private final ParsingServiceClient parsingServiceClient;
    private final RegulationDocumentService regulationDocumentService;
    private final RegulationArticleService regulationArticleService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取已解析成功的任务列表
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getSuccessfulParsingTasks(int page, int size) {
        try {
            Map<String, Object> response = parsingServiceClient.listTasks(page, size);
            
            // 解析Page响应
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            if (content == null) {
                content = new ArrayList<>();
            }
            
            // 过滤出状态为SUCCESS的任务
            List<Map<String, Object>> successfulTasks = new ArrayList<>();
            for (Map<String, Object> task : content) {
                String status = (String) task.get("taskStatus");
                if ("SUCCESS".equals(status)) {
                    successfulTasks.add(task);
                }
            }
            
            // 创建新的响应Map，包含过滤后的内容
            Map<String, Object> filteredResponse = new HashMap<>(response);
            filteredResponse.put("content", successfulTasks);
            filteredResponse.put("totalElements", successfulTasks.size());
            
            return filteredResponse;
        } catch (Exception e) {
            log.error("获取解析任务列表失败", e);
            throw new RuntimeException("获取解析任务列表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据任务ID获取解析结果预览
     */
    public Map<String, Object> getParsingResultPreview(String taskId) {
        try {
            Map<String, Object> result = parsingServiceClient.getParsingResult(taskId);
            String parsedContent = (String) result.get("parsedContent");
            
            Map<String, Object> preview = new HashMap<>();
            preview.put("taskId", taskId);
            preview.put("status", result.get("status"));
            preview.put("qualityScore", result.get("qualityScore"));
            
            // 尝试解析JSON内容
            try {
                Map<String, Object> contentMap = objectMapper.readValue(parsedContent, 
                    new TypeReference<Map<String, Object>>() {});
                
                // 提取法规基本信息
                Map<String, Object> regulationInfo = (Map<String, Object>) contentMap.get("regulation_info");
                if (regulationInfo != null) {
                    preview.put("regulationInfo", regulationInfo);
                }
                
                // 提取条款信息
                List<Map<String, Object>> articles = (List<Map<String, Object>>) contentMap.get("articles");
                if (articles != null) {
                    preview.put("articleCount", articles.size());
                    preview.put("articles", articles);
                } else {
                    preview.put("articleCount", 0);
                }
            } catch (Exception e) {
                // 如果不是JSON格式，可能是原始文本，尝试从原始文本提取基本信息
                log.warn("解析内容不是JSON格式，尝试从原始文本提取基本信息: {}", e.getMessage());
                preview.put("isRawText", true);
                
                // 从原始文本提取基本信息用于预览
                try {
                    Map<String, Object> contentMap = extractFromRawText(parsedContent);
                    Map<String, Object> regulationInfo = (Map<String, Object>) contentMap.get("regulation_info");
                    if (regulationInfo != null) {
                        preview.put("regulationInfo", regulationInfo);
                    }
                    preview.put("articleCount", 0); // 原始文本无法提取条款
                } catch (Exception ex) {
                    log.error("从原始文本提取信息失败", ex);
                    // 如果提取失败，至少显示文本预览
                    preview.put("textPreview", parsedContent != null && parsedContent.length() > 500 
                        ? parsedContent.substring(0, 500) + "..." 
                        : parsedContent);
                }
            }
            
            return preview;
        } catch (Exception e) {
            log.error("获取解析结果预览失败: {}", taskId, e);
            throw new RuntimeException("获取解析结果预览失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从解析任务导入法规文档
     */
    @Transactional
    public RegulationDocument importFromParsingTask(String taskId) {
        try {
            log.info("开始导入解析任务到法规知识库: {}", taskId);
            
            // 1. 获取解析结果
            Map<String, Object> parsingResult = parsingServiceClient.getParsingResult(taskId);
            String status = (String) parsingResult.get("status");
            if (!"SUCCESS".equals(status)) {
                throw new RuntimeException("解析任务状态不是SUCCESS，无法导入: " + status);
            }
            
            String parsedContent = (String) parsingResult.get("parsedContent");
            if (parsedContent == null || parsedContent.trim().isEmpty()) {
                throw new RuntimeException("解析内容为空，无法导入");
            }
            
            // 2. 解析JSON内容或原始文本
            Map<String, Object> contentMap;
            
            try {
                contentMap = objectMapper.readValue(parsedContent, 
                    new TypeReference<Map<String, Object>>() {});
                log.info("成功解析JSON格式的解析结果");
            } catch (Exception e) {
                // 如果不是JSON格式，说明是原始文本（AI提取失败的情况）
                log.warn("解析内容不是JSON格式，尝试从原始文本提取基本信息: {}", e.getMessage());
                contentMap = extractFromRawText(parsedContent);
            }
            
            // 3. 提取法规基本信息
            Map<String, Object> regulationInfo = (Map<String, Object>) contentMap.get("regulation_info");
            if (regulationInfo == null) {
                throw new RuntimeException("无法从解析结果中提取法规基本信息");
            }
            
            // 4. 创建法规文档
            RegulationDocument document = new RegulationDocument();
            document.setRegulationName(getStringValue(regulationInfo, "regulation_name", "未知法规"));
            document.setRegulationType(getStringValue(regulationInfo, "regulation_type", "法律"));
            document.setPublishOrg(getStringValue(regulationInfo, "publish_org", ""));
            document.setRegulationNo(getStringValue(regulationInfo, "regulation_no", ""));
            
            // 解析日期
            String publishDateStr = getStringValue(regulationInfo, "publish_date", null);
            if (publishDateStr != null) {
                try {
                    document.setPublishDate(parseDate(publishDateStr));
                } catch (Exception e) {
                    log.warn("解析发布日期失败: {}", publishDateStr, e);
                }
            }
            
            String effectiveDateStr = getStringValue(regulationInfo, "effective_date", null);
            if (effectiveDateStr != null) {
                try {
                    document.setEffectiveDate(parseDate(effectiveDateStr));
                } catch (Exception e) {
                    log.warn("解析生效日期失败: {}", effectiveDateStr, e);
                }
            }
            
            // 从解析任务中获取文件信息
            // 注意：这里需要从解析任务中获取文件路径，但当前Feign接口可能不返回这些信息
            // 暂时使用默认值
            document.setFileFormat("PDF");
            document.setStatus("ACTIVE");
            document.setVersion("1.0");
            
            // 检查是否已存在同名法规
            Optional<RegulationDocument> existing = regulationDocumentService.findByRegulationName(document.getRegulationName());
            if (existing.isPresent()) {
                log.warn("法规已存在，将更新: {}", document.getRegulationName());
                document.setId(existing.get().getId());
                document = regulationDocumentService.update(document);
            } else {
                document = regulationDocumentService.create(document);
            }
            
            // 5. 导入条款信息
            List<Map<String, Object>> articles = (List<Map<String, Object>>) contentMap.get("articles");
            if (articles != null && !articles.isEmpty()) {
                List<RegulationArticle> articleList = new ArrayList<>();
                for (Map<String, Object> articleData : articles) {
                    RegulationArticle article = new RegulationArticle();
                    article.setRegulationId(document.getId());
                    article.setArticleNumber(getStringValue(articleData, "article_number", ""));
                    article.setArticleTitle(getStringValue(articleData, "article_title", ""));
                    article.setArticleContent(getStringValue(articleData, "article_content", ""));
                    article.setArticleType(getStringValue(articleData, "article_type", ""));
                    article.setSubject(getStringValue(articleData, "subject", ""));
                    article.setScope(getStringValue(articleData, "scope", ""));
                    
                    // 检查是否已存在相同条款
                    Optional<RegulationArticle> existingArticle = 
                        regulationArticleService.findByRegulationIdAndArticleNumber(
                            document.getId(), article.getArticleNumber());
                    if (existingArticle.isEmpty()) {
                        articleList.add(article);
                    }
                }
                
                if (!articleList.isEmpty()) {
                    regulationArticleService.createBatch(articleList);
                    log.info("成功导入 {} 条条款", articleList.size());
                }
            }
            
            log.info("成功导入法规文档: {} (ID: {})", document.getRegulationName(), document.getId());
            return document;
            
        } catch (Exception e) {
            log.error("导入解析任务失败: {}", taskId, e);
            throw new RuntimeException("导入失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从Map中安全获取String值
     */
    private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        return value.toString();
    }

    /**
     * 解析日期字符串
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        // 尝试多种日期格式
        String[] formats = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy年MM月dd日",
            "yyyy-MM"
        };
        
        for (String format : formats) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return LocalDate.parse(dateStr, formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }
        
        throw new IllegalArgumentException("无法解析日期格式: " + dateStr);
    }

    /**
     * 从原始文本中提取法规基本信息
     * 这是一个简化的提取方法，主要提取法规名称和基本信息
     */
    private Map<String, Object> extractFromRawText(String rawText) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> regulationInfo = new HashMap<>();
        
        if (rawText == null || rawText.trim().isEmpty()) {
            throw new RuntimeException("原始文本为空，无法提取信息");
        }
        
        // 尝试提取法规名称（通常在文档开头）
        // 处理不同的换行符
        String[] lines = rawText.split("[\r\n]+");
        String regulationName = null;
        
        // 查找包含"保险法"的行，优先查找"中华人民共和国保险法"
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            
            // 优先匹配完整的法规名称
            if (line.contains("中华人民共和国保险法")) {
                regulationName = "中华人民共和国保险法";
                break;
            } else if (line.contains("保险法") && line.length() < 200 && line.length() > 5) {
                // 提取法规名称，清理括号和日期信息
                regulationName = line;
                // 移除括号中的内容（如修订信息），但要保留法规名称
                regulationName = regulationName.replaceAll("\\([^)]*\\)", "").trim();
                // 移除日期部分
                regulationName = regulationName.replaceAll("\\d{4}年\\d{1,2}月\\d{1,2}日", "").trim();
                regulationName = regulationName.replaceAll("\\d{4}年", "").trim();
                // 清理多余的空白字符
                regulationName = regulationName.replaceAll("\\s+", " ").trim();
                
                // 如果清理后名称太短或为空，跳过
                if (regulationName.length() < 5) {
                    regulationName = null;
                    continue;
                }
                
                if (regulationName.length() > 100) {
                    regulationName = regulationName.substring(0, 100);
                }
                break;
            }
        }
        
        // 如果还是找不到，尝试从文本开头提取
        if (regulationName == null || regulationName.isEmpty()) {
            String firstLine = lines.length > 0 ? lines[0].trim() : "";
            if (firstLine.length() > 0 && firstLine.length() < 200) {
                regulationName = firstLine;
                // 清理
                regulationName = regulationName.replaceAll("\\([^)]*\\)", "").trim();
                regulationName = regulationName.replaceAll("\\d{4}年\\d{1,2}月\\d{1,2}日", "").trim();
                regulationName = regulationName.replaceAll("\\s+", " ").trim();
                if (regulationName.length() > 100) {
                    regulationName = regulationName.substring(0, 100);
                }
            }
        }
        
        // 如果还是找不到，使用默认值
        if (regulationName == null || regulationName.isEmpty()) {
            regulationName = "保险法规文档";
            log.warn("无法从文本中提取法规名称，使用默认值");
        }
        
        regulationInfo.put("regulation_name", regulationName);
        
        // 设置默认值
        regulationInfo.put("regulation_type", "法律");
        regulationInfo.put("publish_org", "全国人民代表大会常务委员会");
        regulationInfo.put("regulation_no", "");
        
        // 尝试从文本中提取日期信息
        // 查找日期模式：1995年6月30日、2015年4月24日等
        java.util.regex.Pattern datePattern = java.util.regex.Pattern.compile(
            "(\\d{4})年(\\d{1,2})月(\\d{1,2})日");
        java.util.regex.Matcher matcher = datePattern.matcher(rawText);
        if (matcher.find()) {
            String year = matcher.group(1);
            String month = String.format("%02d", Integer.parseInt(matcher.group(2)));
            String day = String.format("%02d", Integer.parseInt(matcher.group(3)));
            regulationInfo.put("publish_date", year + "-" + month + "-" + day);
            log.info("提取到发布日期: {}", regulationInfo.get("publish_date"));
        } else {
            // 如果找不到完整日期，尝试只找年份
            java.util.regex.Pattern yearPattern = java.util.regex.Pattern.compile("(\\d{4})年");
            java.util.regex.Matcher yearMatcher = yearPattern.matcher(rawText);
            if (yearMatcher.find()) {
                String year = yearMatcher.group(1);
                regulationInfo.put("publish_date", year + "-01-01");
                log.info("提取到发布年份: {}", year);
            }
        }
        
        result.put("regulation_info", regulationInfo);
        result.put("articles", new ArrayList<>()); // 原始文本无法提取条款，返回空列表
        
        log.info("从原始文本提取法规信息: {}", regulationInfo.get("regulation_name"));
        return result;
    }
}

