package com.insurance.regulation.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 法规文档实体
 */
@Entity
@Table(name = "regulation_documents")
@Data
@EntityListeners(AuditingEntityListener.class)
public class RegulationDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "regulation_name", nullable = false, length = 256)
    private String regulationName;

    @Column(name = "regulation_type", length = 64)
    private String regulationType; // 法律、行政法规、部门规章、监管规定

    @Column(name = "publish_org", length = 128)
    private String publishOrg;

    @Column(name = "publish_date")
    private LocalDate publishDate;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "regulation_no", length = 128)
    private String regulationNo; // 法规文号

    @Column(name = "file_path", length = 512)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_format", length = 32)
    private String fileFormat; // PDF、Word等

    @Column(name = "version", length = 32)
    private String version;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE"; // ACTIVE、INACTIVE、DELETED

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}


