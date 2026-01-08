package com.insurance.clausegeneration.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ClauseGenerationResponse {
    
    private String clauseId;
    private String productType;
    private String productName;
    private String productCode;
    private String insuranceCompany;
    private String clauseContent;
    private String benefitDemo; // JSON格式
    private String riskPrompt;
    private String riskQuestionnaire; // JSON格式
    private Map<String, Object> complianceCheckResult;
    private String version;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generateTime;
}

