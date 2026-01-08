package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "parameter_configs")
@Data
public class ParameterConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_type", nullable = false, length = 50)
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    @Column(name = "parameter_name", nullable = false, length = 100)
    private String parameterName;
    
    @Column(name = "parameter_value", columnDefinition = "TEXT")
    private String parameterValue; // JSON格式
    
    @Column(name = "parameter_type", nullable = false, length = 50)
    private String parameterType; // BASIC_INFO, PRODUCT_PARAM, COVERAGE, BENEFIT_DEMO
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "validation_rule", columnDefinition = "TEXT")
    private String validationRule; // JSON格式
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime = LocalDateTime.now();
    
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime = LocalDateTime.now();
    
    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}

