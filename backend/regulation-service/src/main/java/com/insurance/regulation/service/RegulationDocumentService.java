package com.insurance.regulation.service;

import com.insurance.regulation.entity.RegulationDocument;
import com.insurance.regulation.repository.RegulationDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 法规文档服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegulationDocumentService {

    private final RegulationDocumentRepository regulationDocumentRepository;

    /**
     * 创建法规文档
     */
    @Transactional
    public RegulationDocument create(RegulationDocument document) {
        log.info("创建法规文档: {}", document.getRegulationName());
        return regulationDocumentRepository.save(document);
    }

    /**
     * 根据ID查询
     */
    public Optional<RegulationDocument> findById(Long id) {
        return regulationDocumentRepository.findById(id);
    }

    /**
     * 根据法规名称查询
     */
    public Optional<RegulationDocument> findByRegulationName(String regulationName) {
        return regulationDocumentRepository.findByRegulationName(regulationName);
    }

    /**
     * 分页查询
     */
    public Page<RegulationDocument> findAll(Pageable pageable) {
        return regulationDocumentRepository.findByStatus("ACTIVE", pageable);
    }

    /**
     * 根据类型查询
     */
    public List<RegulationDocument> findByType(String regulationType) {
        return regulationDocumentRepository.findByRegulationType(regulationType);
    }

    /**
     * 关键词搜索
     */
    public Page<RegulationDocument> search(String keyword, Pageable pageable) {
        return regulationDocumentRepository.searchByKeyword(keyword, pageable);
    }

    /**
     * 更新法规文档
     */
    @Transactional
    public RegulationDocument update(RegulationDocument document) {
        log.info("更新法规文档: {}", document.getId());
        return regulationDocumentRepository.save(document);
    }

    /**
     * 删除法规文档（软删除）
     */
    @Transactional
    public void delete(Long id) {
        log.info("删除法规文档: {}", id);
        regulationDocumentRepository.findById(id).ifPresent(doc -> {
            doc.setStatus("DELETED");
            regulationDocumentRepository.save(doc);
        });
    }
}


