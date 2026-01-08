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
 * 产品费率实体（通用费率信息）
 */
@Entity
@Table(name = "product_rates", indexes = {
    @Index(name = "idx_product_id", columnList = "product_id"),
    @Index(name = "idx_rate_type", columnList = "rate_type"),
    @Index(name = "idx_effective_date", columnList = "effective_date")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class ProductRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private InsuranceProduct product;

    @Column(name = "rate_type", nullable = false, length = 32)
    private String rateType; // PREMIUM保费、COMMISSION佣金、SURRENDER退保、LOAN贷款

    @Column(name = "age")
    private Integer age;

    @Column(name = "gender", length = 8)
    private String gender; // MALE、FEMALE、UNISEX

    @Column(name = "coverage_amount", precision = 15, scale = 2)
    private BigDecimal coverageAmount; // 保额

    @Column(name = "premium_amount", precision = 15, scale = 2)
    private BigDecimal premiumAmount; // 保费

    @Column(name = "rate_value", precision = 10, scale = 6)
    private BigDecimal rateValue; // 费率值

    @Column(name = "rate_unit", length = 32)
    private String rateUnit; // PER_THOUSAND每千元、PERCENT百分比

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

