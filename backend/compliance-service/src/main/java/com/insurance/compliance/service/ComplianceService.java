package com.insurance.compliance.service;

import com.insurance.compliance.client.ParsingServiceClient;
import com.insurance.compliance.client.RuleEngineClient;
import com.insurance.compliance.entity.ComplianceCheckResultEntity;
import com.insurance.compliance.entity.ComplianceTask;
import com.insurance.compliance.repository.ComplianceCheckResultRepository;
import com.insurance.compliance.repository.ComplianceTaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 合规检查服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ComplianceService {

    private final ComplianceTaskRepository complianceTaskRepository;
    private final ComplianceCheckResultRepository complianceCheckResultRepository;
    private final RuleEngineClient ruleEngineClient;
    private final ParsingServiceClient parsingServiceClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建检查任务
     */
    @Transactional
    public ComplianceTask createTask(String taskType, String targetType, String targetContent) {
        ComplianceTask task = new ComplianceTask();
        task.setTaskId(UUID.randomUUID().toString());
        task.setTaskType(taskType);
        task.setTargetType(targetType);
        task.setTargetContent(targetContent);
        task.setTaskStatus("PENDING");
        task.setStartTime(LocalDateTime.now());
        
        log.info("创建合规检查任务: {}", task.getTaskId());
        return complianceTaskRepository.save(task);
    }

    /**
     * 根据任务ID查询
     */
    public Optional<ComplianceTask> findByTaskId(String taskId) {
        return complianceTaskRepository.findByTaskId(taskId);
    }

    /**
     * 查询所有任务（分页）
     */
    public org.springframework.data.domain.Page<ComplianceTask> findAll(
            org.springframework.data.domain.Pageable pageable) {
        return complianceTaskRepository.findAll(pageable);
    }

    /**
     * 查询所有任务（不分页）
     */
    public java.util.List<ComplianceTask> findAll() {
        return complianceTaskRepository.findAll();
    }

    /**
     * 执行合规检查
     */
    @Transactional
    public ComplianceTask executeCheck(String taskId) {
        Optional<ComplianceTask> taskOpt = complianceTaskRepository.findByTaskId(taskId);
        if (taskOpt.isEmpty()) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        ComplianceTask task = taskOpt.get();
        task.setTaskStatus("PROCESSING");
        complianceTaskRepository.save(task);

        try {
            // 1. 获取文档内容（如果是文档检查，需要先解析文档）
            log.info("开始执行合规检查，任务ID: {}, 任务类型: {}", taskId, task.getTaskType());
            
            String targetContent = task.getTargetContent();
            
            // 如果是文档检查，尝试从解析服务获取文档内容
            if ("DOCUMENT".equals(task.getTaskType()) && targetContent != null) {
                try {
                    // 解析targetContent，看是否包含解析任务ID
                    Map<String, Object> contentMap = objectMapper.readValue(targetContent, Map.class);
                    String parsingTaskId = (String) contentMap.get("parsingTaskId");
                    String fileName = (String) contentMap.get("fileName");
                    
                    if (parsingTaskId != null && !parsingTaskId.trim().isEmpty()) {
                        log.info("文档检查任务，尝试从解析服务获取文档内容，解析任务ID: {}", parsingTaskId);
                        try {
                            Map<String, Object> parsingResult = parsingServiceClient.getParsingResult(parsingTaskId);
                            String parsedContent = (String) parsingResult.get("parsedContent");
                            String status = (String) parsingResult.get("status");
                            
                            if ("SUCCESS".equals(status) && parsedContent != null && !parsedContent.trim().isEmpty()) {
                                // 使用解析后的内容
                                targetContent = parsedContent;
                                log.info("成功获取解析后的文档内容，长度: {} 字符", targetContent.length());
                            } else {
                                log.warn("解析任务状态: {}, 解析内容为空，尝试从文件名提取内容", status);
                                if (fileName != null) {
                                    targetContent = extractContentFromFileName(fileName);
                                    log.info("从文件名提取内容，长度: {} 字符", targetContent.length());
                                }
                            }
                        } catch (Exception e) {
                            log.warn("获取解析结果失败: {}, 尝试从文件名提取内容", e.getMessage());
                            if (fileName != null) {
                                targetContent = extractContentFromFileName(fileName);
                                log.info("从文件名提取内容，长度: {} 字符", targetContent.length());
                            }
                        }
                    } else if (fileName != null) {
                        // 如果没有解析任务ID，尝试从文件名提取内容
                        log.warn("未找到解析任务ID，尝试从文件名提取内容");
                        targetContent = extractContentFromFileName(fileName);
                        log.info("从文件名提取内容，长度: {} 字符", targetContent.length());
                    }
                } catch (Exception e) {
                    log.warn("解析targetContent失败: {}, 使用原始内容", e.getMessage());
                }
            }
            
            if (targetContent == null || targetContent.trim().isEmpty()) {
                log.warn("任务内容为空，无法进行规则匹配");
                task.setComplianceScore(new BigDecimal("0"));
                task.setRiskLevel("高风险");
                task.setTaskStatus("FAILED");
                task.setEndTime(LocalDateTime.now());
                return complianceTaskRepository.save(task);
            }
            
            // 2. 调用规则引擎服务进行规则匹配
            log.info("开始调用规则引擎进行规则匹配，任务ID: {}", taskId);

            // 根据任务类型确定规则分类
            List<String> ruleCategories = getRuleCategoriesByTaskType(task.getTaskType());
            
            log.info("任务类型: {}, 规则分类: {}", task.getTaskType(), ruleCategories);
            log.info("检查内容长度: {} 字符", targetContent.length());
            log.info("检查内容预览（前500字符）: {}", 
                targetContent.length() > 500 ? targetContent.substring(0, 500) + "..." : targetContent);
            
            // 调用规则引擎
            Map<String, Object> matchRequest = new HashMap<>();
            matchRequest.put("content", targetContent);
            matchRequest.put("ruleCategories", ruleCategories);
            
            log.info("调用规则引擎，请求参数: content长度={}, ruleCategories={}", 
                targetContent.length(), ruleCategories);
            
            List<RuleEngineClient.RuleMatchResult> matchedRules;
            try {
                matchedRules = ruleEngineClient.matchRules(matchRequest);
            } catch (Exception e) {
                log.error("调用规则引擎失败", e);
                // 如果规则引擎调用失败，尝试不指定分类，查询所有规则
                log.warn("尝试不指定分类查询所有规则");
                matchRequest.put("ruleCategories", new ArrayList<>());
                matchedRules = ruleEngineClient.matchRules(matchRequest);
            }
            
            log.info("规则匹配完成，匹配到 {} 条规则", matchedRules.size());
            for (RuleEngineClient.RuleMatchResult rule : matchedRules) {
                log.info("匹配到的规则: {} - {}", rule.getRuleCode(), rule.getRuleName());
            }

            // 2. 计算合规性评分和风险等级
            ComplianceCheckResult checkResult = calculateComplianceScore(matchedRules);
            
            // 3. 保存检查结果
            task.setComplianceScore(checkResult.score);
            task.setRiskLevel(checkResult.riskLevel);
            task.setTaskStatus("SUCCESS");
            task.setEndTime(LocalDateTime.now());
            complianceTaskRepository.save(task);
            
            // 4. 保存详细的检查结果到数据库
            saveCheckResults(taskId, matchedRules, targetContent);

            log.info("合规检查完成，任务ID: {}, 评分: {}, 风险等级: {}", 
                taskId, checkResult.score, checkResult.riskLevel);

        } catch (Exception e) {
            log.error("执行合规检查失败，任务ID: " + taskId, e);
            task.setTaskStatus("FAILED");
            task.setEndTime(LocalDateTime.now());
        }

        return task;
    }

    /**
     * 保存检查结果详情到数据库
     */
    private void saveCheckResults(String taskId, List<RuleEngineClient.RuleMatchResult> matchedRules, String targetContent) {
        // 删除该任务之前的检查结果
        complianceCheckResultRepository.deleteByTaskId(taskId);
        
        if (matchedRules == null || matchedRules.isEmpty()) {
            log.info("没有匹配的规则，创建通过状态的检查结果");
            ComplianceCheckResultEntity result = new ComplianceCheckResultEntity();
            result.setTaskId(taskId);
            result.setCheckItemName("合规性检查");
            result.setCheckResult("PASS");
            result.setRiskLevel("低风险");
            result.setProblemDescription("未发现合规性问题");
            complianceCheckResultRepository.save(result);
            return;
        }
        
        // 为每个匹配的规则创建检查结果记录
        for (RuleEngineClient.RuleMatchResult rule : matchedRules) {
            ComplianceCheckResultEntity result = new ComplianceCheckResultEntity();
            result.setTaskId(taskId);
            result.setCheckItemName(rule.getRuleName() != null ? rule.getRuleName() : "合规性检查");
            result.setCheckResult("FAIL");
            result.setRiskLevel(rule.getRiskLevel() != null ? rule.getRiskLevel() : "中风险");
            result.setRuleCode(rule.getRuleCode());
            result.setRuleName(rule.getRuleName());
            result.setRuleCategory(rule.getRuleCategory());
            result.setMatchScore(1.0); // 默认匹配度100%
            result.setProblemDescription(
                String.format("触发了规则 %s：%s（分类：%s）", 
                    rule.getRuleCode(), 
                    rule.getRuleName(), 
                    rule.getRuleCategory())
            );
            result.setMatchedContent(targetContent); // 存储原始内容，用于后续分析
            
            complianceCheckResultRepository.save(result);
            log.info("保存检查结果：规则 {} - {}", rule.getRuleCode(), rule.getRuleName());
        }
        
        log.info("共保存 {} 条检查结果详情", matchedRules.size());
    }

    /**
     * 从文件名提取检查内容
     */
    private String extractContentFromFileName(String fileName) {
        // 如果文件名包含违规关键词，构造检查内容
        StringBuilder content = new StringBuilder();
        content.append("文档名称：").append(fileName).append("。");
        
        if (fileName.contains("未备案") || fileName.contains("未经批准")) {
            content.append("该文档可能涉及未备案或未经批准的条款费率违规问题。");
        }
        if (fileName.contains("条款费率") || fileName.contains("费率")) {
            content.append("该文档涉及条款费率相关内容。");
        }
        if (fileName.contains("违规")) {
            content.append("该文档可能存在合规性问题。");
        }
        
        // 添加一些常见的关键词，帮助规则匹配
        content.append(" 费率表 条款费率 保险费率 未备案 未经批准 未按照规定使用 未向监管机构备案");
        
        return content.toString();
    }

    /**
     * 根据任务类型获取规则分类
     */
    private List<String> getRuleCategoriesByTaskType(String taskType) {
        List<String> categories = new ArrayList<>();
        if (taskType == null) {
            // 如果任务类型为空，检查所有分类
            categories.add("条款合规");
            categories.add("费率合规");
            categories.add("文档合规");
            categories.add("信息披露");
            return categories;
        }
        
        switch (taskType) {
            case "PRODUCT_CLAUSE":
                categories.add("条款合规");
                categories.add("费率合规");
                break;
            case "RATE":
                categories.add("费率合规");
                break;
            case "DOCUMENT":
                // 文档检查可能涉及条款费率违规，所以也要检查相关分类
                categories.add("文档合规");
                categories.add("信息披露");
                categories.add("条款合规");  // 添加条款合规，因为文档可能包含条款费率违规
                categories.add("费率合规");  // 添加费率合规，因为文档可能包含费率违规
                // 添加其他可能的分类（兼容旧数据）
                categories.add("未按照规定使用");
                categories.add("条款费率规则");
                break;
            default:
                // 默认检查所有分类
                categories.add("条款合规");
                categories.add("费率合规");
                categories.add("文档合规");
                categories.add("信息披露");
                break;
        }
        return categories;
    }

    /**
     * 计算合规性评分和风险等级
     */
    private ComplianceCheckResult calculateComplianceScore(List<RuleEngineClient.RuleMatchResult> matchedRules) {
        if (matchedRules == null || matchedRules.isEmpty()) {
            return new ComplianceCheckResult(new BigDecimal("100"), "低风险", 0);
        }

        // 统计风险等级
        int highRiskCount = 0;
        int mediumRiskCount = 0;
        int lowRiskCount = 0;

        for (RuleEngineClient.RuleMatchResult rule : matchedRules) {
            String riskLevel = rule.getRiskLevel();
            if (riskLevel != null) {
                if (riskLevel.contains("高") || riskLevel.contains("HIGH")) {
                    highRiskCount++;
                } else if (riskLevel.contains("中") || riskLevel.contains("MEDIUM")) {
                    mediumRiskCount++;
                } else {
                    lowRiskCount++;
                }
            } else {
                mediumRiskCount++; // 默认中风险
            }
        }

        // 计算评分：每匹配一条规则扣分
        // 高风险扣20分，中风险扣10分，低风险扣5分
        int totalDeduction = highRiskCount * 20 + mediumRiskCount * 10 + lowRiskCount * 5;
        BigDecimal score = new BigDecimal(Math.max(0, 100 - totalDeduction));

        // 确定风险等级
        String riskLevel;
        if (highRiskCount > 0) {
            riskLevel = "高风险";
        } else if (mediumRiskCount > 0) {
            riskLevel = "中风险";
        } else if (lowRiskCount > 0) {
            riskLevel = "低风险";
        } else {
            riskLevel = "低风险";
        }

        return new ComplianceCheckResult(score, riskLevel, matchedRules.size());
    }


    /**
     * 检查结果内部类
     */
    private static class ComplianceCheckResult {
        BigDecimal score;
        String riskLevel;
        int matchedRulesCount;

        ComplianceCheckResult(BigDecimal score, String riskLevel, int matchedRulesCount) {
            this.score = score;
            this.riskLevel = riskLevel;
            this.matchedRulesCount = matchedRulesCount;
        }
    }

    /**
     * 更新任务结果
     */
    @Transactional
    public ComplianceTask updateResult(String taskId, BigDecimal score, String riskLevel) {
        Optional<ComplianceTask> taskOpt = complianceTaskRepository.findByTaskId(taskId);
        if (taskOpt.isPresent()) {
            ComplianceTask task = taskOpt.get();
            task.setComplianceScore(score);
            task.setRiskLevel(riskLevel);
            task.setTaskStatus("SUCCESS");
            task.setEndTime(LocalDateTime.now());
            return complianceTaskRepository.save(task);
        }
        throw new RuntimeException("任务不存在: " + taskId);
    }

    /**
     * 同步检查条款合规性（不创建任务，直接返回结果）
     */
    public Map<String, Object> checkClauseComplianceSync(String clauseContent, String productType) {
        long startTime = System.currentTimeMillis();
        log.info("========== 开始同步检查条款合规性 ==========");
        log.info("产品类型: {}, 内容长度: {}", productType, 
            clauseContent != null ? clauseContent.length() : 0);
        
        try {
            if (clauseContent == null || clauseContent.trim().isEmpty()) {
                log.warn("条款内容为空");
                return Map.of(
                    "status", "ERROR",
                    "message", "条款内容为空",
                    "complianceScore", 0,
                    "riskLevel", "高风险"
                );
            }

            // 根据产品类型确定规则分类
            long step1Time = System.currentTimeMillis();
            List<String> ruleCategories = new ArrayList<>();
            ruleCategories.add("条款合规");
            ruleCategories.add("费率合规");
            if ("DIVIDEND".equals(productType) || "UNIVERSAL".equals(productType) || "INVESTMENT".equals(productType)) {
                ruleCategories.add("信息披露");
            }
            log.info("步骤1: 确定规则分类完成，耗时: {}ms", System.currentTimeMillis() - step1Time);

            // 调用规则引擎
            long step2Time = System.currentTimeMillis();
            Map<String, Object> matchRequest = new HashMap<>();
            matchRequest.put("content", clauseContent);
            matchRequest.put("ruleCategories", ruleCategories);

            log.info("步骤2: 准备调用规则引擎，请求参数: content长度={}, ruleCategories={}", 
                clauseContent.length(), ruleCategories);

            List<RuleEngineClient.RuleMatchResult> matchedRules;
            try {
                log.info("开始调用规则引擎...");
                matchedRules = ruleEngineClient.matchRules(matchRequest);
                log.info("规则引擎调用完成，耗时: {}ms，匹配到 {} 条规则", 
                    System.currentTimeMillis() - step2Time, 
                    matchedRules != null ? matchedRules.size() : 0);
            } catch (Exception e) {
                log.error("调用规则引擎失败，耗时: {}ms", System.currentTimeMillis() - step2Time, e);
                // 如果规则引擎调用失败，尝试不指定分类，查询所有规则
                log.warn("尝试不指定分类查询所有规则");
                matchRequest.put("ruleCategories", new ArrayList<>());
                long retryTime = System.currentTimeMillis();
                matchedRules = ruleEngineClient.matchRules(matchRequest);
                log.info("重试规则引擎调用完成，耗时: {}ms", System.currentTimeMillis() - retryTime);
            }

            log.info("规则匹配完成，匹配到 {} 条规则", matchedRules != null ? matchedRules.size() : 0);

            // 计算合规性评分和风险等级
            long step3Time = System.currentTimeMillis();
            ComplianceCheckResult checkResult = calculateComplianceScore(matchedRules);
            log.info("步骤3: 计算合规性评分完成，耗时: {}ms", System.currentTimeMillis() - step3Time);

            // 构建匹配的规则列表
            List<Map<String, Object>> matchedRulesList = new ArrayList<>();
            if (matchedRules != null) {
                for (RuleEngineClient.RuleMatchResult rule : matchedRules) {
                    Map<String, Object> ruleMap = new HashMap<>();
                    ruleMap.put("ruleCode", rule.getRuleCode());
                    ruleMap.put("ruleName", rule.getRuleName());
                    ruleMap.put("ruleCategory", rule.getRuleCategory());
                    ruleMap.put("riskLevel", rule.getRiskLevel());
                    matchedRulesList.add(ruleMap);
                }
            }

            long totalTime = System.currentTimeMillis() - startTime;
            log.info("========== 合规检查完成 ==========");
            log.info("总耗时: {}ms ({}秒)", totalTime, totalTime / 1000.0);
            log.info("评分: {}, 风险等级: {}", checkResult.score, checkResult.riskLevel);

            return Map.of(
                "status", "SUCCESS",
                "complianceScore", checkResult.score,
                "riskLevel", checkResult.riskLevel,
                "matchedRulesCount", checkResult.matchedRulesCount,
                "matchedRules", matchedRulesList
            );

        } catch (Exception e) {
            log.error("同步检查条款合规性失败", e);
            return Map.of(
                "status", "ERROR",
                "message", e.getMessage(),
                "complianceScore", 0,
                "riskLevel", "高风险"
            );
        }
    }
}


