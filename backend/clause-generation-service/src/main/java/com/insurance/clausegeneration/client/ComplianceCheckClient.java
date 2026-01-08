package com.insurance.clausegeneration.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "compliance-service", url = "${compliance.service-url}")
public interface ComplianceCheckClient {
    
    @PostMapping("/check/clause")
    Map<String, Object> checkClauseCompliance(@RequestBody Map<String, Object> request);
}

