package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.ParameterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParameterConfigRepository extends JpaRepository<ParameterConfig, Long> {
    
    List<ParameterConfig> findByProductType(String productType);
    
    List<ParameterConfig> findByProductTypeAndParameterType(String productType, String parameterType);
}

