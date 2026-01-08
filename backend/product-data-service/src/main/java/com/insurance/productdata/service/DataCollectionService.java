package com.insurance.productdata.service;

import com.insurance.productdata.dto.DataCollectionTaskDTO;
import com.insurance.productdata.dto.ProductImportRequest;
import com.insurance.productdata.entity.*;
import com.insurance.productdata.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 数据采集服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataCollectionService {

    private final DataCollectionTaskRepository taskRepository;
    private final InsuranceProductRepository productRepository;
    private final InsuranceCompanyRepository companyRepository;
    private final DividendProductBenefitRepository benefitRepository;

    /**
     * 创建数据采集任务
     */
    @Transactional
    public DataCollectionTaskDTO createCollectionTask(ProductImportRequest request) {
        DataCollectionTask task = new DataCollectionTask();
        task.setTaskId(UUID.randomUUID().toString());
        task.setTaskName(request.getTaskName());
        task.setTaskType("IMPORT");
        task.setProductType(request.getProductType());
        task.setDataSource(request.getDataSource());
        task.setStatus("PENDING");
        task.setTotalCount(request.getProducts() != null ? request.getProducts().size() : 0);
        task.setStartTime(LocalDateTime.now());

        task = taskRepository.save(task);
        log.info("创建数据采集任务: {}", task.getTaskId());

        // 异步处理数据导入
        processDataImport(task.getTaskId(), request);

        return toDTO(task);
    }

    /**
     * 处理数据导入
     */
    @Transactional
    public void processDataImport(String taskId, ProductImportRequest request) {
        DataCollectionTask task = taskRepository.findByTaskId(taskId)
            .orElseThrow(() -> new RuntimeException("任务不存在: " + taskId));

        task.setStatus("PROCESSING");
        taskRepository.save(task);

        try {
            int successCount = 0;
            int failedCount = 0;

            for (Map<String, Object> productData : request.getProducts()) {
                try {
                    importProduct(productData, request.getProductType());
                    successCount++;
                } catch (Exception e) {
                    log.error("导入产品数据失败", e);
                    failedCount++;
                }
            }

            task.setStatus("SUCCESS");
            task.setSuccessCount(successCount);
            task.setFailedCount(failedCount);
            task.setEndTime(LocalDateTime.now());
            taskRepository.save(task);

            log.info("数据导入完成，任务ID: {}, 成功: {}, 失败: {}", taskId, successCount, failedCount);
        } catch (Exception e) {
            log.error("数据导入失败，任务ID: " + taskId, e);
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            taskRepository.save(task);
        }
    }

    /**
     * 导入单个产品数据
     */
    @Transactional
    private void importProduct(Map<String, Object> productData, String productType) {
        // 1. 获取或创建保险公司
        String companyCode = (String) productData.get("companyCode");
        String companyName = (String) productData.get("companyName");
        InsuranceCompany company = companyRepository.findByCompanyCode(companyCode)
            .orElseGet(() -> {
                InsuranceCompany newCompany = new InsuranceCompany();
                newCompany.setCompanyCode(companyCode);
                newCompany.setCompanyName(companyName);
                newCompany.setCompanyType((String) productData.get("companyType"));
                return companyRepository.save(newCompany);
            });

        // 2. 创建或更新产品
        String productCode = (String) productData.get("productCode");
        InsuranceProduct product = productRepository.findByProductCode(productCode)
            .orElse(new InsuranceProduct());

        product.setProductCode(productCode);
        product.setProductName((String) productData.get("productName"));
        product.setCompanyId(company.getId());
        product.setProductType(productType);
        product.setProductCategory((String) productData.get("productCategory"));
        product.setApprovalNumber((String) productData.get("approvalNumber"));
        product.setLaunchDate(parseDate(productData.get("launchDate")));
        product.setStatus("ACTIVE");
        product.setDataSource("IMPORT");

        // 设置其他字段...
        product = productRepository.save(product);

        // 3. 如果是分红险，导入收益数据
        if ("DIVIDEND".equals(productType)) {
            // 导入累计红利实现率（如果有）
            BigDecimal cumulativeDividendRate = parseDecimal(productData.get("cumulativeDividendRate"));
            
            // 导入各年度收益数据
            if (productData.containsKey("benefits")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> benefits = (List<Map<String, Object>>) productData.get("benefits");
                for (Map<String, Object> benefitData : benefits) {
                    Integer year = (Integer) benefitData.get("year");
                    if (year == null) continue;
                    
                    // 检查是否已存在该年份的数据
                    List<DividendProductBenefit> existing = benefitRepository.findByProductIdAndYear(product.getId(), year);
                    DividendProductBenefit benefit;
                    
                    if (!existing.isEmpty()) {
                        // 更新现有数据
                        benefit = existing.get(0);
                    } else {
                        // 创建新数据
                        benefit = new DividendProductBenefit();
                        benefit.setProductId(product.getId());
                        benefit.setYear(year);
                        benefit.setDataSource("IMPORT");
                    }
                    
                    // 更新字段
                    benefit.setDividendRate(parseDecimal(benefitData.get("dividendRate")));
                    benefit.setDividendRealizationRate(parseDecimal(benefitData.get("dividendRealizationRate")));
                    benefit.setDividendAmount(parseDecimal(benefitData.get("dividendAmount")));
                    benefit.setYieldRate(parseDecimal(benefitData.get("yieldRate")));
                    
                    // 如果是第一条记录或所有记录都设置累计红利实现率
                    if (cumulativeDividendRate != null) {
                        benefit.setCumulativeDividendRate(cumulativeDividendRate);
                    }
                    
                    benefitRepository.save(benefit);
                }
            } else if (cumulativeDividendRate != null) {
                // 如果只有累计红利实现率，没有年度数据，创建一个记录保存累计值
                DividendProductBenefit benefit = new DividendProductBenefit();
                benefit.setProductId(product.getId());
                benefit.setYear(null); // 累计值不关联特定年份
                benefit.setCumulativeDividendRate(cumulativeDividendRate);
                benefit.setDataSource("IMPORT");
                benefitRepository.save(benefit);
            }
        }
    }

    /**
     * 获取数据采集任务
     */
    public DataCollectionTaskDTO getTask(String taskId) {
        return taskRepository.findByTaskId(taskId)
            .map(this::toDTO)
            .orElseThrow(() -> new RuntimeException("任务不存在: " + taskId));
    }

    private DataCollectionTaskDTO toDTO(DataCollectionTask task) {
        DataCollectionTaskDTO dto = new DataCollectionTaskDTO();
        dto.setTaskId(task.getTaskId());
        dto.setTaskName(task.getTaskName());
        dto.setTaskType(task.getTaskType());
        dto.setProductType(task.getProductType());
        dto.setDataSource(task.getDataSource());
        dto.setStatus(task.getStatus());
        dto.setTotalCount(task.getTotalCount());
        dto.setSuccessCount(task.getSuccessCount());
        dto.setFailedCount(task.getFailedCount());
        dto.setErrorMessage(task.getErrorMessage());
        dto.setStartTime(task.getStartTime());
        dto.setEndTime(task.getEndTime());
        dto.setCreateTime(task.getCreateTime());
        return dto;
    }

    private java.time.LocalDate parseDate(Object date) {
        if (date == null) return null;
        if (date instanceof java.time.LocalDate) {
            return (java.time.LocalDate) date;
        }
        if (date instanceof String) {
            return java.time.LocalDate.parse((String) date);
        }
        return null;
    }

    private java.math.BigDecimal parseDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof java.math.BigDecimal) {
            return (java.math.BigDecimal) value;
        }
        if (value instanceof Number) {
            return java.math.BigDecimal.valueOf(((Number) value).doubleValue());
        }
        if (value instanceof String) {
            return new java.math.BigDecimal((String) value);
        }
        return null;
    }
}

