package com.insurance.compliance.service;

import com.insurance.compliance.dto.CheckResultDetail;
import com.insurance.compliance.dto.ComplianceCheckResult;
import com.insurance.compliance.entity.ComplianceCheckResultEntity;
import com.insurance.compliance.entity.ComplianceTask;
import com.insurance.compliance.repository.ComplianceCheckResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 合规检查结果服务
 * 负责聚合检查结果数据，用于生成报告
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ComplianceResultService {

    private final ComplianceService complianceService;
    private final ComplianceCheckResultRepository complianceCheckResultRepository;

    /**
     * 获取完整的检查结果（用于报告生成）
     */
    public ComplianceCheckResult getFullCheckResult(String taskId) {
        Optional<ComplianceTask> taskOpt = complianceService.findByTaskId(taskId);
        if (taskOpt.isEmpty()) {
            throw new RuntimeException("Task not found: " + taskId);
        }

        ComplianceTask task = taskOpt.get();
        ComplianceCheckResult result = new ComplianceCheckResult();
        
        result.setTaskId(task.getTaskId());
        result.setTaskType(task.getTaskType());
        result.setTargetName(task.getTargetId()); // 使用targetId作为名称
        result.setComplianceScore(task.getComplianceScore());
        result.setRiskLevel(task.getRiskLevel());
        result.setCheckTime(task.getEndTime() != null ? task.getEndTime() : task.getStartTime());
        
        // 计算检查耗时
        if (task.getStartTime() != null && task.getEndTime() != null) {
            Duration duration = Duration.between(task.getStartTime(), task.getEndTime());
            result.setCheckDuration(duration.getSeconds());
        }

        // 生成检查结果详情列表
        // 从数据库中查询检查结果详情
        List<ComplianceCheckResultEntity> checkResultEntities = complianceCheckResultRepository.findByTaskId(taskId);
        
        List<CheckResultDetail> checkResults = new ArrayList<>();
        
        // 统计风险分布
        int highRiskCount = 0;
        int mediumRiskCount = 0;
        int lowRiskCount = 0;
        int passCount = 0;
        
        if (checkResultEntities != null && !checkResultEntities.isEmpty()) {
            for (ComplianceCheckResultEntity entity : checkResultEntities) {
                CheckResultDetail detail = convertToDetail(entity);
                checkResults.add(detail);
                
                // 统计风险分布
                if ("PASS".equals(entity.getCheckResult())) {
                    passCount++;
                } else {
                    String riskLevel = entity.getRiskLevel();
                    if (riskLevel != null) {
                        if (riskLevel.contains("高")) {
                            highRiskCount++;
                        } else if (riskLevel.contains("中")) {
                            mediumRiskCount++;
                        } else {
                            lowRiskCount++;
                        }
                    }
                }
            }
        } else {
            // 如果没有检查结果详情，创建一个默认的
            if (task.getComplianceScore() != null && task.getComplianceScore().compareTo(new BigDecimal("100")) < 0) {
                CheckResultDetail detail = new CheckResultDetail();
                detail.setCheckItemName("合规性检查");
                detail.setCheckResult("不通过");
                detail.setRiskLevel(task.getRiskLevel() != null ? task.getRiskLevel() : "中风险");
                detail.setProblemDescription("检测到合规性问题，请查看详细报告。");
                checkResults.add(detail);
            }
        }
        
        // 生成风险分布统计
        ComplianceCheckResult.RiskDistribution riskDist = new ComplianceCheckResult.RiskDistribution();
        riskDist.setHighRiskCount(highRiskCount);
        riskDist.setMediumRiskCount(mediumRiskCount);
        riskDist.setLowRiskCount(lowRiskCount);
        riskDist.setPassCount(passCount);
        result.setRiskDistribution(riskDist);

        result.setCheckResults(checkResults);

        return result;
    }

    /**
     * 将实体转换为DTO
     */
    private CheckResultDetail convertToDetail(ComplianceCheckResultEntity entity) {
        CheckResultDetail detail = new CheckResultDetail();
        detail.setCheckItemName(entity.getCheckItemName());
        detail.setCheckResult(entity.getCheckResult());
        detail.setRiskLevel(entity.getRiskLevel());
        detail.setProblemDescription(entity.getProblemDescription());
        
        // 创建匹配规则信息
        if (entity.getRuleCode() != null) {
            CheckResultDetail.MatchedRule matchedRule = new CheckResultDetail.MatchedRule();
            matchedRule.setRuleCode(entity.getRuleCode());
            matchedRule.setRuleName(entity.getRuleName());
            matchedRule.setRuleCategory(entity.getRuleCategory());
            matchedRule.setMatchScore(entity.getMatchScore());
            
            List<CheckResultDetail.MatchedRule> matchedRules = new ArrayList<>();
            matchedRules.add(matchedRule);
            detail.setMatchedRules(matchedRules);
        }
        
        // TODO: 解析JSON格式的法规依据和改进建议
        // 可以使用Jackson或Gson解析legalBasis和improvementSuggestions字段
        
        return detail;
    }
}

