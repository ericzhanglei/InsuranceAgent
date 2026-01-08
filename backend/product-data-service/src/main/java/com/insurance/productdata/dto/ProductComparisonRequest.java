package com.insurance.productdata.dto;

import lombok.Data;

import java.util.List;

/**
 * 产品对比请求DTO
 */
@Data
public class ProductComparisonRequest {
    private List<Long> productIds; // 要对比的产品ID列表
    private String comparisonType; // 对比类型（BENEFIT收益、RATE费率、CLAUSE条款、ALL全部）
}

