package com.insurance.productdata.service;

import com.insurance.productdata.dto.*;
import com.insurance.productdata.entity.InsuranceProduct;
import com.insurance.productdata.repository.InsuranceProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 产品服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final InsuranceProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * 搜索产品
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(ProductSearchRequest request) {
        Pageable pageable = createPageable(request);
        Page<InsuranceProduct> products = productRepository.searchProducts(
            request.getKeyword(),
            request.getProductType(),
            request.getCompanyId(),
            request.getStatus(),
            request.getStartDate(),
            request.getEndDate(),
            pageable
        );
        // 在事务内完成所有转换，避免懒加载异常
        List<ProductDTO> dtos = products.getContent().stream()
            .map(productMapper::toDTO)
            .collect(Collectors.toList());
        
        // 排序：有历史分红数据的产品排在前面，没有的排在后面
        dtos.sort((a, b) -> {
            boolean aHasBenefits = a.getBenefits() != null && !a.getBenefits().isEmpty();
            boolean bHasBenefits = b.getBenefits() != null && !b.getBenefits().isEmpty();
            if (aHasBenefits && !bHasBenefits) return -1;
            if (!aHasBenefits && bHasBenefits) return 1;
            // 如果都有或都没有，按 latestYear 降序排列
            Integer aYear = a.getLatestYear();
            Integer bYear = b.getLatestYear();
            if (aYear == null && bYear == null) return 0;
            if (aYear == null) return 1;
            if (bYear == null) return -1;
            return bYear.compareTo(aYear);
        });
        
        return new PageImpl<>(dtos, pageable, products.getTotalElements());
    }

    /**
     * 获取产品详情
     */
    public ProductDTO getProductById(Long id) {
        return productRepository.findById(id)
            .map(productMapper::toDTO)
            .orElseThrow(() -> new RuntimeException("产品不存在: " + id));
    }

    /**
     * 对比产品
     */
    public ProductComparisonResult compareProducts(ProductComparisonRequest request) {
        List<Long> productIds = request.getProductIds();
        if (productIds == null || productIds.isEmpty() || productIds.size() < 2) {
            throw new RuntimeException("至少需要选择2个产品进行对比");
        }

        List<InsuranceProduct> products = productRepository.findByIdIn(productIds);
        if (products.size() != productIds.size()) {
            throw new RuntimeException("部分产品不存在");
        }

        ProductComparisonResult result = new ProductComparisonResult();
        result.setProducts(products.stream()
            .map(productMapper::toDTO)
            .collect(Collectors.toList()));

        // TODO: 实现收益对比、费率对比、条款对比逻辑
        // 这里先返回基础对比结果

        return result;
    }

    /**
     * 创建分页对象
     */
    private Pageable createPageable(ProductSearchRequest request) {
        Sort sort = Sort.by(
            "DESC".equalsIgnoreCase(request.getSortOrder()) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC,
            request.getSortBy()
        );
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }
}

