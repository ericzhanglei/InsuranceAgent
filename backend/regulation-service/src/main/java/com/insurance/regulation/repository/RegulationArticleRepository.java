package com.insurance.regulation.repository;

import com.insurance.regulation.entity.RegulationArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 法规条款Repository
 */
@Repository
public interface RegulationArticleRepository extends JpaRepository<RegulationArticle, Long> {

    /**
     * 根据法规ID查询所有条款
     */
    List<RegulationArticle> findByRegulationId(Long regulationId);

    /**
     * 根据法规ID和条款编号查询
     */
    Optional<RegulationArticle> findByRegulationIdAndArticleNumber(Long regulationId, String articleNumber);

    /**
     * 根据条款编号查询
     */
    Optional<RegulationArticle> findByArticleNumber(String articleNumber);

    /**
     * 根据条款类型查询
     */
    Page<RegulationArticle> findByArticleType(String articleType, Pageable pageable);

    /**
     * 根据法规ID和条款类型查询
     */
    List<RegulationArticle> findByRegulationIdAndArticleType(Long regulationId, String articleType);

    /**
     * 全文搜索条款内容
     */
    @Query("SELECT a FROM RegulationArticle a WHERE a.articleContent LIKE %:keyword%")
    Page<RegulationArticle> searchByContent(@Param("keyword") String keyword, Pageable pageable);
}


