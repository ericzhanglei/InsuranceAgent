package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "generated_clauses")
@Data
public class GeneratedClause {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "clause_id", nullable = false, unique = true, length = 100)
    private String clauseId; // UUID
    
    @Column(name = "product_type", nullable = false, length = 50)
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;
    
    @Column(name = "product_code", length = 100)
    private String productCode;
    
    @Column(name = "insurance_company", length = 100)
    private String insuranceCompany;
    
    @Column(name = "template_id")
    private Long templateId;
    
    @Column(name = "reference_product_id")
    private Long referenceProductId; // 从产品数据服务获取的产品ID
    
    @Column(name = "input_parameters", columnDefinition = "TEXT")
    private String inputParameters; // JSON格式
    
    @Column(name = "clause_content", columnDefinition = "LONGTEXT")
    private String clauseContent;
    
    @Column(name = "benefit_demo", columnDefinition = "TEXT")
    private String benefitDemo; // JSON格式
    
    @Column(name = "risk_prompt", columnDefinition = "TEXT")
    private String riskPrompt;
    
    @Column(name = "risk_questionnaire", columnDefinition = "TEXT")
    private String riskQuestionnaire; // JSON格式
    
    @Column(name = "compliance_check_result", columnDefinition = "TEXT")
    private String complianceCheckResult; // JSON格式
    
    @Column(name = "version", nullable = false, length = 20)
    private String version = "V1.0";
    
    @Column(name = "status", nullable = false, length = 20)
    private String status = "DRAFT"; // DRAFT, PENDING_REVIEW, REVIEWED, PUBLISHED
    
    @Column(name = "generate_time", nullable = false, updatable = false)
    private LocalDateTime generateTime = LocalDateTime.now();
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime = LocalDateTime.now();
    
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime = LocalDateTime.now();
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}

