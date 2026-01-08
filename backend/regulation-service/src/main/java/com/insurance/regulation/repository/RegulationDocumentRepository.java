package com.insurance.regulation.repository;

import com.insurance.regulation.entity.RegulationDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 法规文档Repository
 */
@Repository
public interface RegulationDocumentRepository extends JpaRepository<RegulationDocument, Long> {

    /**
     * 根据法规名称查询
     */
    Optional<RegulationDocument> findByRegulationName(String regulationName);

    /**
     * 根据法规类型查询
     */
    List<RegulationDocument> findByRegulationType(String regulationType);

    /**
     * 根据状态查询
     */
    Page<RegulationDocument> findByStatus(String status, Pageable pageable);

    /**
     * 根据法规名称模糊查询
     */
    @Query("SELECT r FROM RegulationDocument r WHERE r.regulationName LIKE %:keyword% AND r.status = 'ACTIVE'")
    Page<RegulationDocument> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据法规类型和状态查询
     */
    Page<RegulationDocument> findByRegulationTypeAndStatus(String regulationType, String status, Pageable pageable);
}


