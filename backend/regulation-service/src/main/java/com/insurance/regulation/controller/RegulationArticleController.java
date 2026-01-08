package com.insurance.regulation.controller;

import com.insurance.regulation.entity.RegulationArticle;
import com.insurance.regulation.service.RegulationArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 法规条款控制器
 */
@RestController
@RequestMapping("/regulations/articles")
@RequiredArgsConstructor
@Slf4j
public class RegulationArticleController {

    private final RegulationArticleService regulationArticleService;

    /**
     * 创建法规条款
     */
    @PostMapping
    public ResponseEntity<RegulationArticle> create(@RequestBody RegulationArticle article) {
        RegulationArticle created = regulationArticleService.create(article);
        return ResponseEntity.ok(created);
    }

    /**
     * 批量创建法规条款
     */
    @PostMapping("/batch")
    public ResponseEntity<List<RegulationArticle>> createBatch(@RequestBody List<RegulationArticle> articles) {
        List<RegulationArticle> created = regulationArticleService.createBatch(articles);
        return ResponseEntity.ok(created);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public ResponseEntity<RegulationArticle> getById(@PathVariable Long id) {
        Optional<RegulationArticle> article = regulationArticleService.findById(id);
        return article.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据法规ID查询所有条款
     */
    @GetMapping("/regulation/{regulationId}")
    public ResponseEntity<List<RegulationArticle>> getByRegulationId(@PathVariable Long regulationId) {
        List<RegulationArticle> articles = regulationArticleService.findByRegulationId(regulationId);
        return ResponseEntity.ok(articles);
    }

    /**
     * 根据条款编号查询
     */
    @GetMapping("/number/{articleNumber}")
    public ResponseEntity<RegulationArticle> getByArticleNumber(@PathVariable String articleNumber) {
        Optional<RegulationArticle> article = regulationArticleService.findByArticleNumber(articleNumber);
        return article.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 全文搜索条款内容
     */
    @GetMapping("/search")
    public ResponseEntity<Page<RegulationArticle>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RegulationArticle> articles = regulationArticleService.searchByContent(keyword, pageable);
        return ResponseEntity.ok(articles);
    }

    /**
     * 更新法规条款
     */
    @PutMapping("/{id}")
    public ResponseEntity<RegulationArticle> update(
            @PathVariable Long id,
            @RequestBody RegulationArticle article) {
        article.setId(id);
        RegulationArticle updated = regulationArticleService.update(article);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除法规条款
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        regulationArticleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}


