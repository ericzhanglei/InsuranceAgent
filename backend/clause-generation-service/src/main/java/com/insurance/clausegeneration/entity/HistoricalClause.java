package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "historical_clauses")
@Data
public class HistoricalClause {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_type", nullable = false, length = 50)
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    @Column(name = "insurance_company", nullable = false, length = 100)
    private String insuranceCompany;
    
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;
    
    @Column(name = "product_code", length = 100)
    private String productCode;
    
    @Column(name = "version", nullable = false, length = 20)
    private String version;
    
    @Column(name = "release_date")
    private LocalDate releaseDate;
    
    @Column(name = "filing_number", length = 100)
    private String filingNumber;
    
    @Column(name = "key_elements", columnDefinition = "TEXT")
    private String keyElements; // JSON格式
    
    @Column(name = "clause_content", columnDefinition = "LONGTEXT")
    private String clauseContent;
    
    @Column(name = "benefit_demo", columnDefinition = "TEXT")
    private String benefitDemo; // JSON格式
    
    @Column(name = "risk_prompt", columnDefinition = "TEXT")
    private String riskPrompt;
    
    @Column(name = "risk_questionnaire", columnDefinition = "TEXT")
    private String riskQuestionnaire; // JSON格式
    
    @Column(name = "file_path", length = 500)
    private String filePath;
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime = LocalDateTime.now();
    
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime = LocalDateTime.now();
    
    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}

