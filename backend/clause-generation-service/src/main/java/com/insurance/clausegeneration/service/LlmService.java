package com.insurance.clausegeneration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class LlmService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${llm.deepseek.api-url}")
    private String deepseekApiUrl;
    
    @Value("${llm.deepseek.api-key}")
    private String deepseekApiKey;
    
    @Value("${llm.deepseek.model}")
    private String deepseekModel;
    
    @Value("${llm.deepseek.timeout:300000}")
    private long timeout;
    
    public LlmService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }
    
    /**
     * 调用LLM生成条款内容
     */
    public String generateClauseContent(String systemPrompt, String userPrompt) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("model", deepseekModel);
            request.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
            ));
            request.put("temperature", 0.7);
            request.put("max_tokens", 4000);
            
            String response = webClient.post()
                .uri(deepseekApiUrl)
                .header("Authorization", "Bearer " + deepseekApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMillis(timeout))
                .block();
            
            if (response != null) {
                Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
                Map<String, Object> choices = ((List<Map<String, Object>>) responseMap.get("choices")).get(0);
                Map<String, Object> message = (Map<String, Object>) choices.get("message");
                return (String) message.get("content");
            }
            
            return null;
        } catch (Exception e) {
            log.error("调用LLM API失败", e);
            throw new RuntimeException("生成条款内容失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成条款结构
     */
    public String generateClauseStructure(String productType, Map<String, Object> parameters) {
        String systemPrompt = buildSystemPrompt(productType);
        String userPrompt = buildStructurePrompt(productType, parameters);
        return generateClauseContent(systemPrompt, userPrompt);
    }
    
    /**
     * 生成条款内容
     */
    public String generateClauseContent(String productType, Map<String, Object> parameters, 
                                       String templateStructure, String referenceClause) {
        String systemPrompt = buildSystemPrompt(productType);
        String userPrompt = buildContentPrompt(productType, parameters, templateStructure, referenceClause);
        return generateClauseContent(systemPrompt, userPrompt);
    }
    
    private String buildSystemPrompt(String productType) {
        return String.format("""
            你是一位资深的保险产品条款专家，具有以下特点：
            1. 熟悉各类保险产品（分红险、投连险、万能险等）的条款结构
            2. 了解保险监管法规和合规要求
            3. 能够撰写专业、准确、清晰的保险条款
            4. 确保条款符合监管要求和行业标准
            
            请根据提供的产品参数和模板，生成符合要求的%s产品条款。
            """, getProductTypeName(productType));
    }
    
    private String buildStructurePrompt(String productType, Map<String, Object> parameters) {
        return String.format("""
            请为%s产品生成条款结构大纲，包含以下标准章节：
            1. 保险合同构成
            2. 投保范围
            3. 保险责任
            4. 责任免除
            5. 保险金额和保险费
            6. 保险期间
            7. 红利分配（如适用）
            8. 现金价值（如适用）
            9. 合同解除
            10. 争议处理
            
            产品基本信息：
            %s
            """, getProductTypeName(productType), formatParameters(parameters));
    }
    
    private String buildContentPrompt(String productType, Map<String, Object> parameters,
                                     String templateStructure, String referenceClause) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(String.format("请为%s产品生成完整的条款内容。\n\n", getProductTypeName(productType)));
        prompt.append("产品参数：\n").append(formatParameters(parameters)).append("\n\n");
        
        if (templateStructure != null && !templateStructure.isEmpty()) {
            prompt.append("模板结构：\n").append(templateStructure).append("\n\n");
        }
        
        if (referenceClause != null && !referenceClause.isEmpty()) {
            prompt.append("参考条款（请参考其结构和表述方式）：\n").append(referenceClause).append("\n\n");
        }
        
        prompt.append("要求：\n");
        prompt.append("1. 条款内容专业、准确、清晰\n");
        prompt.append("2. 符合保险监管法规要求\n");
        prompt.append("3. 使用准确的保险专业术语\n");
        prompt.append("4. 确保逻辑一致性和完整性\n");
        
        return prompt.toString();
    }
    
    private String getProductTypeName(String productType) {
        return switch (productType) {
            case "DIVIDEND" -> "分红险";
            case "UNIVERSAL" -> "万能险";
            case "INVESTMENT" -> "投连险";
            default -> "保险";
        };
    }
    
    private String formatParameters(Map<String, Object> parameters) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(parameters);
        } catch (Exception e) {
            return parameters.toString();
        }
    }
}

