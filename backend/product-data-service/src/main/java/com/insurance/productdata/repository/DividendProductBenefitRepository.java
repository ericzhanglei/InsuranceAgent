package com.insurance.productdata.repository;

import com.insurance.productdata.entity.DividendProductBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DividendProductBenefitRepository extends JpaRepository<DividendProductBenefit, Long> {
    List<DividendProductBenefit> findByProductId(Long productId);
    
    List<DividendProductBenefit> findByProductIdAndYear(Long productId, Integer year);
    
    List<DividendProductBenefit> findByProductIdOrderByYearDesc(Long productId);
    
    @Query("SELECT b FROM DividendProductBenefit b WHERE b.productId IN :productIds ORDER BY b.productId, b.year")
    List<DividendProductBenefit> findByProductIdIn(@Param("productIds") List<Long> productIds);
}

