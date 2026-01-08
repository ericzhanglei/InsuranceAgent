package com.insurance.productdata.controller;

import com.insurance.productdata.dto.*;
import com.insurance.productdata.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 产品数据控制器
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * 搜索产品
     */
    @PostMapping("/search")
    public ResponseEntity<Page<ProductDTO>> searchProducts(@RequestBody ProductSearchRequest request) {
        log.info("搜索产品，关键词: {}, 产品类型: {}", request.getKeyword(), request.getProductType());
        Page<ProductDTO> products = productService.searchProducts(request);
        return ResponseEntity.ok(products);
    }

    /**
     * 获取产品详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * 对比产品
     */
    @PostMapping("/compare")
    public ResponseEntity<ProductComparisonResult> compareProducts(@RequestBody ProductComparisonRequest request) {
        log.info("对比产品，产品IDs: {}", request.getProductIds());
        ProductComparisonResult result = productService.compareProducts(request);
        return ResponseEntity.ok(result);
    }
}

