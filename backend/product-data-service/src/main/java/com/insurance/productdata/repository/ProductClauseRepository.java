package com.insurance.productdata.repository;

import com.insurance.productdata.entity.ProductClause;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductClauseRepository extends JpaRepository<ProductClause, Long> {
    List<ProductClause> findByProductId(Long productId);
    
    List<ProductClause> findByProductIdAndClauseType(Long productId, String clauseType);
    
    List<ProductClause> findByProductIdIn(List<Long> productIds);
}

