package com.insurance.productdata.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 产品对比结果DTO
 */
@Data
public class ProductComparisonResult {
    private List<ProductDTO> products; // 对比的产品列表
    private Map<String, Object> benefitComparison; // 收益对比数据
    private Map<String, Object> rateComparison; // 费率对比数据
    private Map<String, Object> clauseComparison; // 条款对比数据
}

