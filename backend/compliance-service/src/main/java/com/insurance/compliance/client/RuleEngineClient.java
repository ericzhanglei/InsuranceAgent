package com.insurance.compliance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 规则引擎服务客户端
 */
@FeignClient(name = "rule-engine-service", url = "${services.rule-engine.url}")
public interface RuleEngineClient {

    /**
     * 规则匹配
     * @param request 匹配请求，包含content和ruleCategories
     * @return 匹配到的规则列表
     */
    @PostMapping("/rules/match")
    List<RuleMatchResult> matchRules(@RequestBody Map<String, Object> request);

    /**
     * 规则匹配结果
     */
    class RuleMatchResult {
        private Long id;
        private String ruleCode;
        private String ruleName;
        private String ruleCategory;
        private String ruleDescription;
        private String riskLevel;
        private String status;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getRuleCode() { return ruleCode; }
        public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }

        public String getRuleName() { return ruleName; }
        public void setRuleName(String ruleName) { this.ruleName = ruleName; }

        public String getRuleCategory() { return ruleCategory; }
        public void setRuleCategory(String ruleCategory) { this.ruleCategory = ruleCategory; }

        public String getRuleDescription() { return ruleDescription; }
        public void setRuleDescription(String ruleDescription) { this.ruleDescription = ruleDescription; }

        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}


