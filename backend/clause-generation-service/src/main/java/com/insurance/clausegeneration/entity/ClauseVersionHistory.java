package com.insurance.clausegeneration.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "clause_version_history")
@Data
public class ClauseVersionHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "clause_id", nullable = false, length = 100)
    private String clauseId;
    
    @Column(name = "version", nullable = false, length = 20)
    private String version;
    
    @Column(name = "clause_content", columnDefinition = "LONGTEXT")
    private String clauseContent;
    
    @Column(name = "change_summary", columnDefinition = "TEXT")
    private String changeSummary;
    
    @Column(name = "change_details", columnDefinition = "TEXT")
    private String changeDetails; // JSON格式
    
    @Column(name = "changed_by", length = 100)
    private String changedBy;
    
    @Column(name = "change_time", nullable = false, updatable = false)
    private LocalDateTime changeTime = LocalDateTime.now();
}

