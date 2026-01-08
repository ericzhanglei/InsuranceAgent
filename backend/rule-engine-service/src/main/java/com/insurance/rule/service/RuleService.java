package com.insurance.rule.service;

import com.insurance.rule.entity.Rule;
import com.insurance.rule.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 规则服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RuleService {

    private final RuleRepository ruleRepository;

    /**
     * 创建规则
     */
    @Transactional
    public Rule create(Rule rule) {
        log.info("创建规则: {}", rule.getRuleCode());
        return ruleRepository.save(rule);
    }

    /**
     * 根据ID查询
     */
    public Optional<Rule> findById(Long id) {
        return ruleRepository.findById(id);
    }

    /**
     * 根据规则编码查询
     */
    public Optional<Rule> findByRuleCode(String ruleCode) {
        return ruleRepository.findByRuleCode(ruleCode);
    }

    /**
     * 分页查询
     */
    public Page<Rule> findAll(Pageable pageable) {
        log.info("开始查询规则列表，页码: {}, 每页大小: {}", pageable.getPageNumber(), pageable.getPageSize());
        long startTime = System.currentTimeMillis();
        try {
            Page<Rule> result = ruleRepository.findByStatus("ACTIVE", pageable);
            long duration = System.currentTimeMillis() - startTime;
            log.info("查询规则列表完成，耗时: {}ms, 结果数量: {}", duration, result.getTotalElements());
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("查询规则列表失败，耗时: {}ms", duration, e);
            throw e;
        }
    }

    /**
     * 根据分类查询
     */
    public List<Rule> findByCategory(String category) {
        log.info("开始根据分类查询规则，分类: {}", category);
        long startTime = System.currentTimeMillis();
        try {
            List<Rule> result = ruleRepository.findByRuleCategoryAndStatus(category, "ACTIVE");
            long duration = System.currentTimeMillis() - startTime;
            log.info("根据分类查询规则完成，耗时: {}ms, 结果数量: {}", duration, result.size());
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("根据分类查询规则失败，耗时: {}ms", duration, e);
            throw e;
        }
    }

    /**
     * 更新规则
     */
    @Transactional
    public Rule update(Rule rule) {
        log.info("更新规则: {}", rule.getId());
        return ruleRepository.save(rule);
    }

    /**
     * 删除规则（软删除）
     */
    @Transactional
    public void delete(Long id) {
        log.info("删除规则: {}", id);
        ruleRepository.findById(id).ifPresent(rule -> {
            rule.setStatus("INACTIVE");
            ruleRepository.save(rule);
        });
    }

    /**
     * 规则匹配
     */
    public List<Rule> matchRules(String content, List<String> categories) {
        log.info("========== 开始规则匹配 ==========");
        log.info("内容长度: {}", content != null ? content.length() : 0);
        log.info("规则分类: {}", categories);
        if (content != null && content.length() > 0) {
            log.info("内容预览（前200字符）: {}", content.substring(0, Math.min(200, content.length())));
        }
        
        if (content == null || content.trim().isEmpty()) {
            log.warn("匹配内容为空");
            return new java.util.ArrayList<>();
        }
        
        // 1. 根据分类筛选规则
        List<Rule> candidateRules = new java.util.ArrayList<>();
        if (categories != null && !categories.isEmpty()) {
            for (String category : categories) {
                log.info("查询分类规则: {}", category);
                List<Rule> rules = ruleRepository.findByRuleCategoryAndStatus(category, "ACTIVE");
                log.info("分类 {} 找到 {} 条规则", category, rules.size());
                candidateRules.addAll(rules);
            }
        } else {
            // 如果没有指定分类，使用所有启用的规则
            log.info("未指定分类，查询所有启用规则");
            List<Rule> allRules = ruleRepository.findAll();
            candidateRules = allRules.stream()
                    .filter(rule -> "ACTIVE".equals(rule.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        }
        
        log.info("候选规则总数: {}", candidateRules.size());
        for (Rule rule : candidateRules) {
            log.info("候选规则: {} - {} - 表达式: {}", 
                rule.getRuleCode(), rule.getRuleName(), 
                rule.getRuleExpression() != null ? rule.getRuleExpression() : "NULL");
        }
        
        // 2. 使用规则表达式匹配内容
        List<Rule> matchedRules = new java.util.ArrayList<>();
        for (Rule rule : candidateRules) {
            log.info("开始匹配规则: {} - {}", rule.getRuleCode(), rule.getRuleName());
            boolean matched = isRuleMatched(rule, content);
            log.info("规则 {} 匹配结果: {}", rule.getRuleCode(), matched);
            if (matched) {
                // 如果规则没有设置风险等级，根据规则名称或规则编码设置默认风险等级
                if (rule.getRiskLevel() == null || rule.getRiskLevel().trim().isEmpty()) {
                    String defaultRiskLevel = determineDefaultRiskLevel(rule);
                    rule.setRiskLevel(defaultRiskLevel);
                    log.info("规则 {} 未设置风险等级，使用默认值: {}", rule.getRuleCode(), defaultRiskLevel);
                }
                matchedRules.add(rule);
                log.info("✓ 规则匹配成功: {} - {} - 风险等级: {}", 
                    rule.getRuleCode(), rule.getRuleName(), rule.getRiskLevel());
            }
        }
        
        log.info("========== 匹配完成，共匹配到 {} 条规则 ==========", matchedRules.size());
        return matchedRules;
    }
    
    /**
     * 判断规则是否匹配内容
     */
    private boolean isRuleMatched(Rule rule, String content) {
        String ruleExpression = rule.getRuleExpression();
        String ruleContent = rule.getRuleContent();
        String ruleName = rule.getRuleName();
        String ruleCode = rule.getRuleCode();
        
        // 方法1：优先使用规则表达式（如果配置了）
        if (ruleExpression != null && !ruleExpression.trim().isEmpty()) {
            log.info("尝试使用规则表达式匹配: {}", ruleExpression);
            try {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ruleExpression, 
                    java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.DOTALL);
                java.util.regex.Matcher matcher = pattern.matcher(content);
                if (matcher.find()) {
                    log.info("✓ 规则表达式匹配成功: {} - 匹配位置: {}", rule.getRuleCode(), matcher.start());
                    
                    // 白名单机制：检查是否应该排除此匹配
                    if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                        log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                        return false;
                    }
                    
                    return true;
                } else {
                    log.info("规则表达式未匹配: {}", rule.getRuleCode());
                }
            } catch (Exception e) {
                log.warn("规则表达式解析失败，使用关键词匹配: {} - 错误: {}", ruleExpression, e.getMessage());
            }
        } else {
            log.info("规则 {} 未配置规则表达式", rule.getRuleCode());
        }
        
        // 方法2：使用规则内容作为正则表达式（如果配置了）
        if (ruleContent != null && !ruleContent.trim().isEmpty()) {
            try {
                // 检查是否包含正则表达式特征
                if (ruleContent.contains(".*") || ruleContent.contains("|") || ruleContent.contains("(")) {
                    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ruleContent, 
                        java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.DOTALL);
                    java.util.regex.Matcher matcher = pattern.matcher(content);
                    if (matcher.find()) {
                        log.debug("规则内容（正则）匹配成功: {}", rule.getRuleCode());
                        // 白名单机制：检查是否应该排除此匹配
                        if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                            log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                            return false;
                        }
                        return true;
                    }
                }
            } catch (Exception e) {
                // 不是正则表达式，继续使用关键词匹配
            }
        }
        
        // 方法3：使用规则名称中的关键词匹配
        if (ruleName != null && !ruleName.trim().isEmpty()) {
            String[] keywords = extractKeywords(ruleName);
            int matchCount = 0;
            for (String keyword : keywords) {
                if (content.contains(keyword)) {
                    matchCount++;
                }
            }
            // 如果匹配到50%以上的关键词，认为匹配成功
            if (keywords.length > 0 && matchCount * 2 >= keywords.length) {
                log.debug("规则名称关键词匹配成功: {} (匹配关键词: {}/{})", 
                    rule.getRuleCode(), matchCount, keywords.length);
                // 白名单机制：检查是否应该排除此匹配
                if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                    log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                    return false;
                }
                return true;
            }
        }
        
        // 方法4：使用规则内容中的关键词匹配
        if (ruleContent != null && !ruleContent.trim().isEmpty()) {
            String[] keywords = extractKeywords(ruleContent);
            int matchCount = 0;
            for (String keyword : keywords) {
                if (content.contains(keyword)) {
                    matchCount++;
                }
            }
            if (keywords.length > 0 && matchCount * 2 >= keywords.length) {
                log.debug("规则内容关键词匹配成功: {} (匹配关键词: {}/{})", 
                    rule.getRuleCode(), matchCount, keywords.length);
                // 白名单机制：检查是否应该排除此匹配
                if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                    log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                    return false;
                }
                return true;
            }
        }
        
        // 方法5：针对特定规则的关键词组合匹配（用于RULE-001等规则）
        // 如果规则名称包含"未按照规定使用"或"未备案"或"条款费率"，检查内容中是否同时包含相关关键词
        if (ruleName != null && (ruleName.contains("未按照规定使用") || ruleName.contains("未备案") || ruleName.contains("条款费率") || rule.getRuleCode().contains("RULE-001"))) {
            log.info("尝试方法5：关键词组合匹配 - 规则: {} - 规则名称: {}", rule.getRuleCode(), ruleName);
            // 检查是否包含"费率表"或"条款费率"或"保险费率"，以及"未备案"或"未经批准"
            boolean hasRateKeyword = content.contains("费率表") || 
                                     content.contains("条款费率") || 
                                     content.contains("保险费率");
            boolean hasViolationKeyword = content.contains("未备案") || 
                                         content.contains("未经批准") || 
                                         content.contains("未按照规定使用") ||
                                         content.contains("未向监管机构备案");
            log.info("方法5检查 - 费率关键词匹配: {} (费率表/条款费率/保险费率)", hasRateKeyword);
            log.info("方法5检查 - 违规关键词匹配: {} (未备案/未经批准/未按照规定使用/未向监管机构备案)", hasViolationKeyword);
            if (hasRateKeyword && hasViolationKeyword) {
                log.info("✓ 规则特定关键词组合匹配成功: {} (费率关键词+违规关键词)", rule.getRuleCode());
                // 白名单机制：检查是否应该排除此匹配
                if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                    log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                    return false;
                }
                return true;
            } else {
                log.info("方法5匹配失败: 费率关键词={}, 违规关键词={}", hasRateKeyword, hasViolationKeyword);
            }
        }
        
        // 方法6：直接检查内容中是否包含规则名称中的关键短语
        if (ruleName != null && !ruleName.trim().isEmpty()) {
            // 提取规则名称中的关键短语（3-10个字符）
            String[] phrases = extractPhrases(ruleName);
            for (String phrase : phrases) {
                if (content.contains(phrase)) {
                    log.debug("规则名称短语匹配成功: {} (短语: {})", rule.getRuleCode(), phrase);
                    // 白名单机制：检查是否应该排除此匹配
                    if (shouldExcludeMatch(ruleCode, ruleName, content)) {
                        log.info("⚠ 规则 {} 匹配成功，但被白名单机制排除", rule.getRuleCode());
                        return false;
                    }
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * 白名单机制：检查是否应该排除匹配结果
     * 如果文档中明确说明了相关内容，即使匹配到规则表达式，也不判定为违规
     */
    private boolean shouldExcludeMatch(String ruleCode, String ruleName, String content) {
        // RULE-021: 未披露保险金给付条件
        // 如果文档中明确说明了"给付条件"、"给付标准"、"给付方式"等，排除匹配
        if (ruleCode != null && ruleCode.contains("RULE-021")) {
            log.info("检查RULE-021白名单条件");
            
            // 白名单关键词：如果文档中包含这些关键词，说明已经披露了给付条件
            String[] whitelistKeywords = {
                "给付条件",
                "给付标准", 
                "给付方式",
                "理赔条件",
                "保险金给付条件",
                "保险金给付标准",
                "保险金给付方式",
                "给付金额",
                "给付时间",
                "给付期限",
                "给付比例",
                "给付计算方法",
                "给付计算公式",
                "保险金申请条件",
                "申请条件",
                "理赔条件",
                "给付要求",
                "给付规定"
            };
            
            // 检查文档中是否包含白名单关键词
            for (String keyword : whitelistKeywords) {
                if (content.contains(keyword)) {
                    log.info("✓ 文档中包含白名单关键词: {}，排除RULE-021匹配", keyword);
                    return true; // 排除匹配
                }
            }
            
            // 额外检查：如果文档中同时包含"保险金给付"和"条件"、"标准"、"方式"等关键词
            // 即使没有直接说"给付条件"，也可能已经说明了相关内容
            boolean hasPaymentKeyword = content.contains("保险金给付") || 
                                       content.contains("保险金申请") ||
                                       content.contains("理赔申请") ||
                                       content.contains("申请保险金");
            boolean hasConditionKeyword = content.contains("条件") || 
                                         content.contains("标准") ||
                                         content.contains("方式") ||
                                         content.contains("金额") ||
                                         content.contains("时间") ||
                                         content.contains("要求") ||
                                         content.contains("规定");
            
            if (hasPaymentKeyword && hasConditionKeyword) {
                log.info("检测到保险金给付相关关键词和条件/标准/方式关键词，进行上下文检查");
                
                // 查找所有"保险金给付"、"保险金申请"等关键词的位置
                java.util.List<Integer> paymentPositions = new java.util.ArrayList<>();
                String[] paymentKeywords = {"保险金给付", "保险金申请", "理赔申请", "申请保险金"};
                for (String keyword : paymentKeywords) {
                    int index = 0;
                    while ((index = content.indexOf(keyword, index)) != -1) {
                        paymentPositions.add(index);
                        index += keyword.length();
                    }
                }
                
                // 对每个"保险金给付"位置，检查附近是否有"条件"、"标准"、"方式"等关键词
                for (Integer paymentIndex : paymentPositions) {
                    // 扩大上下文范围到前后500字符
                    String context = content.substring(
                        Math.max(0, paymentIndex - 200),
                        Math.min(content.length(), paymentIndex + 500)
                    );
                    
                    // 检查上下文中是否包含条件说明的关键词
                    String[] conditionKeywords = {"条件", "标准", "方式", "要求", "规定", "金额", "时间", "期限", "比例"};
                    for (String condKeyword : conditionKeywords) {
                        if (context.contains(condKeyword)) {
                            // 进一步检查：确保"条件"等关键词不是在"未说明"、"未披露"等负面表述中
                            int condIndex = context.indexOf(condKeyword);
                            String beforeCond = context.substring(Math.max(0, condIndex - 20), condIndex);
                            if (!beforeCond.contains("未") && !beforeCond.contains("不") && !beforeCond.contains("无")) {
                                log.info("✓ 文档中在保险金给付相关内容附近（位置{}）包含条件/标准/方式说明（关键词: {}），排除RULE-021匹配", 
                                    paymentIndex, condKeyword);
                                return true; // 排除匹配
                            }
                        }
                    }
                }
            }
            
            log.info("RULE-021白名单检查：未找到排除条件，保持匹配结果");
        }
        
        // 可以在这里添加其他规则的白名单机制
        // 例如：RULE-020（费用结构未披露）的白名单检查
        
        return false; // 不排除匹配
    }
    
    /**
     * 根据规则名称或规则编码确定默认风险等级
     */
    private String determineDefaultRiskLevel(Rule rule) {
        String ruleCode = rule.getRuleCode();
        String ruleName = rule.getRuleName();
        
        // 高风险规则：未披露、未备案、虚假、欺骗等
        if (ruleCode != null) {
            if (ruleCode.contains("RULE-001") || ruleCode.contains("RULE-011") || 
                ruleCode.contains("RULE-012") || ruleCode.contains("RULE-021") ||
                ruleCode.contains("RULE-023") || ruleCode.contains("RULE-024") ||
                ruleCode.contains("RULE-025")) {
                return "高风险";
            }
        }
        
        if (ruleName != null) {
            if (ruleName.contains("未披露") || ruleName.contains("未备案") || 
                ruleName.contains("虚假") || ruleName.contains("欺骗") ||
                ruleName.contains("诱导") || ruleName.contains("不一致") ||
                ruleName.contains("不匹配")) {
                return "高风险";
            }
        }
        
        // 中风险规则：不明确、不完整、缺失等
        if (ruleCode != null) {
            if (ruleCode.contains("RULE-004") || ruleCode.contains("RULE-005") ||
                ruleCode.contains("RULE-007") || ruleCode.contains("RULE-008") ||
                ruleCode.contains("RULE-009") || ruleCode.contains("RULE-010") ||
                ruleCode.contains("RULE-013") || ruleCode.contains("RULE-016") ||
                ruleCode.contains("RULE-017") || ruleCode.contains("RULE-018") ||
                ruleCode.contains("RULE-019") || ruleCode.contains("RULE-020") ||
                ruleCode.contains("RULE-022")) {
                return "中风险";
            }
        }
        
        if (ruleName != null) {
            if (ruleName.contains("不明确") || ruleName.contains("不完整") ||
                ruleName.contains("缺失") || ruleName.contains("未说明") ||
                ruleName.contains("未告知") || ruleName.contains("未提示")) {
                return "中风险";
            }
        }
        
        // 默认中风险
        return "中风险";
    }
    
    /**
     * 从文本中提取关键词
     */
    private String[] extractKeywords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        
        // 提取中文关键词（2-10个字符）
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("[\\u4e00-\\u9fa5]{2,10}");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        java.util.Set<String> keywords = new java.util.HashSet<>();
        
        while (matcher.find()) {
            String keyword = matcher.group();
            // 过滤掉常见的停用词
            if (!isStopWord(keyword)) {
                keywords.add(keyword);
            }
        }
        
        return keywords.toArray(new String[0]);
    }
    
    /**
     * 判断是否为停用词
     */
    private boolean isStopWord(String word) {
        String[] stopWords = {
            "的", "了", "在", "是", "和", "与", "或", "及", "等", "为", "有", "不", "无",
            "规定", "要求", "应当", "必须", "可以", "禁止", "不得"
        };
        // 注意：不把"未"作为停用词，因为"未备案"是重要的违规关键词
        for (String stopWord : stopWords) {
            if (word.equals(stopWord)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 从文本中提取短语（3-10个字符的连续中文）
     */
    private String[] extractPhrases(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        
        java.util.Set<String> phrases = new java.util.HashSet<>();
        
        // 提取3-10个字符的短语
        for (int len = 10; len >= 3; len--) {
            for (int i = 0; i <= text.length() - len; i++) {
                String phrase = text.substring(i, i + len);
                // 只保留包含中文的短语
                if (phrase.matches(".*[\\u4e00-\\u9fa5].*")) {
                    phrases.add(phrase);
                }
            }
        }
        
        // 过滤掉常见的无意义短语
        java.util.List<String> filteredPhrases = new java.util.ArrayList<>();
        for (String phrase : phrases) {
            if (!isStopPhrase(phrase)) {
                filteredPhrases.add(phrase);
            }
        }
        
        return filteredPhrases.toArray(new String[0]);
    }
    
    /**
     * 判断是否为无意义的短语
     */
    private boolean isStopPhrase(String phrase) {
        // 过滤掉只包含停用词的短语
        String[] stopWords = {"的", "了", "在", "是", "和", "与", "或", "及", "等", "为", "有"};
        for (String stopWord : stopWords) {
            if (phrase.equals(stopWord) || phrase.matches("^" + stopWord + "+$")) {
                return true;
            }
        }
        return false;
    }
}


