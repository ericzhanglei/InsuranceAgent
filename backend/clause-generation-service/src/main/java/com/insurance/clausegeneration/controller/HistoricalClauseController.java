package com.insurance.clausegeneration.controller;

import com.insurance.clausegeneration.entity.HistoricalClause;
import com.insurance.clausegeneration.service.HistoricalClauseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/historical-clauses")
@RequiredArgsConstructor
@Slf4j
public class HistoricalClauseController {
    
    private final HistoricalClauseService historicalClauseService;
    
    /**
     * 根据产品类型查询历史条款
     */
    @GetMapping
    public ResponseEntity<List<HistoricalClause>> getHistoricalClauses(
            @RequestParam(required = false) String productType,
            @RequestParam(required = false) String insuranceCompany,
            @RequestParam(required = false) String keyword) {
        try {
            List<HistoricalClause> clauses;
            
            if (keyword != null && !keyword.isEmpty() && productType != null) {
                clauses = historicalClauseService.searchClauses(productType, keyword);
            } else if (productType != null && insuranceCompany != null) {
                clauses = historicalClauseService.getClausesByProductType(productType)
                    .stream()
                    .filter(c -> c.getInsuranceCompany().equals(insuranceCompany))
                    .toList();
            } else if (productType != null) {
                clauses = historicalClauseService.getClausesByProductType(productType);
            } else if (insuranceCompany != null) {
                clauses = historicalClauseService.getClausesByInsuranceCompany(insuranceCompany);
            } else {
                clauses = historicalClauseService.getLatestClausesByProductType("DIVIDEND");
            }
            
            return ResponseEntity.ok(clauses);
        } catch (Exception e) {
            log.error("查询历史条款失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取历史条款详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<HistoricalClause> getHistoricalClause(@PathVariable Long id) {
        return historicalClauseService.getClauseById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

