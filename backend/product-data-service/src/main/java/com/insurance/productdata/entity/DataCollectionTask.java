package com.insurance.productdata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据采集任务实体
 */
@Entity
@Table(name = "data_collection_tasks", indexes = {
    @Index(name = "idx_task_id", columnList = "task_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_task_type", columnList = "task_type"),
    @Index(name = "idx_create_time", columnList = "create_time")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class DataCollectionTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", unique = true, nullable = false, length = 64)
    private String taskId;

    @Column(name = "task_name", length = 256)
    private String taskName;

    @Column(name = "task_type", nullable = false, length = 32)
    private String taskType; // MANUAL手动、API、IMPORT导入

    @Column(name = "product_type", length = 32)
    private String productType; // DIVIDEND、UNIVERSAL、INVESTMENT

    @Column(name = "data_source", length = 128)
    private String dataSource;

    @Column(name = "status", length = 32)
    private String status = "PENDING"; // PENDING、PROCESSING、SUCCESS、FAILED

    @Column(name = "total_count")
    private Integer totalCount = 0;

    @Column(name = "success_count")
    private Integer successCount = 0;

    @Column(name = "failed_count")
    private Integer failedCount = 0;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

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

