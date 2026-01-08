package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.GeneratedClause;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GeneratedClauseRepository extends JpaRepository<GeneratedClause, Long> {
    
    Optional<GeneratedClause> findByClauseId(String clauseId);
    
    List<GeneratedClause> findByProductType(String productType);
    
    List<GeneratedClause> findByStatus(String status);
    
    List<GeneratedClause> findByProductTypeAndStatus(String productType, String status);
    
    @Query("SELECT g FROM GeneratedClause g WHERE g.referenceProductId = :productId ORDER BY g.createTime DESC")
    List<GeneratedClause> findByReferenceProductId(@Param("productId") Long productId);
}

