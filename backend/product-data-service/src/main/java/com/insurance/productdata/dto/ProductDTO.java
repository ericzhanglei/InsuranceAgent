package com.insurance.productdata.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 产品信息DTO
 */
@Data
public class ProductDTO {
    private Long id;
    private String productCode;
    private String productName;
    private Long companyId;
    private String companyName;
    private String companyCode;
    private String productType;
    private String productCategory;
    private String approvalNumber;
    private LocalDate approvalDate;
    private LocalDate launchDate;
    private String status;
    private BigDecimal minPremium;
    private BigDecimal maxPremium;
    private BigDecimal minCoverage;
    private BigDecimal maxCoverage;
    private String paymentPeriod;
    private String coveragePeriod;
    private String ageRange;
    private String productDescription;
    private String dividendType; // 分红方式：现金分红、增额分红
    private String dataSource;
    private Integer dataVersion;
    
    // 分红险收益信息（最新年份）
    private Integer latestYear;
    private BigDecimal latestDividendRate;
    private BigDecimal latestDividendRealizationRate; // 最新年份的红利实现率
    private BigDecimal latestYieldRate;
    private BigDecimal cumulativeDividendRate; // 累计红利实现率（自起始年份起累计）
    
    // 所有年份的收益信息
    private List<DividendBenefitDTO> benefits;
}

