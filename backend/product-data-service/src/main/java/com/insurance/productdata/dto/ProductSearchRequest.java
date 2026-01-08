package com.insurance.productdata.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 产品搜索请求DTO
 */
@Data
public class ProductSearchRequest {
    private String keyword; // 关键词搜索（产品名称、产品代码）
    private String productType; // 产品类型（DIVIDEND、UNIVERSAL、INVESTMENT）
    private Long companyId; // 保险公司ID
    private String status; // 产品状态
    private LocalDate startDate; // 上市开始日期
    private LocalDate endDate; // 上市结束日期
    private Integer page = 0;
    private Integer size = 20;
    private String sortBy = "launchDate"; // 排序字段
    private String sortOrder = "DESC"; // 排序方向（ASC、DESC）
}

