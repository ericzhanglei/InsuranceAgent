package com.insurance.clausegeneration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RiskPromptService {
    
    private final ObjectMapper objectMapper;
    
    /**
     * 生成风险提示
     */
    public String generateRiskPrompt(String productType, Map<String, Object> parameters) {
        switch (productType) {
            case "DIVIDEND":
                return generateDividendRiskPrompt();
            case "UNIVERSAL":
                return generateUniversalRiskPrompt();
            case "INVESTMENT":
                return generateInvestmentRiskPrompt();
            default:
                return "本产品存在投资风险，请仔细阅读条款。";
        }
    }
    
    /**
     * 生成风险告知问卷
     */
    public String generateRiskQuestionnaire(String productType, Map<String, Object> parameters) {
        try {
            List<Map<String, Object>> questions = new ArrayList<>();
            
            if ("INVESTMENT".equals(productType)) {
                questions = generateInvestmentQuestionnaire();
            } else if ("UNIVERSAL".equals(productType)) {
                questions = generateUniversalQuestionnaire();
            }
            
            Map<String, Object> questionnaire = new HashMap<>();
            questionnaire.put("productType", productType);
            questionnaire.put("questions", questions);
            
            return objectMapper.writeValueAsString(questionnaire);
        } catch (Exception e) {
            log.error("生成风险告知问卷失败", e);
            return "{}";
        }
    }
    
    private String generateDividendRiskPrompt() {
        return """
            风险提示：
            
            1. 分红不确定性：本产品为分红型保险，红利分配是不确定的。红利可能为零。
            
            2. 退保损失：投保人解除合同会遭受一定损失。
            
            3. 投资风险：本产品的红利分配与公司经营状况相关，存在投资风险。
            """;
    }
    
    private String generateUniversalRiskPrompt() {
        return """
            风险提示：
            
            1. 结算利率不确定性：本产品的实际结算利率是不确定的，可能高于或等于最低保证利率，也可能低于演示利率。
            
            2. 费用扣除影响：初始费用、账户管理费、风险保险费的扣除会减少个人账户价值。
            
            3. 退保损失：投保人解除合同会遭受一定损失，特别是在合同初期。
            
            4. 保额调整影响：调整保险金额可能影响风险保险费的扣除，进而影响个人账户价值。
            """;
    }
    
    private String generateInvestmentRiskPrompt() {
        return """
            风险提示：
            
            1. 投资收益不确定性：本产品的投资收益是不确定的，取决于投资账户的投资表现。
            
            2. 可能出现负收益：投资账户可能出现负收益，导致投资账户价值低于已交保险费。
            
            3. 本金损失风险：在最坏情况下，投资账户价值可能低于已交保险费，导致本金损失。
            
            4. 费用扣除影响：初始费用、账户管理费、风险保险费的扣除会减少投资账户价值。
            
            5. 退保损失：投保人解除合同会遭受一定损失，特别是在投资账户价值较低时。
            """;
    }
    
    private List<Map<String, Object>> generateInvestmentQuestionnaire() {
        List<Map<String, Object>> questions = new ArrayList<>();
        
        questions.add(createQuestion("您是否了解本产品的费用扣除项目？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解投资账户价值的计算方法？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解投资收益的不确定性？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解可能出现负收益和本金损失？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解退保可能产生的损失？", 
            Arrays.asList("是", "否")));
        
        return questions;
    }
    
    private List<Map<String, Object>> generateUniversalQuestionnaire() {
        List<Map<String, Object>> questions = new ArrayList<>();
        
        questions.add(createQuestion("您是否了解本产品的费用扣除项目？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解账户价值的计算方法？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解结算利率的不确定性？", 
            Arrays.asList("是", "否")));
        questions.add(createQuestion("您是否了解退保可能产生的损失？", 
            Arrays.asList("是", "否")));
        
        return questions;
    }
    
    private Map<String, Object> createQuestion(String question, List<String> options) {
        Map<String, Object> q = new HashMap<>();
        q.put("question", question);
        q.put("options", options);
        return q;
    }
}

