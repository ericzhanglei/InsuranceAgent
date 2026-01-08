package com.insurance.clausegeneration.controller;

import com.insurance.clausegeneration.dto.ClauseGenerationRequest;
import com.insurance.clausegeneration.dto.ClauseGenerationResponse;
import com.insurance.clausegeneration.entity.GeneratedClause;
import com.insurance.clausegeneration.service.ClauseGenerationService;
import com.insurance.clausegeneration.service.DocumentExportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/clause-generation")
@RequiredArgsConstructor
@Slf4j
public class ClauseGenerationController {
    
    private final ClauseGenerationService clauseGenerationService;
    private final DocumentExportService documentExportService;
    private final ObjectMapper objectMapper;
    
    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.info("========== 健康检查请求 ==========");
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "clause-generation-service",
            "timestamp", System.currentTimeMillis()
        ));
    }
    
    /**
     * 从现有产品生成条款
     */
    @PostMapping("/generate/from-product")
    public ResponseEntity<ClauseGenerationResponse> generateFromProduct(
            @RequestBody(required = false) ClauseGenerationRequest request) {
        log.info("========== 收到生成条款请求 ==========");
        
        if (request == null) {
            log.error("请求体为空");
            ClauseGenerationResponse errorResponse = new ClauseGenerationResponse();
            errorResponse.setStatus("ERROR");
            errorResponse.setClauseContent("请求体不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        log.info("参考产品ID: {}, 参数: {}", request.getReferenceProductId(), request.getParameters());
        
        try {
            GeneratedClause clause = clauseGenerationService.generateClauseFromProduct(
                request.getReferenceProductId(), request.getParameters());
            
            log.info("条款生成成功，条款ID: {}", clause.getClauseId());
            
            ClauseGenerationResponse response;
            try {
                response = toResponse(clause);
                log.info("响应对象创建成功");
            } catch (Exception e) {
                log.error("创建响应对象失败", e);
                throw new RuntimeException("创建响应对象失败: " + e.getMessage(), e);
            }
            
            log.info("准备返回响应，响应大小: {} 字符", 
                response.getClauseContent() != null ? response.getClauseContent().length() : 0);
            log.info("响应对象字段: clauseId={}, productName={}, status={}", 
                response.getClauseId(), response.getProductName(), response.getStatus());
            
            // 直接返回响应，让Spring的默认序列化机制处理
            // 如果序列化失败，全局异常处理器会捕获异常
            log.info("开始返回响应...");
            ResponseEntity<ClauseGenerationResponse> result = ResponseEntity.ok(response);
            log.info("响应创建成功，准备返回给客户端");
            return result;
        } catch (Exception e) {
            log.error("========== 从产品生成条款失败 ==========");
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("异常堆栈:", e);
            if (e.getCause() != null) {
                log.error("异常原因: {}", e.getCause().getMessage());
                log.error("原因堆栈:", e.getCause());
            }
            // 重新抛出异常，让全局异常处理器处理
            throw e;
        }
    }
    
    /**
     * 手动输入生成条款
     */
    @PostMapping("/generate/manual")
    public ResponseEntity<ClauseGenerationResponse> generateFromManual(
            @RequestBody ClauseGenerationRequest request) {
        try {
            GeneratedClause clause = clauseGenerationService.generateClauseFromManualInput(
                request.getProductType(), request.getParameters());
            return ResponseEntity.ok(toResponse(clause));
        } catch (Exception e) {
            log.error("手动输入生成条款失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取生成的条款
     */
    @GetMapping("/clauses/{clauseId}")
    public ResponseEntity<ClauseGenerationResponse> getClause(@PathVariable String clauseId) {
        Optional<GeneratedClause> clause = clauseGenerationService.getGeneratedClauseById(clauseId);
        if (clause.isPresent()) {
            return ResponseEntity.ok(toResponse(clause.get()));
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 根据产品类型查询生成的条款
     */
    @GetMapping("/clauses")
    public ResponseEntity<List<ClauseGenerationResponse>> getClausesByProductType(
            @RequestParam(required = false) String productType) {
        try {
            log.info("========== 收到查询条款列表请求 ==========");
            log.info("产品类型: {}", productType != null ? productType : "全部");
            
            List<GeneratedClause> clauses;
            if (productType != null && !productType.isEmpty()) {
                clauses = clauseGenerationService.getGeneratedClausesByProductType(productType);
            } else {
                clauses = clauseGenerationService.getGeneratedClausesByProductType(null);
            }
            
            log.info("查询到 {} 条条款", clauses.size());
            
            List<ClauseGenerationResponse> responses = new ArrayList<>();
            for (GeneratedClause clause : clauses) {
                try {
                    ClauseGenerationResponse response = toResponse(clause);
                    responses.add(response);
                } catch (Exception e) {
                    log.error("转换条款失败，条款ID: {}", clause.getClauseId(), e);
                    // 继续处理其他条款，不中断整个请求
                }
            }
            
            log.info("成功转换 {} 条条款", responses.size());
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            log.error("========== 查询条款列表失败 ==========");
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            log.error("异常堆栈:", e);
            throw new RuntimeException("查询条款列表失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 导出Word格式
     */
    @GetMapping("/clauses/{clauseId}/export/word")
    public ResponseEntity<byte[]> exportToWord(@PathVariable String clauseId) {
        try {
            Optional<GeneratedClause> clauseOpt = clauseGenerationService.getGeneratedClauseById(clauseId);
            if (clauseOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] wordBytes = documentExportService.exportToWord(clauseOpt.get());
            
            // 编码文件名以支持中文
            String asciiFileName = "clause_" + clauseId + ".docx";
            String chineseFileName = (clauseOpt.get().getProductName() != null 
                ? clauseOpt.get().getProductName() : "条款") + "_条款.docx";
            String encodedFileName = URLEncoder.encode(chineseFileName, StandardCharsets.UTF_8)
                .replace("+", "%20");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.add("Content-Disposition", 
                String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s", 
                    asciiFileName, encodedFileName));
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(wordBytes);
                
        } catch (Exception e) {
            log.error("导出Word失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 对已生成的条款进行合规检查
     */
    @PostMapping("/clauses/{clauseId}/compliance-check")
    public ResponseEntity<ClauseGenerationResponse> performComplianceCheck(@PathVariable String clauseId) {
        log.info("========== 收到合规检查请求 ==========");
        log.info("条款ID: {}", clauseId);
        
        try {
            GeneratedClause clause = clauseGenerationService.performComplianceCheckForClause(clauseId);
            log.info("合规检查完成，条款ID: {}", clause.getClauseId());
            
            ClauseGenerationResponse response = toResponse(clause);
            log.info("准备返回响应");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("合规检查失败", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * 导出PDF格式
     */
    @GetMapping("/clauses/{clauseId}/export/pdf")
    public ResponseEntity<byte[]> exportToPdf(@PathVariable String clauseId) {
        try {
            Optional<GeneratedClause> clauseOpt = clauseGenerationService.getGeneratedClauseById(clauseId);
            if (clauseOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] pdfBytes = documentExportService.exportToPdf(clauseOpt.get());
            
            // 编码文件名以支持中文
            // filename 部分只使用 ASCII 字符（使用条款ID作为后备）
            String asciiFileName = "clause_" + clauseId + ".pdf";
            // filename* 部分使用 UTF-8 编码的中文文件名
            String chineseFileName = (clauseOpt.get().getProductName() != null 
                ? clauseOpt.get().getProductName() : "条款") + "_条款.pdf";
            String encodedFileName = URLEncoder.encode(chineseFileName, StandardCharsets.UTF_8)
                .replace("+", "%20"); // 将+替换为%20以符合RFC 3986
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            // 使用RFC 5987格式：filename 使用 ASCII，filename* 使用 UTF-8 编码
            headers.add("Content-Disposition", 
                String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s", 
                    asciiFileName, encodedFileName));
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
                
        } catch (Exception e) {
            log.error("导出PDF失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    private ClauseGenerationResponse toResponse(GeneratedClause clause) {
        try {
            if (clause == null) {
                log.warn("条款对象为null");
                return null;
            }
            
            ClauseGenerationResponse response = new ClauseGenerationResponse();
            
            // 安全设置字段，避免空指针异常
            response.setClauseId(clause.getClauseId() != null ? clause.getClauseId() : "");
            response.setProductType(clause.getProductType());
            response.setProductName(clause.getProductName());
            response.setProductCode(clause.getProductCode());
            response.setInsuranceCompany(clause.getInsuranceCompany());
            response.setClauseContent(clause.getClauseContent());
            response.setBenefitDemo(clause.getBenefitDemo());
            response.setRiskPrompt(clause.getRiskPrompt());
            response.setRiskQuestionnaire(clause.getRiskQuestionnaire());
            
            // 解析合规检查结果
            try {
                if (clause.getComplianceCheckResult() != null && !clause.getComplianceCheckResult().trim().isEmpty()) {
                    response.setComplianceCheckResult(
                        objectMapper.readValue(clause.getComplianceCheckResult(), Map.class));
                } else {
                    response.setComplianceCheckResult(null);
                }
            } catch (Exception e) {
                log.warn("解析合规检查结果失败，条款ID: {}，将设置为null", clause.getClauseId(), e);
                response.setComplianceCheckResult(null);
            }
            
            response.setVersion(clause.getVersion());
            response.setStatus(clause.getStatus());
            response.setGenerateTime(clause.getGenerateTime());
            
            return response;
        } catch (Exception e) {
            log.error("转换响应对象失败，条款ID: {}", clause != null ? clause.getClauseId() : "null", e);
            log.error("异常类型: {}", e.getClass().getName());
            log.error("异常消息: {}", e.getMessage());
            throw new RuntimeException("转换响应对象失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建错误响应
     */
    private ClauseGenerationResponse createErrorResponse(Exception e) {
        ClauseGenerationResponse response = new ClauseGenerationResponse();
        response.setStatus("ERROR");
        response.setClauseContent("生成失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        return response;
    }
}

