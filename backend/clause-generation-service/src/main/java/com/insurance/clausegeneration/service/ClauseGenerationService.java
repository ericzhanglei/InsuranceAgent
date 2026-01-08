package com.insurance.clausegeneration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.clausegeneration.client.ComplianceCheckClient;
import com.insurance.clausegeneration.client.ProductDataClient;
import com.insurance.clausegeneration.entity.ClauseTemplate;
import com.insurance.clausegeneration.entity.GeneratedClause;
import com.insurance.clausegeneration.entity.HistoricalClause;
import com.insurance.clausegeneration.repository.GeneratedClauseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClauseGenerationService {
    
    private final LlmService llmService;
    private final TemplateService templateService;
    private final HistoricalClauseService historicalClauseService;
    private final GeneratedClauseRepository generatedClauseRepository;
    private final ProductDataClient productDataClient;
    private final ComplianceCheckClient complianceCheckClient;
    private final BenefitDemoService benefitDemoService;
    private final RiskPromptService riskPromptService;
    private final ObjectMapper objectMapper;
    
    /**
     * 生成条款（从现有产品选择）
     */
    @Transactional
    public GeneratedClause generateClauseFromProduct(Long referenceProductId, Map<String, Object> modifiedParameters) {
        try {
            // 1. 从产品数据服务获取产品信息
            Map<String, Object> productData = productDataClient.getProductById(referenceProductId);
            if (productData == null || productData.isEmpty()) {
                throw new RuntimeException("产品不存在: " + referenceProductId);
            }
            
            log.info("获取到产品数据: {}", productData);
            
            // 2. 合并参数（产品数据 + 用户修改的参数）
            Map<String, Object> finalParameters = mergeParameters(productData, modifiedParameters);
            String productType = (String) finalParameters.get("productType");
            
            // 3. 获取模板
            List<ClauseTemplate> templates = templateService.getActiveTemplatesByProductType(productType);
            if (templates.isEmpty()) {
                log.warn("未找到产品类型为 {} 的模板，尝试创建默认模板", productType);
                // 如果模板不存在，创建一个默认模板
                ClauseTemplate defaultTemplate = createDefaultTemplate(productType);
                templates = List.of(defaultTemplate);
            }
            ClauseTemplate template = templates.get(0);
            
            // 4. 获取参考条款
            List<HistoricalClause> referenceClauses = historicalClauseService.getLatestClausesByProductType(productType);
            String referenceClauseContent = referenceClauses.isEmpty() ? null : referenceClauses.get(0).getClauseContent();
            
            // 5. 生成条款
            return generateClauseInternal(productType, finalParameters, template, referenceClauseContent, referenceProductId);
            
        } catch (Exception e) {
            log.error("从产品生成条款失败", e);
            throw new RuntimeException("生成条款失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 生成条款（手动输入）
     */
    @Transactional
    public GeneratedClause generateClauseFromManualInput(String productType, Map<String, Object> parameters) {
        try {
            // 1. 获取模板
            List<ClauseTemplate> templates = templateService.getActiveTemplatesByProductType(productType);
            if (templates.isEmpty()) {
                log.warn("未找到产品类型为 {} 的模板，尝试创建默认模板", productType);
                // 如果模板不存在，创建一个默认模板
                ClauseTemplate defaultTemplate = createDefaultTemplate(productType);
                templates = List.of(defaultTemplate);
            }
            ClauseTemplate template = templates.get(0);
            
            // 2. 获取参考条款
            List<HistoricalClause> referenceClauses = historicalClauseService.getLatestClausesByProductType(productType);
            String referenceClauseContent = referenceClauses.isEmpty() ? null : referenceClauses.get(0).getClauseContent();
            
            // 3. 生成条款
            return generateClauseInternal(productType, parameters, template, referenceClauseContent, null);
            
        } catch (Exception e) {
            log.error("手动输入生成条款失败", e);
            throw new RuntimeException("生成条款失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 内部生成条款方法
     */
    private GeneratedClause generateClauseInternal(String productType, Map<String, Object> parameters,
                                                   ClauseTemplate template, String referenceClause,
                                                   Long referenceProductId) {
        log.info("========== 开始生成条款 ==========");
        log.info("产品类型: {}, 参考产品ID: {}", productType, referenceProductId);
        
        try {
            // 1. 生成条款结构
            log.info("步骤1/7: 开始生成条款结构...");
            String clauseStructure = llmService.generateClauseStructure(productType, parameters);
            log.info("条款结构生成完成，长度: {}", clauseStructure != null ? clauseStructure.length() : 0);
            
            // 2. 生成条款内容
            log.info("步骤2/7: 开始生成条款内容...");
            String clauseContent = llmService.generateClauseContent(productType, parameters, 
                template.getTemplateStructure(), referenceClause);
            log.info("条款内容生成完成，长度: {}", clauseContent != null ? clauseContent.length() : 0);
            
            // 3. 生成利益演示表
            log.info("步骤3/7: 开始生成利益演示表...");
            String benefitDemo = benefitDemoService.generateBenefitDemo(productType, parameters);
            log.info("利益演示表生成完成，长度: {}", benefitDemo != null ? benefitDemo.length() : 0);
            
            // 4. 生成风险提示
            log.info("步骤4/7: 开始生成风险提示...");
            String riskPrompt = riskPromptService.generateRiskPrompt(productType, parameters);
            log.info("风险提示生成完成，长度: {}", riskPrompt != null ? riskPrompt.length() : 0);
            
            // 5. 生成风险告知问卷（投连险和万能险）
            log.info("步骤5/6: 开始生成风险告知问卷...");
            String riskQuestionnaire = null;
            if ("INVESTMENT".equals(productType) || "UNIVERSAL".equals(productType)) {
                riskQuestionnaire = riskPromptService.generateRiskQuestionnaire(productType, parameters);
                log.info("风险告知问卷生成完成，长度: {}", riskQuestionnaire != null ? riskQuestionnaire.length() : 0);
            } else {
                log.info("产品类型 {} 不需要风险告知问卷", productType);
            }
            
            // 6. 保存生成的条款（不进行合规检查，合规检查由用户手动触发）
            log.info("步骤6/6: 开始保存生成的条款...");
            GeneratedClause generatedClause = new GeneratedClause();
            generatedClause.setClauseId(UUID.randomUUID().toString());
            generatedClause.setProductType(productType);
            generatedClause.setProductName((String) parameters.get("productName"));
            generatedClause.setProductCode((String) parameters.get("productCode"));
            generatedClause.setInsuranceCompany((String) parameters.get("insuranceCompany"));
            generatedClause.setTemplateId(template.getId());
            generatedClause.setReferenceProductId(referenceProductId);
            generatedClause.setInputParameters(objectMapper.writeValueAsString(parameters));
            generatedClause.setClauseContent(clauseContent);
            generatedClause.setBenefitDemo(benefitDemo);
            generatedClause.setRiskPrompt(riskPrompt);
            generatedClause.setRiskQuestionnaire(riskQuestionnaire);
            // 合规检查结果初始化为空，等待用户手动触发检查
            generatedClause.setComplianceCheckResult(null);
            generatedClause.setStatus("DRAFT");
            generatedClause.setVersion("V1.0");
            generatedClause.setGenerateTime(LocalDateTime.now());
            generatedClause.setCreateTime(LocalDateTime.now());
            generatedClause.setUpdateTime(LocalDateTime.now());
            
            GeneratedClause saved = generatedClauseRepository.save(generatedClause);
            log.info("========== 条款生成完成，条款ID: {} ==========", saved.getClauseId());
            
            return saved;
            
        } catch (Exception e) {
            log.error("生成条款内容失败", e);
            throw new RuntimeException("生成条款内容失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 合并参数（产品数据 + 用户修改）
     */
    private Map<String, Object> mergeParameters(Map<String, Object> productData, Map<String, Object> modifiedParameters) {
        Map<String, Object> merged = new HashMap<>();
        
        // 从产品数据中提取关键字段
        if (productData != null) {
            merged.put("productName", productData.get("productName"));
            merged.put("productCode", productData.get("productCode"));
            merged.put("insuranceCompany", productData.get("companyName"));
            merged.put("productType", productData.get("productType"));
            merged.put("companyId", productData.get("companyId"));
            
            // 分红险相关参数
            if ("DIVIDEND".equals(productData.get("productType"))) {
                merged.put("dividendRate", productData.get("latestDividendRealizationRate"));
                merged.put("cumulativeDividendRate", productData.get("cumulativeDividendRate"));
                merged.put("latestYear", productData.get("latestYear"));
            }
        }
        
        // 用户修改的参数覆盖产品数据
        if (modifiedParameters != null) {
            merged.putAll(modifiedParameters);
        }
        
        return merged;
    }
    
    /**
     * 执行合规检查
     */
    private Map<String, Object> performComplianceCheck(String productType, String clauseContent,
                                                        String benefitDemo, String riskPrompt,
                                                        String riskQuestionnaire) {
        try {
            log.info("准备调用合规检查接口...");
            Map<String, Object> request = new HashMap<>();
            request.put("productType", productType);
            request.put("clauseContent", clauseContent);
            request.put("benefitDemo", benefitDemo);
            request.put("riskPrompt", riskPrompt);
            request.put("riskQuestionnaire", riskQuestionnaire);
            
            log.info("调用合规检查接口，请求参数大小: clauseContent={} 字符", 
                clauseContent != null ? clauseContent.length() : 0);
            
            Map<String, Object> result = complianceCheckClient.checkClauseCompliance(request);
            log.info("合规检查接口调用成功，返回结果: {}", result);
            return result;
        } catch (Exception e) {
            log.error("合规检查失败，将返回错误结果", e);
            log.error("异常类型: {}, 异常消息: {}", e.getClass().getName(), e.getMessage());
            // 即使合规检查失败，也返回错误结果，不中断流程
            return Map.of(
                "status", "ERROR", 
                "message", "合规检查失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()),
                "complianceScore", 0,
                "riskLevel", "未知"
            );
        }
    }
    
    /**
     * 对已生成的条款进行合规检查
     */
    @Transactional
    public GeneratedClause performComplianceCheckForClause(String clauseId) {
        log.info("========== 开始对条款进行合规检查 ==========");
        log.info("条款ID: {}", clauseId);
        
        Optional<GeneratedClause> clauseOpt = generatedClauseRepository.findByClauseId(clauseId);
        if (clauseOpt.isEmpty()) {
            throw new RuntimeException("条款不存在: " + clauseId);
        }
        
        GeneratedClause clause = clauseOpt.get();
        String productType = clause.getProductType();
        String clauseContent = clause.getClauseContent();
        String benefitDemo = clause.getBenefitDemo();
        String riskPrompt = clause.getRiskPrompt();
        String riskQuestionnaire = clause.getRiskQuestionnaire();
        
        log.info("条款信息: 产品类型={}, 条款内容长度={}", productType, 
            clauseContent != null ? clauseContent.length() : 0);
        
        // 执行合规检查
        Map<String, Object> complianceResult = performComplianceCheck(productType, clauseContent, 
            benefitDemo, riskPrompt, riskQuestionnaire);
        
        log.info("合规检查完成，结果: {}", complianceResult);
        
        // 更新条款的合规检查结果
        try {
            clause.setComplianceCheckResult(objectMapper.writeValueAsString(complianceResult));
            clause.setUpdateTime(LocalDateTime.now());
            GeneratedClause updated = generatedClauseRepository.save(clause);
            log.info("条款合规检查结果已更新");
            return updated;
        } catch (Exception e) {
            log.error("更新合规检查结果失败", e);
            throw new RuntimeException("更新合规检查结果失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 根据ID获取生成的条款
     */
    public Optional<GeneratedClause> getGeneratedClauseById(String clauseId) {
        return generatedClauseRepository.findByClauseId(clauseId);
    }
    
    /**
     * 根据产品类型查询生成的条款
     * @param productType 产品类型，如果为null则返回所有条款
     */
    public List<GeneratedClause> getGeneratedClausesByProductType(String productType) {
        if (productType == null || productType.isEmpty()) {
            return generatedClauseRepository.findAll();
        }
        return generatedClauseRepository.findByProductType(productType);
    }
    
    /**
     * 创建默认模板（当模板不存在时）
     */
    private ClauseTemplate createDefaultTemplate(String productType) {
        ClauseTemplate template = new ClauseTemplate();
        template.setTemplateName("默认" + getProductTypeName(productType) + "模板");
        template.setProductType(productType);
        template.setVersion("V1.0");
        template.setStatus("ACTIVE");
        template.setDescription("系统自动创建的默认模板");
        template.setCreatedBy("system");
        template.setUpdatedBy("system");
        
        // 设置默认模板结构
        String templateStructure = switch (productType) {
            case "DIVIDEND" -> """
                {
                    "sections": [
                        {"name": "保险合同构成", "order": 1},
                        {"name": "投保范围", "order": 2},
                        {"name": "保险责任", "order": 3},
                        {"name": "责任免除", "order": 4},
                        {"name": "保险金额和保险费", "order": 5},
                        {"name": "保险期间", "order": 6},
                        {"name": "红利分配", "order": 7},
                        {"name": "现金价值", "order": 8},
                        {"name": "合同解除", "order": 9},
                        {"name": "争议处理", "order": 10}
                    ]
                }
                """;
            case "UNIVERSAL" -> """
                {
                    "sections": [
                        {"name": "保险合同构成", "order": 1},
                        {"name": "投保范围", "order": 2},
                        {"name": "保险责任", "order": 3},
                        {"name": "责任免除", "order": 4},
                        {"name": "保险金额和保险费", "order": 5},
                        {"name": "保险期间", "order": 6},
                        {"name": "账户管理", "order": 7},
                        {"name": "结算利率", "order": 8},
                        {"name": "合同解除", "order": 9},
                        {"name": "争议处理", "order": 10}
                    ]
                }
                """;
            case "INVESTMENT" -> """
                {
                    "sections": [
                        {"name": "保险合同构成", "order": 1},
                        {"name": "投保范围", "order": 2},
                        {"name": "保险责任", "order": 3},
                        {"name": "责任免除", "order": 4},
                        {"name": "保险金额和保险费", "order": 5},
                        {"name": "保险期间", "order": 6},
                        {"name": "投资账户", "order": 7},
                        {"name": "费用扣除", "order": 8},
                        {"name": "账户价值", "order": 9},
                        {"name": "合同解除", "order": 10},
                        {"name": "争议处理", "order": 11}
                    ]
                }
                """;
            default -> "{}";
        };
        
        template.setTemplateStructure(templateStructure);
        return templateService.createTemplate(template);
    }
    
    private String getProductTypeName(String productType) {
        return switch (productType) {
            case "DIVIDEND" -> "分红险";
            case "UNIVERSAL" -> "万能险";
            case "INVESTMENT" -> "投连险";
            default -> "保险";
        };
    }
}

