package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "clause_templates")
@Data
public class ClauseTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "template_name", nullable = false, length = 200)
    private String templateName;
    
    @Column(name = "product_type", nullable = false, length = 50)
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    @Column(name = "template_structure", columnDefinition = "TEXT")
    private String templateStructure; // JSON格式
    
    @Column(name = "version", nullable = false, length = 20)
    private String version = "V1.0";
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE
    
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

