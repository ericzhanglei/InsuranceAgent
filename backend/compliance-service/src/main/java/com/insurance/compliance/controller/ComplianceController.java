package com.insurance.compliance.controller;

import com.insurance.compliance.dto.ComplianceCheckResult;
import com.insurance.compliance.entity.ComplianceTask;
import com.insurance.compliance.service.ComplianceResultService;
import com.insurance.compliance.service.ComplianceService;
import com.insurance.compliance.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * 合规检查控制器
 */
@RestController
@RequestMapping({"/compliance/tasks", "/compliance/check"})
@RequiredArgsConstructor
@Slf4j
public class ComplianceController {

    private final ComplianceService complianceService;
    private final ComplianceResultService complianceResultService;
    private final ReportService reportService;

    /**
     * 创建检查任务
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTask(@RequestBody Map<String, String> request) {
        String taskType = request.get("taskType");
        String targetType = request.get("targetType");
        String targetContent = request.get("targetContent");

        ComplianceTask task = complianceService.createTask(taskType, targetType, targetContent);

        // 异步执行检查
        executeCheckAsync(task.getTaskId());

        return ResponseEntity.ok(Map.of(
            "taskId", task.getTaskId(),
            "status", task.getTaskStatus()
        ));
    }

    /**
     * 查询任务列表（分页）
     */
    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<ComplianceTask>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("查询任务列表，page={}, size={}", page, size);
        org.springframework.data.domain.Pageable pageable = 
            org.springframework.data.domain.PageRequest.of(page, size);
        org.springframework.data.domain.Page<ComplianceTask> tasks = 
            complianceService.findAll(pageable);
        log.info("查询到 {} 个任务，共 {} 页", tasks.getTotalElements(), tasks.getTotalPages());
        return ResponseEntity.ok(tasks);
    }

    /**
     * 查询所有任务（不分页）
     */
    @GetMapping("/all")
    public ResponseEntity<java.util.List<ComplianceTask>> listAll() {
        log.info("查询所有任务列表");
        java.util.List<ComplianceTask> tasks = complianceService.findAll();
        log.info("查询到 {} 个任务", tasks.size());
        return ResponseEntity.ok(tasks);
    }

    /**
     * 查询检查结果
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> getResult(@PathVariable String taskId) {
        Optional<ComplianceTask> taskOpt = complianceService.findByTaskId(taskId);
        if (taskOpt.isPresent()) {
            ComplianceTask task = taskOpt.get();
            return ResponseEntity.ok(Map.of(
                "taskId", task.getTaskId(),
                "taskType", task.getTaskType() != null ? task.getTaskType() : "",
                "taskStatus", task.getTaskStatus() != null ? task.getTaskStatus() : "PENDING",
                "complianceScore", task.getComplianceScore() != null ? task.getComplianceScore() : 0,
                "riskLevel", task.getRiskLevel() != null ? task.getRiskLevel() : "未知",
                "createTime", task.getCreateTime() != null ? task.getCreateTime().toString() : ""
            ));
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * 生成PDF报告
     */
    @PostMapping("/{taskId}/report")
    public ResponseEntity<byte[]> generateReport(
            @PathVariable String taskId,
            @RequestBody(required = false) Map<String, Object> options) {
        try {
            // 获取完整的检查结果
            ComplianceCheckResult result = complianceResultService.getFullCheckResult(taskId);

            // 构建报告选项
            ReportService.ReportOptions reportOptions = new ReportService.ReportOptions();
            if (options != null) {
                if (options.containsKey("reportTitle")) {
                    reportOptions.setReportTitle((String) options.get("reportTitle"));
                }
                if (options.containsKey("companyName")) {
                    reportOptions.setCompanyName((String) options.get("companyName"));
                }
                if (options.containsKey("includeCover")) {
                    reportOptions.setIncludeCover((Boolean) options.get("includeCover"));
                }
                if (options.containsKey("includeSummary")) {
                    reportOptions.setIncludeSummary((Boolean) options.get("includeSummary"));
                }
                if (options.containsKey("includeDetails")) {
                    reportOptions.setIncludeDetails((Boolean) options.get("includeDetails"));
                }
                if (options.containsKey("includeAppendix")) {
                    reportOptions.setIncludeAppendix((Boolean) options.get("includeAppendix"));
                }
            }

            // 生成PDF
            byte[] pdfBytes = reportService.generatePdfReport(result, reportOptions);

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", 
                "compliance_report_" + taskId + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            log.error("生成报告失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 检查条款合规性（同步接口，供条款生成服务调用）
     */
    @PostMapping("/check/clause")
    public Map<String, Object> checkClauseCompliance(@RequestBody Map<String, Object> request) {
        log.info("========== 收到条款合规检查请求（通过ComplianceController） ==========");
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

    /**
     * 异步执行检查
     */
    private void executeCheckAsync(String taskId) {
        new Thread(() -> {
            try {
                Thread.sleep(2000); // 模拟检查耗时
                complianceService.executeCheck(taskId);
            } catch (Exception e) {
                log.error("执行检查失败", e);
            }
        }).start();
    }
}


