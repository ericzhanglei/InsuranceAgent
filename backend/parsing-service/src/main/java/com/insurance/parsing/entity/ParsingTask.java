package com.insurance.parsing.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 文档解析任务实体
 */
@Entity
@Table(name = "parsing_tasks")
@Data
@EntityListeners(AuditingEntityListener.class)
public class ParsingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", unique = true, nullable = false, length = 64)
    private String taskId;

    @Column(name = "file_name", length = 256)
    private String fileName;

    @Column(name = "file_path", length = 512)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_format", length = 32)
    private String fileFormat; // PDF、Word、Excel等

    @Column(name = "parse_type", length = 32)
    private String parseType; // full, article, penalty

    @Column(name = "task_status", length = 32)
    private String taskStatus = "PENDING"; // PENDING、PROCESSING、SUCCESS、FAILED

    @Column(name = "parsed_content", columnDefinition = "TEXT")
    private String parsedContent; // JSON格式的解析结果

    @Column(name = "quality_score")
    private Double qualityScore; // 解析质量评分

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


