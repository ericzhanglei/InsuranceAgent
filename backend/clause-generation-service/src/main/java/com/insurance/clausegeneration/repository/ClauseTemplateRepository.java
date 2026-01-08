package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.ClauseTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClauseTemplateRepository extends JpaRepository<ClauseTemplate, Long> {
    
    List<ClauseTemplate> findByProductTypeAndStatus(String productType, String status);
    
    Optional<ClauseTemplate> findByTemplateNameAndProductType(String templateName, String productType);
    
    @Query("SELECT t FROM ClauseTemplate t WHERE t.productType = :productType AND t.status = 'ACTIVE' ORDER BY t.createTime DESC")
    List<ClauseTemplate> findActiveTemplatesByProductType(@Param("productType") String productType);
}

