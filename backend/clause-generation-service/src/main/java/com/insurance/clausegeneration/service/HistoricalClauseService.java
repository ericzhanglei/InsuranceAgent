package com.insurance.clausegeneration.service;

import com.insurance.clausegeneration.entity.HistoricalClause;
import com.insurance.clausegeneration.repository.HistoricalClauseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HistoricalClauseService {
    
    private final HistoricalClauseRepository historicalClauseRepository;
    
    /**
     * 保存历史条款
     */
    @Transactional
    public HistoricalClause saveHistoricalClause(HistoricalClause clause) {
        return historicalClauseRepository.save(clause);
    }
    
    /**
     * 根据产品类型查询历史条款
     */
    public List<HistoricalClause> getClausesByProductType(String productType) {
        return historicalClauseRepository.findByProductType(productType);
    }
    
    /**
     * 根据保险公司查询历史条款
     */
    public List<HistoricalClause> getClausesByInsuranceCompany(String insuranceCompany) {
        return historicalClauseRepository.findByInsuranceCompany(insuranceCompany);
    }
    
    /**
     * 搜索历史条款
     */
    public List<HistoricalClause> searchClauses(String productType, String keyword) {
        return historicalClauseRepository.searchByKeyword(productType, keyword);
    }
    
    /**
     * 获取最新的历史条款
     */
    public List<HistoricalClause> getLatestClausesByProductType(String productType) {
        return historicalClauseRepository.findLatestByProductType(productType);
    }
    
    /**
     * 根据ID获取历史条款
     */
    public java.util.Optional<HistoricalClause> getClauseById(Long id) {
        return historicalClauseRepository.findById(id);
    }
}

