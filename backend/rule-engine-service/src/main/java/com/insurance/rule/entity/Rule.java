package com.insurance.rule.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 规则实体
 */
@Entity
@Table(name = "rules", indexes = {
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_category_status", columnList = "rule_category,status"),
    @Index(name = "idx_rule_code", columnList = "rule_code")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_code", unique = true, nullable = false, length = 64)
    private String ruleCode;

    @Column(name = "rule_name", nullable = false, length = 256)
    private String ruleName;

    @Column(name = "rule_category", length = 64)
    private String ruleCategory; // 条款费率规则、销售行为规则、数据真实性规则

    @Column(name = "rule_type", length = 32)
    private String ruleType; // 禁止性、义务性、处罚性

    @Column(name = "rule_content", columnDefinition = "TEXT")
    private String ruleContent;

    @Column(name = "rule_expression", columnDefinition = "TEXT")
    private String ruleExpression; // 规则表达式

    @Column(name = "risk_level", length = 32)
    private String riskLevel; // 高风险、中风险、低风险

    @Column(name = "priority")
    private Integer priority = 0;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE"; // ACTIVE、INACTIVE

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "version", length = 32)
    private String version;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}


