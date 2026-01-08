package com.insurance.regulation.service;

import com.insurance.regulation.entity.RegulationArticle;
import com.insurance.regulation.repository.RegulationArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 法规条款服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegulationArticleService {

    private final RegulationArticleRepository regulationArticleRepository;

    /**
     * 创建法规条款
     */
    @Transactional
    public RegulationArticle create(RegulationArticle article) {
        log.info("创建法规条款: {} - {}", article.getRegulationId(), article.getArticleNumber());
        return regulationArticleRepository.save(article);
    }

    /**
     * 批量创建法规条款
     */
    @Transactional
    public List<RegulationArticle> createBatch(List<RegulationArticle> articles) {
        log.info("批量创建法规条款，数量: {}", articles.size());
        return regulationArticleRepository.saveAll(articles);
    }

    /**
     * 根据ID查询
     */
    public Optional<RegulationArticle> findById(Long id) {
        return regulationArticleRepository.findById(id);
    }

    /**
     * 根据法规ID查询所有条款
     */
    public List<RegulationArticle> findByRegulationId(Long regulationId) {
        return regulationArticleRepository.findByRegulationId(regulationId);
    }

    /**
     * 根据条款编号查询
     */
    public Optional<RegulationArticle> findByArticleNumber(String articleNumber) {
        return regulationArticleRepository.findByArticleNumber(articleNumber);
    }

    /**
     * 根据法规ID和条款编号查询
     */
    public Optional<RegulationArticle> findByRegulationIdAndArticleNumber(Long regulationId, String articleNumber) {
        return regulationArticleRepository.findByRegulationIdAndArticleNumber(regulationId, articleNumber);
    }

    /**
     * 根据条款类型查询
     */
    public Page<RegulationArticle> findByArticleType(String articleType, Pageable pageable) {
        return regulationArticleRepository.findByArticleType(articleType, pageable);
    }

    /**
     * 全文搜索条款内容
     */
    public Page<RegulationArticle> searchByContent(String keyword, Pageable pageable) {
        return regulationArticleRepository.searchByContent(keyword, pageable);
    }

    /**
     * 更新法规条款
     */
    @Transactional
    public RegulationArticle update(RegulationArticle article) {
        log.info("更新法规条款: {}", article.getId());
        return regulationArticleRepository.save(article);
    }

    /**
     * 删除法规条款
     */
    @Transactional
    public void delete(Long id) {
        log.info("删除法规条款: {}", id);
        regulationArticleRepository.deleteById(id);
    }
}


