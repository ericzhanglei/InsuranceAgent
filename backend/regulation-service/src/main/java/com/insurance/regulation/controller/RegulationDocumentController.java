package com.insurance.regulation.controller;

import com.insurance.regulation.entity.RegulationDocument;
import com.insurance.regulation.service.ImportService;
import com.insurance.regulation.service.RegulationDocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * 法规文档控制器
 */
@RestController
@RequestMapping("/regulations/documents")
@RequiredArgsConstructor
@Slf4j
public class RegulationDocumentController {

    private final RegulationDocumentService regulationDocumentService;
    private final ImportService importService;

    /**
     * 创建法规文档
     */
    @PostMapping
    public ResponseEntity<RegulationDocument> create(@RequestBody RegulationDocument document) {
        RegulationDocument created = regulationDocumentService.create(document);
        return ResponseEntity.ok(created);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public ResponseEntity<RegulationDocument> getById(@PathVariable Long id) {
        Optional<RegulationDocument> document = regulationDocumentService.findById(id);
        return document.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 分页查询
     */
    @GetMapping
    public ResponseEntity<Page<RegulationDocument>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RegulationDocument> documents = regulationDocumentService.findAll(pageable);
        return ResponseEntity.ok(documents);
    }

    /**
     * 关键词搜索
     */
    @GetMapping("/search")
    public ResponseEntity<Page<RegulationDocument>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RegulationDocument> documents = regulationDocumentService.search(keyword, pageable);
        return ResponseEntity.ok(documents);
    }

    /**
     * 更新法规文档
     */
    @PutMapping("/{id}")
    public ResponseEntity<RegulationDocument> update(
            @PathVariable Long id,
            @RequestBody RegulationDocument document) {
        document.setId(id);
        RegulationDocument updated = regulationDocumentService.update(document);
        return ResponseEntity.ok(updated);
    }

    /**
     * 删除法规文档
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        regulationDocumentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 获取已解析成功的任务列表（用于导入）
     */
    @GetMapping("/import/parsing-tasks")
    public ResponseEntity<Map<String, Object>> getParsingTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        Map<String, Object> tasks = importService.getSuccessfulParsingTasks(page, size);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 获取解析结果预览
     */
    @GetMapping("/import/preview/{taskId}")
    public ResponseEntity<Map<String, Object>> getParsingPreview(@PathVariable String taskId) {
        Map<String, Object> preview = importService.getParsingResultPreview(taskId);
        return ResponseEntity.ok(preview);
    }

    /**
     * 从解析任务导入法规文档
     */
    @PostMapping("/import/from-parsing/{taskId}")
    public ResponseEntity<RegulationDocument> importFromParsing(@PathVariable String taskId) {
        RegulationDocument document = importService.importFromParsingTask(taskId);
        return ResponseEntity.ok(document);
    }
}


