package com.insurance.productdata.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分红险收益信息DTO
 */
@Data
public class DividendBenefitDTO {
    private Integer year;
    private BigDecimal dividendRate; // 分红率
    private BigDecimal dividendRealizationRate; // 红利实现率（当年度）
    private BigDecimal cumulativeDividendRate; // 累计红利实现率
    private BigDecimal yieldRate; // 收益率
}

