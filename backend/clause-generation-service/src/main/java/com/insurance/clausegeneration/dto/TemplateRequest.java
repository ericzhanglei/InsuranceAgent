package com.insurance.clausegeneration.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class TemplateRequest {
    
    @NotBlank(message = "模板名称不能为空")
    private String templateName;
    
    @NotBlank(message = "产品类型不能为空")
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    private String templateStructure; // JSON格式
    
    private String description;
    
    private String status = "ACTIVE"; // ACTIVE, INACTIVE
    
    private String createdBy;
}

