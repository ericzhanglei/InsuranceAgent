package com.insurance.clausegeneration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BenefitDemoService {
    
    private final ObjectMapper objectMapper;
    
    /**
     * 生成利益演示表
     */
    public String generateBenefitDemo(String productType, Map<String, Object> parameters) {
        try {
            Map<String, Object> benefitDemo = new HashMap<>();
            
            switch (productType) {
                case "DIVIDEND":
                    benefitDemo = generateDividendBenefitDemo(parameters);
                    break;
                case "UNIVERSAL":
                    benefitDemo = generateUniversalBenefitDemo(parameters);
                    break;
                case "INVESTMENT":
                    benefitDemo = generateInvestmentBenefitDemo(parameters);
                    break;
                default:
                    throw new RuntimeException("不支持的产品类型: " + productType);
            }
            
            return objectMapper.writeValueAsString(benefitDemo);
        } catch (Exception e) {
            log.error("生成利益演示表失败", e);
            return "{}";
        }
    }
    
    /**
     * 生成分红险利益演示（两档）
     */
    private Map<String, Object> generateDividendBenefitDemo(Map<String, Object> parameters) {
        Map<String, Object> demo = new HashMap<>();
        
        // 保证利益演示（假设利差水平为0）
        List<Map<String, Object>> guaranteedDemo = generateDividendGuaranteedDemo(parameters);
        demo.put("guaranteedDemo", guaranteedDemo);
        
        // 红利利益演示（假设利差水平不得高于4.5%减去产品预定利率）
        BigDecimal dividendRate = getBigDecimal(parameters, "dividendRate", new BigDecimal("0.035"));
        BigDecimal assumedRate = new BigDecimal("0.045").subtract(getBigDecimal(parameters, "premiumRate", new BigDecimal("0.02")));
        List<Map<String, Object>> dividendDemo = generateDividendDemo(parameters, assumedRate);
        demo.put("dividendDemo", dividendDemo);
        
        demo.put("assumedRate", assumedRate);
        demo.put("note", "以上利益演示基于假设条件，实际红利分配取决于公司经营状况，红利可能为零。");
        
        return demo;
    }
    
    /**
     * 生成万能险利益演示（两档）
     */
    private Map<String, Object> generateUniversalBenefitDemo(Map<String, Object> parameters) {
        Map<String, Object> demo = new HashMap<>();
        
        // 最低保证利益演示
        BigDecimal minGuaranteedRate = getBigDecimal(parameters, "minGuaranteedRate", new BigDecimal("0.025"));
        List<Map<String, Object>> minGuaranteedDemo = generateUniversalDemo(parameters, minGuaranteedRate);
        demo.put("minGuaranteedDemo", minGuaranteedDemo);
        
        // 万能结息利益演示（假设结算利率不得高于4%）
        BigDecimal assumedRate = new BigDecimal("0.04");
        List<Map<String, Object>> universalDemo = generateUniversalDemo(parameters, assumedRate);
        demo.put("universalDemo", universalDemo);
        
        demo.put("assumedRate", assumedRate);
        demo.put("note", "以上利益演示基于假设条件，实际结算利率根据市场情况确定，可能高于或等于最低保证利率，也可能低于演示利率。");
        
        return demo;
    }
    
    /**
     * 生成投连险利益演示（三档，包含负收益）
     */
    private Map<String, Object> generateInvestmentBenefitDemo(Map<String, Object> parameters) {
        Map<String, Object> demo = new HashMap<>();
        
        // 乐观情景（假设投资回报率不得高于6%）
        List<Map<String, Object>> optimisticDemo = generateInvestmentDemo(parameters, new BigDecimal("0.06"));
        demo.put("optimisticDemo", optimisticDemo);
        
        // 中性情景（假设投资回报率不得高于3.5%）
        List<Map<String, Object>> neutralDemo = generateInvestmentDemo(parameters, new BigDecimal("0.035"));
        demo.put("neutralDemo", neutralDemo);
        
        // 悲观情景（假设投资回报率不得高于-1%，必须包含负收益）
        List<Map<String, Object>> pessimisticDemo = generateInvestmentDemo(parameters, new BigDecimal("-0.01"));
        demo.put("pessimisticDemo", pessimisticDemo);
        
        demo.put("note", "以上利益演示基于假设条件，实际投资收益取决于投资账户的投资表现，可能出现负收益和本金损失。");
        
        return demo;
    }
    
    private List<Map<String, Object>> generateDividendGuaranteedDemo(Map<String, Object> parameters) {
        List<Map<String, Object>> demo = new ArrayList<>();
        BigDecimal premium = getBigDecimal(parameters, "premium", new BigDecimal("100000"));
        BigDecimal cashValue = premium;
        
        for (int year = 1; year <= 20; year++) {
            Map<String, Object> yearData = new HashMap<>();
            yearData.put("year", year);
            yearData.put("age", getInt(parameters, "age", 30) + year - 1);
            yearData.put("cumulativePremium", premium);
            yearData.put("guaranteedBenefit", premium);
            yearData.put("cashValue", cashValue);
            demo.add(yearData);
        }
        
        return demo;
    }
    
    private List<Map<String, Object>> generateDividendDemo(Map<String, Object> parameters, BigDecimal assumedRate) {
        List<Map<String, Object>> demo = new ArrayList<>();
        BigDecimal premium = getBigDecimal(parameters, "premium", new BigDecimal("100000"));
        BigDecimal cumulativeBenefit = premium;
        
        for (int year = 1; year <= 20; year++) {
            BigDecimal dividend = premium.multiply(assumedRate).multiply(new BigDecimal(year));
            cumulativeBenefit = premium.add(dividend);
            
            Map<String, Object> yearData = new HashMap<>();
            yearData.put("year", year);
            yearData.put("age", getInt(parameters, "age", 30) + year - 1);
            yearData.put("cumulativePremium", premium);
            yearData.put("guaranteedBenefit", premium);
            yearData.put("dividendBenefit", dividend);
            yearData.put("cumulativeBenefit", cumulativeBenefit);
            demo.add(yearData);
        }
        
        return demo;
    }
    
    private List<Map<String, Object>> generateUniversalDemo(Map<String, Object> parameters, BigDecimal rate) {
        List<Map<String, Object>> demo = new ArrayList<>();
        BigDecimal premium = getBigDecimal(parameters, "premium", new BigDecimal("10000"));
        BigDecimal accountValue = premium.multiply(new BigDecimal("0.55")); // 扣除初始费用45%
        
        for (int year = 1; year <= 20; year++) {
            accountValue = accountValue.multiply(BigDecimal.ONE.add(rate));
            
            Map<String, Object> yearData = new HashMap<>();
            yearData.put("year", year);
            yearData.put("age", getInt(parameters, "age", 30) + year - 1);
            yearData.put("cumulativePremium", premium.multiply(new BigDecimal(year)));
            yearData.put("accountValue", accountValue);
            yearData.put("deathBenefit", new BigDecimal("100000"));
            demo.add(yearData);
        }
        
        return demo;
    }
    
    private List<Map<String, Object>> generateInvestmentDemo(Map<String, Object> parameters, BigDecimal rate) {
        List<Map<String, Object>> demo = new ArrayList<>();
        BigDecimal premium = getBigDecimal(parameters, "premium", new BigDecimal("10000"));
        BigDecimal accountValue = premium.multiply(new BigDecimal("0.96")); // 扣除初始费用4%
        
        for (int year = 1; year <= 20; year++) {
            accountValue = accountValue.multiply(BigDecimal.ONE.add(rate));
            
            Map<String, Object> yearData = new HashMap<>();
            yearData.put("year", year);
            yearData.put("age", getInt(parameters, "age", 30) + year - 1);
            yearData.put("cumulativePremium", premium.multiply(new BigDecimal(year)));
            yearData.put("accountValue", accountValue);
            yearData.put("deathBenefit", new BigDecimal("100000"));
            demo.add(yearData);
        }
        
        return demo;
    }
    
    private BigDecimal getBigDecimal(Map<String, Object> map, String key, BigDecimal defaultValue) {
        Object value = map.get(key);
        if (value == null) return defaultValue;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (Exception e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
    
    private int getInt(Map<String, Object> map, String key, int defaultValue) {
        Object value = map.get(key);
        if (value == null) return defaultValue;
        if (value instanceof Number) return ((Number) value).intValue();
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (Exception e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}

