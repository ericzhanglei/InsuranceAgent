package com.insurance.parsing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.parsing.client.AiServiceClient;
import com.insurance.parsing.entity.ParsingTask;
import com.insurance.parsing.service.DocumentParserService;
import com.insurance.parsing.service.ParsingTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 文档解析控制器
 */
@RestController
@RequestMapping("/parsing/documents")
@RequiredArgsConstructor
@Slf4j
public class ParsingController {

    private final ParsingTaskService parsingTaskService;
    private final DocumentParserService documentParserService;
    private final AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 上传文档并创建解析任务
     */
    @PostMapping("/parse")
    public ResponseEntity<Map<String, Object>> parseDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "parseType", defaultValue = "full") String parseType) {
        
        try {
            // 先读取文件内容到字节数组（避免异步处理时 MultipartFile 被清理）
            byte[] fileBytes = file.getBytes();
            String fileName = file.getOriginalFilename();
            String fileFormat = getFileFormat(fileName);
            long fileSize = file.getSize();
            
            // 保存文件
            String filePath = documentParserService.saveFile(file);
            
            // 创建解析任务
            ParsingTask task = parsingTaskService.createTask(
                fileName,
                filePath,
                fileSize,
                fileFormat,
                parseType
            );
            
            // 异步解析文档（传递文件字节数组而不是 MultipartFile）
            parseDocumentAsync(task, fileBytes, fileName, fileFormat);
            
            return ResponseEntity.ok(Map.of(
                "taskId", task.getTaskId(),
                "status", "processing",
                "message", "文档解析任务已创建"
            ));
        } catch (Exception e) {
            log.error("创建解析任务失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    /**
     * 查询解析结果
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> getParsingResult(@PathVariable String taskId) {
        Optional<ParsingTask> taskOpt = parsingTaskService.findByTaskId(taskId);
        if (taskOpt.isPresent()) {
            ParsingTask task = taskOpt.get();
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", task.getTaskId());
            result.put("status", task.getTaskStatus());
            result.put("parsedContent", task.getParsedContent() != null ? task.getParsedContent() : "");
            result.put("qualityScore", task.getQualityScore() != null ? task.getQualityScore() : 0.0);
            if (task.getErrorMessage() != null) {
                result.put("errorMessage", task.getErrorMessage());
            }
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 查询解析任务列表
     */
    @GetMapping
    public ResponseEntity<Page<ParsingTask>> listTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ParsingTask> tasks = parsingTaskService.findAll(pageable);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 异步解析文档
     */
    private void parseDocumentAsync(ParsingTask task, byte[] fileBytes, String fileName, String fileFormat) {
        new Thread(() -> {
            try {
                // 更新状态为处理中
                parsingTaskService.updateStatus(
                    task.getTaskId(),
                    "PROCESSING",
                    null,
                    null
                );
                
                log.info("开始解析文档，任务ID: {}, 文件名: {}", task.getTaskId(), fileName);
                // 第一步：提取文档文本（使用字节数组）
                Map<String, Object> parseResult = documentParserService.parseDocument(fileBytes, fileName, fileFormat);
                
                if (Boolean.TRUE.equals(parseResult.get("success"))) {
                    String parsedText = parseResult.get("text").toString();
                    log.info("文档文本提取成功，任务ID: {}, 文本长度: {}", task.getTaskId(), parsedText.length());
                    
                    // 第二步：调用AI服务进行结构化提取
                    try {
                        Map<String, Object> extractRequest = new HashMap<>();
                        extractRequest.put("document_id", task.getTaskId());
                        
                        // 对于大文档，只发送前50000字符给AI服务，避免超时和token限制
                        String textToExtract = parsedText;
                        int maxTextLength = 50000;
                        if (textToExtract.length() > maxTextLength) {
                            log.warn("文档文本过长({}字符)，截取前{}字符进行AI提取", 
                                textToExtract.length(), maxTextLength);
                            textToExtract = textToExtract.substring(0, maxTextLength) + "\n...（文档内容已截断）";
                        }
                        
                        extractRequest.put("document_text", textToExtract);
                        extractRequest.put("extract_type", task.getParseType());
                        
                        log.info("调用AI服务进行结构化提取，任务ID: {}, 文本长度: {}", 
                            task.getTaskId(), textToExtract.length());
                        Map<String, Object> extractResult = aiServiceClient.extractDocument(extractRequest);
                        
                        if ("success".equals(extractResult.get("status"))) {
                            // 将结构化提取结果转换为JSON字符串保存
                            Map<String, Object> resultData = (Map<String, Object>) extractResult.get("result");
                            String structuredContent = objectMapper.writeValueAsString(resultData);
                            
                            // 计算质量评分（根据提取的条款数量）
                            double qualityScore = 90.0;
                            if (resultData != null && resultData.containsKey("articles")) {
                                Object articles = resultData.get("articles");
                                if (articles instanceof java.util.List) {
                                    int articleCount = ((java.util.List<?>) articles).size();
                                    qualityScore = Math.min(95.0, 70.0 + articleCount * 0.5); // 根据条款数量调整评分
                                }
                            }
                            
                            parsingTaskService.updateStatus(
                                task.getTaskId(),
                                "SUCCESS",
                                structuredContent, // 保存结构化JSON数据
                                qualityScore
                            );
                            log.info("文档结构化提取成功，任务ID: {}, 质量评分: {}", task.getTaskId(), qualityScore);
                        } else {
                            // AI提取失败，保存原始文本
                            log.warn("AI结构化提取失败，保存原始文本，任务ID: {}", task.getTaskId());
                            parsingTaskService.updateStatus(
                                task.getTaskId(),
                                "SUCCESS",
                                parsedText, // 保存原始文本
                                80.0
                            );
                        }
                    } catch (Exception e) {
                        // AI服务调用失败，保存原始文本
                        String errorMsg = "AI服务调用失败: " + e.getMessage();
                        log.error("调用AI服务失败，保存原始文本，任务ID: {}, 错误: {}", task.getTaskId(), errorMsg, e);
                        
                        // 检查是否是连接错误
                        if (e.getMessage() != null && (e.getMessage().contains("Connection refused") || 
                            e.getMessage().contains("timeout") || 
                            e.getMessage().contains("Failed to connect"))) {
                            errorMsg = "AI服务不可用，已保存原始文本内容";
                        }
                        
                        parsingTaskService.updateStatus(
                            task.getTaskId(),
                            "SUCCESS",
                            parsedText, // 保存原始文本
                            80.0
                        );
                        log.info("已保存原始文本，任务ID: {}, 文本长度: {}", task.getTaskId(), parsedText.length());
                    }
                } else {
                    parsingTaskService.updateError(
                        task.getTaskId(),
                        parseResult.get("error") != null ? parseResult.get("error").toString() : "解析失败"
                    );
                    log.error("文档解析失败，任务ID: {}, 错误: {}", task.getTaskId(), parseResult.get("error"));
                }
            } catch (Exception e) {
                log.error("解析文档失败，任务ID: {}", task.getTaskId(), e);
                parsingTaskService.updateError(task.getTaskId(), e.getMessage());
            }
        }).start();
    }

    /**
     * 获取文件格式
     */
    private String getFileFormat(String fileName) {
        if (fileName == null) {
            return "unknown";
        }
        int lastDot = fileName.lastIndexOf(".");
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "unknown";
    }
}

