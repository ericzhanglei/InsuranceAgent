package com.insurance.productdata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 保险产品基本信息实体（通用表，支持所有产品类型）
 */
@Entity
@Table(name = "insurance_products", indexes = {
    @Index(name = "idx_product_code", columnList = "product_code"),
    @Index(name = "idx_company_id", columnList = "company_id"),
    @Index(name = "idx_product_type", columnList = "product_type"),
    @Index(name = "idx_launch_date", columnList = "launch_date"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_company_type", columnList = "company_id,product_type")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class InsuranceProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_code", unique = true, nullable = false, length = 64)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 256)
    private String productName;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    // 注释掉 EAGER 加载，避免在 Page.map() 时出现懒加载异常
    // 改为在 ProductMapper 中通过 companyRepository.findById 显式加载
    // @ManyToOne(fetch = FetchType.EAGER)
    // @JoinColumn(name = "company_id", insertable = false, updatable = false)
    // private InsuranceCompany company;

    @Column(name = "product_type", nullable = false, length = 32)
    private String productType; // DIVIDEND分红险、UNIVERSAL万能险、INVESTMENT投连险

    @Column(name = "product_category", length = 64)
    private String productCategory;

    @Column(name = "approval_number", length = 128)
    private String approvalNumber;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "launch_date")
    private LocalDate launchDate;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE"; // ACTIVE、INACTIVE、DISCONTINUED

    @Column(name = "min_premium", precision = 15, scale = 2)
    private BigDecimal minPremium;

    @Column(name = "max_premium", precision = 15, scale = 2)
    private BigDecimal maxPremium;

    @Column(name = "min_coverage", precision = 15, scale = 2)
    private BigDecimal minCoverage;

    @Column(name = "max_coverage", precision = 15, scale = 2)
    private BigDecimal maxCoverage;

    @Column(name = "payment_period", length = 64)
    private String paymentPeriod; // 缴费期

    @Column(name = "coverage_period", length = 64)
    private String coveragePeriod; // 保障期

    @Column(name = "age_range", length = 64)
    private String ageRange; // 投保年龄范围

    @Column(name = "dividend_type", length = 32)
    private String dividendType; // 分红方式：现金分红、增额分红

    @Column(name = "product_description", columnDefinition = "TEXT")
    private String productDescription;

    @Column(name = "data_source", length = 64)
    private String dataSource; // MANUAL、API、IMPORT

    @Column(name = "data_version")
    private Integer dataVersion = 1;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

