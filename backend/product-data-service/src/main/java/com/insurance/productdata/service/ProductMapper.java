package com.insurance.productdata.service;

import com.insurance.productdata.dto.DividendBenefitDTO;
import com.insurance.productdata.dto.ProductDTO;
import com.insurance.productdata.entity.InsuranceProduct;
import com.insurance.productdata.repository.InsuranceCompanyRepository;
import com.insurance.productdata.repository.DividendProductBenefitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 产品实体和DTO转换器
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductMapper {

    private final InsuranceCompanyRepository companyRepository;
    private final DividendProductBenefitRepository benefitRepository;

    public ProductDTO toDTO(InsuranceProduct product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setProductCode(product.getProductCode());
        dto.setProductName(product.getProductName());
        dto.setCompanyId(product.getCompanyId());
        
        // 避免懒加载异常，直接通过ID查询公司信息
        if (product.getCompanyId() != null) {
            companyRepository.findById(product.getCompanyId()).ifPresent(company -> {
                dto.setCompanyName(company.getCompanyName());
                dto.setCompanyCode(company.getCompanyCode());
            });
        }
        
        dto.setProductType(product.getProductType());
        dto.setProductCategory(product.getProductCategory());
        dto.setApprovalNumber(product.getApprovalNumber());
        dto.setApprovalDate(product.getApprovalDate());
        dto.setLaunchDate(product.getLaunchDate());
        dto.setStatus(product.getStatus());
        dto.setMinPremium(product.getMinPremium());
        dto.setMaxPremium(product.getMaxPremium());
        dto.setMinCoverage(product.getMinCoverage());
        dto.setMaxCoverage(product.getMaxCoverage());
        dto.setPaymentPeriod(product.getPaymentPeriod());
        dto.setCoveragePeriod(product.getCoveragePeriod());
        dto.setAgeRange(product.getAgeRange());
        dto.setProductDescription(product.getProductDescription());
        dto.setDividendType(product.getDividendType());
        dto.setDataSource(product.getDataSource());
        dto.setDataVersion(product.getDataVersion());
        
        // 如果是分红险，加载收益信息
        log.debug("产品 {} (ID={}) 类型: {}", product.getProductName(), product.getId(), product.getProductType());
        if ("DIVIDEND".equals(product.getProductType()) && product.getId() != null) {
            try {
                List<com.insurance.productdata.entity.DividendProductBenefit> benefits = 
                    benefitRepository.findByProductId(product.getId());
                log.debug("产品 {} 加载到 {} 条收益记录", product.getProductName(), benefits != null ? benefits.size() : 0);
                
                if (benefits != null && !benefits.isEmpty()) {
                    // 查找累计红利实现率（year为null的记录）
                    BigDecimal cumulativeRate = benefits.stream()
                        .filter(b -> b.getYear() == null && b.getCumulativeDividendRate() != null)
                        .map(com.insurance.productdata.entity.DividendProductBenefit::getCumulativeDividendRate)
                        .findFirst()
                        .orElse(null);
                    
                    if (cumulativeRate != null) {
                        dto.setCumulativeDividendRate(cumulativeRate);
                    }
                    
                    // 转换为DTO（只包含有年份的记录）
                    List<DividendBenefitDTO> benefitDTOs = benefits.stream()
                        .filter(b -> b.getYear() != null) // 过滤掉年份为null的记录（累计值记录）
                        .map(b -> {
                            DividendBenefitDTO dto1 = new DividendBenefitDTO();
                            dto1.setYear(b.getYear());
                            dto1.setDividendRate(b.getDividendRate());
                            dto1.setDividendRealizationRate(b.getDividendRealizationRate());
                            dto1.setCumulativeDividendRate(b.getCumulativeDividendRate());
                            dto1.setYieldRate(b.getYieldRate());
                            return dto1;
                        })
                        .sorted(Comparator.comparing(DividendBenefitDTO::getYear, 
                            Comparator.nullsLast(Comparator.reverseOrder())))
                        .collect(Collectors.toList());
                    
                    if (!benefitDTOs.isEmpty()) {
                        dto.setBenefits(benefitDTOs);
                        log.info("产品 {} 设置了 {} 条 benefits 数据，年份: {}", 
                            product.getProductName(), 
                            benefitDTOs.size(),
                            benefitDTOs.stream().map(b -> String.valueOf(b.getYear())).collect(Collectors.joining(", ")));
                        
                        // 设置最新年份的收益信息（用于列表显示）
                        DividendBenefitDTO latest = benefitDTOs.get(0);
                        if (latest.getYear() != null) {
                            dto.setLatestYear(latest.getYear());
                        }
                        if (latest.getDividendRate() != null) {
                            dto.setLatestDividendRate(latest.getDividendRate());
                        }
                        // 优先显示红利实现率
                        if (latest.getDividendRealizationRate() != null) {
                            dto.setLatestDividendRealizationRate(latest.getDividendRealizationRate());
                        }
                        if (latest.getYieldRate() != null) {
                            dto.setLatestYieldRate(latest.getYieldRate());
                        }
                    }
                    
                    // 如果没有找到累计值，尝试从最新记录中获取
                    if (cumulativeRate == null && !benefitDTOs.isEmpty()) {
                        DividendBenefitDTO latest = benefitDTOs.get(0);
                        if (latest.getCumulativeDividendRate() != null) {
                            dto.setCumulativeDividendRate(latest.getCumulativeDividendRate());
                        }
                    }
                }
            } catch (Exception e) {
                // 如果加载收益信息失败，不影响产品基本信息返回
                log.warn("加载产品{}的收益信息失败: {}", product.getId(), e.getMessage());
            }
        }
        
        // 验证返回前的数据
        log.info("返回产品DTO: id={}, name={}, benefits={}, latestYear={}", 
            dto.getId(), dto.getProductName(), 
            dto.getBenefits() != null ? dto.getBenefits().size() : "null",
            dto.getLatestYear());
        
        return dto;
    }
}

