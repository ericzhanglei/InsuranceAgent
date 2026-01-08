package com.insurance.compliance.controller;

import com.insurance.compliance.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 条款合规检查控制器
 */
@RestController
@RequestMapping("/compliance/check")
@RequiredArgsConstructor
@Slf4j
public class ClauseComplianceController {

    private final ComplianceService complianceService;

    /**
     * 检查条款合规性
     */
    @PostMapping("/clause")
    public Map<String, Object> checkClauseCompliance(@RequestBody Map<String, Object> request) {
        log.info("========== 收到条款合规检查请求 ==========");
        log.info("请求参数: {}", request);
        
        String clauseContent = (String) request.get("clauseContent");
        String productType = (String) request.get("productType");
        
        if (clauseContent == null || clauseContent.trim().isEmpty()) {
            log.warn("条款内容为空");
            return Map.of(
                "status", "ERROR",
                "message", "条款内容不能为空"
            );
        }
        
        log.info("开始检查条款合规性，产品类型: {}, 内容长度: {}", productType, clauseContent.length());
        
        try {
            Map<String, Object> result = complianceService.checkClauseComplianceSync(clauseContent, productType);
            log.info("合规检查完成，结果: {}", result);
            return result;
        } catch (Exception e) {
            log.error("合规检查异常", e);
            return Map.of(
                "status", "ERROR",
                "message", "合规检查失败: " + e.getMessage()
            );
        }
    }
}

