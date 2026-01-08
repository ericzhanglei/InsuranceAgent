package com.insurance.productdata.repository;

import com.insurance.productdata.entity.InsuranceCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InsuranceCompanyRepository extends JpaRepository<InsuranceCompany, Long> {
    Optional<InsuranceCompany> findByCompanyCode(String companyCode);
    List<InsuranceCompany> findByStatus(String status);
    List<InsuranceCompany> findByCompanyNameContaining(String name);
}

