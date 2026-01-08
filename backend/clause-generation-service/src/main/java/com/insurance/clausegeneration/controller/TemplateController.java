package com.insurance.clausegeneration.controller;

import com.insurance.clausegeneration.dto.TemplateRequest;
import com.insurance.clausegeneration.entity.ClauseTemplate;
import com.insurance.clausegeneration.service.TemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/templates")
@RequiredArgsConstructor
@Slf4j
public class TemplateController {
    
    private final TemplateService templateService;
    
    /**
     * 创建模板
     */
    @PostMapping
    public ResponseEntity<ClauseTemplate> createTemplate(@RequestBody TemplateRequest request) {
        try {
            ClauseTemplate template = new ClauseTemplate();
            template.setTemplateName(request.getTemplateName());
            template.setProductType(request.getProductType());
            template.setTemplateStructure(request.getTemplateStructure());
            template.setDescription(request.getDescription());
            template.setStatus(request.getStatus());
            template.setCreatedBy(request.getCreatedBy());
            
            ClauseTemplate created = templateService.createTemplate(template);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            log.error("创建模板失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 更新模板
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClauseTemplate> updateTemplate(
            @PathVariable Long id, @RequestBody TemplateRequest request) {
        try {
            ClauseTemplate template = new ClauseTemplate();
            template.setTemplateName(request.getTemplateName());
            template.setTemplateStructure(request.getTemplateStructure());
            template.setDescription(request.getDescription());
            template.setStatus(request.getStatus());
            template.setUpdatedBy(request.getCreatedBy());
            
            ClauseTemplate updated = templateService.updateTemplate(id, template);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("更新模板失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取模板列表
     */
    @GetMapping
    public ResponseEntity<List<ClauseTemplate>> getTemplates(
            @RequestParam(required = false) String productType) {
        try {
            List<ClauseTemplate> templates;
            if (productType != null && !productType.isEmpty()) {
                templates = templateService.getActiveTemplatesByProductType(productType);
            } else {
                templates = templateService.getAllTemplates();
            }
            return ResponseEntity.ok(templates);
        } catch (Exception e) {
            log.error("获取模板列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取模板详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClauseTemplate> getTemplate(@PathVariable Long id) {
        return templateService.getTemplateById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 删除模板
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        try {
            templateService.deleteTemplate(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除模板失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

