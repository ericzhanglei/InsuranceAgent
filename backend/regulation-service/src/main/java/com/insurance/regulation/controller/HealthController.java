package com.insurance.regulation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 */
@RestController
@RequestMapping
public class HealthController {

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "regulation-service");
        result.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(result);
    }

    /**
     * 根路径接口
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Insurance Compliance System - Regulation Service");
        result.put("version", "1.0.0");
        result.put("status", "running");
        return ResponseEntity.ok(result);
    }
}


