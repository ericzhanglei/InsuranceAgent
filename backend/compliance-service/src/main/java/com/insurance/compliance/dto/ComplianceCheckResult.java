package com.insurance.compliance.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 合规检查结果DTO
 */
@Data
public class ComplianceCheckResult {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 任务类型
     */
    private String taskType;
    
    /**
     * 检查对象名称
     */
    private String targetName;
    
    /**
     * 合规性总评分
     */
    private BigDecimal complianceScore;
    
    /**
     * 风险等级
     */
    private String riskLevel;
    
    /**
     * 风险分布统计
     */
    private RiskDistribution riskDistribution;
    
    /**
     * 检查项结果列表
     */
    private List<CheckResultDetail> checkResults;
    
    /**
     * 检查时间
     */
    private LocalDateTime checkTime;
    
    /**
     * 检查耗时（秒）
     */
    private Long checkDuration;
    
    /**
     * 检查人员
     */
    private String checkerName;
    
    /**
     * 风险分布统计
     */
    @Data
    public static class RiskDistribution {
        private Integer highRiskCount;
        private Integer mediumRiskCount;
        private Integer lowRiskCount;
        private Integer passCount;
    }
}

