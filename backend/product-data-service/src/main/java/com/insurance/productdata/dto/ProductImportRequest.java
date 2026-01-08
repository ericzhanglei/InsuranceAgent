package com.insurance.productdata.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 产品导入请求DTO
 */
@Data
public class ProductImportRequest {
    private String taskName;
    private String productType; // DIVIDEND、UNIVERSAL、INVESTMENT
    private String dataSource; // MANUAL、API、IMPORT
    private List<Map<String, Object>> products; // 产品数据列表（JSON格式）
}

