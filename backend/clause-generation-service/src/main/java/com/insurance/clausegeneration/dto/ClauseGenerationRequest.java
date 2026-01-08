package com.insurance.clausegeneration.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
public class ClauseGenerationRequest {
    
    @NotBlank(message = "产品类型不能为空")
    private String productType; // DIVIDEND, UNIVERSAL, INVESTMENT
    
    private Long referenceProductId; // 参考产品ID（从产品数据服务）
    
    @NotNull(message = "产品参数不能为空")
    private Map<String, Object> parameters; // 产品参数
    
    private String createdBy; // 创建人
}

