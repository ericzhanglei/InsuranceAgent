package com.insurance.compliance.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 合规检查任务实体
 */
@Entity
@Table(name = "compliance_tasks")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ComplianceTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", unique = true, nullable = false, length = 64)
    private String taskId;

    @Column(name = "task_type", nullable = false, length = 32)
    private String taskType; // PRODUCT_CLAUSE, RATE, DOCUMENT

    @Column(name = "target_type", length = 32)
    private String targetType;

    @Column(name = "target_id", length = 64)
    private String targetId;

    @Column(name = "target_content", columnDefinition = "TEXT")
    private String targetContent;

    @Column(name = "task_status", length = 32)
    private String taskStatus = "PENDING"; // PENDING、PROCESSING、SUCCESS、FAILED

    @Column(name = "compliance_score", precision = 5, scale = 2)
    private BigDecimal complianceScore;

    @Column(name = "risk_level", length = 32)
    private String riskLevel; // 高风险、中风险、低风险

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}


