package com.insurance.compliance.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 合规检查结果详情实体
 * 存储每个检查项的详细结果
 */
@Entity
@Table(name = "compliance_check_results", indexes = {
    @Index(name = "idx_task_id", columnList = "task_id"),
    @Index(name = "idx_rule_code", columnList = "rule_code")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class ComplianceCheckResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的任务ID
     */
    @Column(name = "task_id", nullable = false, length = 64)
    private String taskId;

    /**
     * 检查项名称
     */
    @Column(name = "check_item_name", length = 256)
    private String checkItemName;

    /**
     * 检查结果（通过/不通过）
     */
    @Column(name = "check_result", length = 32)
    private String checkResult; // PASS, FAIL

    /**
     * 风险等级
     */
    @Column(name = "risk_level", length = 32)
    private String riskLevel; // 高风险、中风险、低风险

    /**
     * 匹配的规则编码
     */
    @Column(name = "rule_code", length = 64)
    private String ruleCode;

    /**
     * 匹配的规则名称
     */
    @Column(name = "rule_name", length = 256)
    private String ruleName;

    /**
     * 规则分类
     */
    @Column(name = "rule_category", length = 64)
    private String ruleCategory;

    /**
     * 匹配度（0-1）
     */
    @Column(name = "match_score")
    private Double matchScore;

    /**
     * 问题描述
     */
    @Column(name = "problem_description", columnDefinition = "TEXT")
    private String problemDescription;

    /**
     * 匹配的内容（触发规则的文本片段）
     */
    @Column(name = "matched_content", columnDefinition = "TEXT")
    private String matchedContent;

    /**
     * 法规依据（JSON数组格式）
     */
    @Column(name = "legal_basis", columnDefinition = "TEXT")
    private String legalBasis; // JSON格式存储法规依据列表

    /**
     * 改进建议（JSON数组格式）
     */
    @Column(name = "improvement_suggestions", columnDefinition = "TEXT")
    private String improvementSuggestions; // JSON格式存储改进建议列表

    /**
     * 匹配位置信息（JSON格式）
     */
    @Column(name = "match_positions", columnDefinition = "TEXT")
    private String matchPositions; // JSON格式存储匹配位置信息

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}


