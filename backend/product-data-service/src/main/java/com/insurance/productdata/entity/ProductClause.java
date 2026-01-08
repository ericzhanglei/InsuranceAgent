package com.insurance.productdata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 产品条款信息实体
 */
@Entity
@Table(name = "product_clauses", indexes = {
    @Index(name = "idx_product_id", columnList = "product_id"),
    @Index(name = "idx_clause_type", columnList = "clause_type")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class ProductClause {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private InsuranceProduct product;

    @Column(name = "clause_type", length = 32)
    private String clauseType; // COVERAGE保障、EXCLUSION免除、SPECIAL特殊约定

    @Column(name = "clause_title", length = 256)
    private String clauseTitle;

    @Column(name = "clause_content", columnDefinition = "TEXT")
    private String clauseContent;

    @Column(name = "clause_order")
    private Integer clauseOrder;

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

