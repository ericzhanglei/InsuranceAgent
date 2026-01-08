package com.insurance.productdata.repository;

import com.insurance.productdata.entity.ProductRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRateRepository extends JpaRepository<ProductRate, Long> {
    List<ProductRate> findByProductId(Long productId);
    
    List<ProductRate> findByProductIdAndRateType(Long productId, String rateType);
    
    List<ProductRate> findByProductIdIn(List<Long> productIds);
}

