package com.insurance.productdata.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 保险公司实体
 */
@Entity
@Table(name = "insurance_companies", indexes = {
    @Index(name = "idx_company_code", columnList = "company_code"),
    @Index(name = "idx_company_name", columnList = "company_name"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class InsuranceCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_code", unique = true, nullable = false, length = 64)
    private String companyCode;

    @Column(name = "company_name", nullable = false, length = 256)
    private String companyName;

    @Column(name = "company_type", length = 32)
    private String companyType; // 寿险、财险、综合

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "status", length = 32)
    private String status = "ACTIVE"; // ACTIVE、INACTIVE

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

