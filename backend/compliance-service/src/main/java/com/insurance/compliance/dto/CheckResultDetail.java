package com.insurance.compliance.dto;

import lombok.Data;
import java.util.List;

/**
 * 检查结果详情DTO
 */
@Data
public class CheckResultDetail {
    
    /**
     * 检查项名称
     */
    private String checkItemName;
    
    /**
     * 检查结果（PASS/FAIL）
     */
    private String checkResult;
    
    /**
     * 风险等级（高风险/中风险/低风险）
     */
    private String riskLevel;
    
    /**
     * 问题描述
     */
    private String problemDescription;
    
    /**
     * 匹配的规则列表
     */
    private List<MatchedRule> matchedRules;
    
    /**
     * 改进建议
     */
    private List<String> improvementSuggestions;
    
    /**
     * 法规依据
     */
    private List<String> legalBasis;
    
    /**
     * 匹配位置信息
     */
    private List<MatchPosition> matchPositions;
    
    /**
     * 匹配的规则信息
     */
    @Data
    public static class MatchedRule {
        private String ruleCode;
        private String ruleName;
        private String ruleCategory;
        private Double matchScore;
    }
    
    /**
     * 匹配位置信息
     */
    @Data
    public static class MatchPosition {
        private String paragraph;
        private Integer lineNumber;
        private Double matchScore;
        private List<String> matchedKeywords;
    }
}

