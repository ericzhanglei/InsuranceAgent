package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "clause_review_records")
@Data
public class ClauseReviewRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "clause_id", nullable = false, length = 100)
    private String clauseId;
    
    @Column(name = "review_stage", nullable = false, length = 50)
    private String reviewStage; // PRODUCT_MANAGER, COMPLIANCE, LEGAL
    
    @Column(name = "reviewer", nullable = false, length = 100)
    private String reviewer;
    
    @Column(name = "review_status", nullable = false, length = 20)
    private String reviewStatus; // APPROVED, REJECTED, PENDING
    
    @Column(name = "review_comment", columnDefinition = "TEXT")
    private String reviewComment;
    
    @Column(name = "review_time", nullable = false, updatable = false)
    private LocalDateTime reviewTime = LocalDateTime.now();
}

