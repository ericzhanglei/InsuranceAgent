package com.insurance.clausegeneration.service;

import com.insurance.clausegeneration.entity.ClauseTemplate;
import com.insurance.clausegeneration.repository.ClauseTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {
    
    private final ClauseTemplateRepository templateRepository;
    
    /**
     * 创建模板
     */
    @Transactional
    public ClauseTemplate createTemplate(ClauseTemplate template) {
        template.setCreateTime(java.time.LocalDateTime.now());
        template.setUpdateTime(java.time.LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    /**
     * 更新模板
     */
    @Transactional
    public ClauseTemplate updateTemplate(Long id, ClauseTemplate template) {
        ClauseTemplate existing = templateRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("模板不存在: " + id));
        
        existing.setTemplateName(template.getTemplateName());
        existing.setTemplateStructure(template.getTemplateStructure());
        existing.setDescription(template.getDescription());
        existing.setStatus(template.getStatus());
        existing.setUpdatedBy(template.getUpdatedBy());
        
        // 版本号自动递增
        String currentVersion = existing.getVersion();
        String[] parts = currentVersion.split("\\.");
        int minorVersion = Integer.parseInt(parts[1]) + 1;
        existing.setVersion(parts[0] + "." + minorVersion);
        
        existing.setUpdateTime(java.time.LocalDateTime.now());
        return templateRepository.save(existing);
    }
    
    /**
     * 根据产品类型获取活动模板
     */
    public List<ClauseTemplate> getActiveTemplatesByProductType(String productType) {
        return templateRepository.findActiveTemplatesByProductType(productType);
    }
    
    /**
     * 根据ID获取模板
     */
    public Optional<ClauseTemplate> getTemplateById(Long id) {
        return templateRepository.findById(id);
    }
    
    /**
     * 删除模板
     */
    @Transactional
    public void deleteTemplate(Long id) {
        templateRepository.deleteById(id);
    }
    
    /**
     * 获取所有模板
     */
    public List<ClauseTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }
}

