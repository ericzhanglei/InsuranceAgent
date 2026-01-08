package com.insurance.productdata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分红险产品收益信息实体
 */
@Entity
@Table(name = "dividend_product_benefits", indexes = {
    @Index(name = "idx_product_id", columnList = "product_id"),
    @Index(name = "idx_year", columnList = "year"),
    @Index(name = "idx_product_year", columnList = "product_id,year")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class DividendProductBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private InsuranceProduct product;

    @Column(name = "year")
    private Integer year; // 年份，累计值可以为null

    @Column(name = "dividend_rate", precision = 10, scale = 6)
    private BigDecimal dividendRate; // 分红率（%）

    @Column(name = "dividend_realization_rate", precision = 10, scale = 6)
    private BigDecimal dividendRealizationRate; // 红利实现率（%）

    @Column(name = "cumulative_dividend_rate", precision = 10, scale = 6)
    private BigDecimal cumulativeDividendRate; // 累计红利实现率（%），自起始年份起累计

    @Column(name = "dividend_amount", precision = 15, scale = 2)
    private BigDecimal dividendAmount; // 分红金额

    @Column(name = "yield_rate", precision = 10, scale = 6)
    private BigDecimal yieldRate; // 收益率（%）

    @Column(name = "cash_value", precision = 15, scale = 2)
    private BigDecimal cashValue; // 现金价值

    @Column(name = "surrender_value", precision = 15, scale = 2)
    private BigDecimal surrenderValue; // 退保价值

    @Column(name = "data_source", length = 64)
    private String dataSource;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

