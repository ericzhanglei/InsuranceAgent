package com.insurance.productdata.repository;

import com.insurance.productdata.entity.InsuranceProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InsuranceProductRepository extends JpaRepository<InsuranceProduct, Long> {
    Optional<InsuranceProduct> findByProductCode(String productCode);
    
    Page<InsuranceProduct> findByProductType(String productType, Pageable pageable);
    
    Page<InsuranceProduct> findByCompanyId(Long companyId, Pageable pageable);
    
    Page<InsuranceProduct> findByProductTypeAndCompanyId(String productType, Long companyId, Pageable pageable);
    
    @Query("SELECT DISTINCT p FROM InsuranceProduct p WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "p.productName LIKE CONCAT('%', :keyword, '%') OR " +
           "p.productCode LIKE CONCAT('%', :keyword, '%')) AND " +
           "(:productType IS NULL OR p.productType = :productType) AND " +
           "(:companyId IS NULL OR p.companyId = :companyId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:startDate IS NULL OR p.launchDate >= :startDate) AND " +
           "(:endDate IS NULL OR p.launchDate <= :endDate)")
    Page<InsuranceProduct> searchProducts(
        @Param("keyword") String keyword,
        @Param("productType") String productType,
        @Param("companyId") Long companyId,
        @Param("status") String status,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );
    
    List<InsuranceProduct> findByIdIn(List<Long> productIds);
}

