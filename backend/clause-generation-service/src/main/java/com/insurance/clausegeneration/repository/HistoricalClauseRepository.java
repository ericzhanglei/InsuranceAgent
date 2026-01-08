package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.HistoricalClause;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoricalClauseRepository extends JpaRepository<HistoricalClause, Long> {
    
    List<HistoricalClause> findByProductType(String productType);
    
    List<HistoricalClause> findByInsuranceCompany(String insuranceCompany);
    
    List<HistoricalClause> findByProductTypeAndInsuranceCompany(String productType, String insuranceCompany);
    
    @Query("SELECT h FROM HistoricalClause h WHERE h.productType = :productType AND " +
           "(h.productName LIKE %:keyword% OR h.insuranceCompany LIKE %:keyword%)")
    List<HistoricalClause> searchByKeyword(@Param("productType") String productType, 
                                            @Param("keyword") String keyword);
    
    @Query("SELECT h FROM HistoricalClause h WHERE h.productType = :productType ORDER BY h.releaseDate DESC")
    List<HistoricalClause> findLatestByProductType(@Param("productType") String productType);
}

