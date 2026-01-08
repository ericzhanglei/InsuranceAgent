package com.insurance.rule.controller;

import com.insurance.rule.entity.Rule;
import com.insurance.rule.service.RuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 规则控制器
 */
@RestController
@RequestMapping("/rules")
@RequiredArgsConstructor
@Slf4j
public class RuleController {

    private final RuleService ruleService;

    /**
     * 创建规则
     */
    @PostMapping
    public ResponseEntity<Rule> create(@RequestBody Rule rule) {
        Rule created = ruleService.create(rule);
        return ResponseEntity.ok(created);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public ResponseEntity<Rule> getById(@PathVariable Long id) {
        Optional<Rule> rule = ruleService.findById(id);
        return rule.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 分页查询
     */
    @GetMapping
    public ResponseEntity<Page<Rule>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("收到规则列表查询请求，page: {}, size: {}", page, size);
        long startTime = System.currentTimeMillis();
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Rule> rules = ruleService.findAll(pageable);
            long duration = System.currentTimeMillis() - startTime;
            log.info("规则列表查询完成，耗时: {}ms, 总数: {}", duration, rules.getTotalElements());
            return ResponseEntity.ok(rules);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("规则列表查询失败，耗时: {}ms", duration, e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 根据分类查询
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Rule>> getByCategory(@PathVariable String category) {
        List<Rule> rules = ruleService.findByCategory(category);
        return ResponseEntity.ok(rules);
    }

    /**
     * 规则匹配
     */
    @PostMapping("/match")
    public ResponseEntity<List<Rule>> matchRules(
            @RequestBody Map<String, Object> request) {
        log.info("========== 收到规则匹配请求 ==========");
        log.info("请求参数类型: {}", request.getClass().getName());
        log.info("请求参数键: {}", request.keySet());
        
        String content = (String) request.get("content");
        @SuppressWarnings("unchecked")
        List<String> categories = (List<String>) request.get("ruleCategories");
        
        log.info("内容: {}", content != null ? (content.length() > 200 ? content.substring(0, 200) + "..." : content) : "NULL");
        log.info("内容长度: {}", content != null ? content.length() : 0);
        log.info("规则分类: {}", categories);
        
        if (content == null || content.trim().isEmpty()) {
            log.warn("内容为空，返回空列表");
            return ResponseEntity.ok(new java.util.ArrayList<>());
        }
        
        if (categories == null || categories.isEmpty()) {
            log.warn("规则分类为空，返回空列表");
            return ResponseEntity.ok(new java.util.ArrayList<>());
        }
        
        List<Rule> matchedRules = ruleService.matchRules(content, categories);
        
        log.info("========== 匹配完成 ==========");
        log.info("返回匹配结果: {} 条规则", matchedRules.size());
        for (Rule rule : matchedRules) {
            log.info("匹配到的规则: {} - {}", rule.getRuleCode(), rule.getRuleName());
        }
        
        return ResponseEntity.ok(matchedRules);
    }

    /**
     * 更新规则
     */
    @PutMapping("/{id}")
    public ResponseEntity<Rule> update(
            @PathVariable Long id,
            @RequestBody Rule rule) {
        rule.setId(id);
        Rule updated = ruleService.update(rule);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}


