package com.insurance.productdata.controller;

import com.insurance.productdata.entity.InsuranceCompany;
import com.insurance.productdata.repository.InsuranceCompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 保险公司控制器
 */
@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
@Slf4j
public class CompanyController {

    private final InsuranceCompanyRepository companyRepository;

    /**
     * 获取所有保险公司列表
     */
    @GetMapping
    public ResponseEntity<List<InsuranceCompany>> getAllCompanies() {
        List<InsuranceCompany> companies = companyRepository.findByStatus("ACTIVE");
        return ResponseEntity.ok(companies);
    }

    /**
     * 根据ID获取保险公司
     */
    @GetMapping("/{id}")
    public ResponseEntity<InsuranceCompany> getCompany(@PathVariable Long id) {
        return companyRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}

