package com.insurance.clausegeneration.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "product-data-service", url = "${product-data.service-url}")
public interface ProductDataClient {
    
    @GetMapping("/products/{productId}")
    Map<String, Object> getProductById(@PathVariable("productId") Long productId);
    
    @GetMapping("/companies")
    java.util.List<Map<String, Object>> getAllCompanies();
}

