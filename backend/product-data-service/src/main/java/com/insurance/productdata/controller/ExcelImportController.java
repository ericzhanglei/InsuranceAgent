package com.insurance.productdata.controller;

import com.insurance.productdata.service.ExcelImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Excel导入控制器
 */
@RestController
@RequestMapping("/excel-import")
@RequiredArgsConstructor
@Slf4j
public class ExcelImportController {

    private final ExcelImportService excelImportService;

    /**
     * 导入Excel文件
     */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importExcel(
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "productType", defaultValue = "DIVIDEND") String productType
    ) {
        try {
            log.info("开始导入Excel文件，文件名: {}, 产品类型: {}", file.getOriginalFilename(), productType);
            
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "文件不能为空"));
            }

            // 验证文件类型
            String filename = file.getOriginalFilename();
            if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls") && !filename.endsWith(".csv"))) {
                return ResponseEntity.badRequest().body(Map.of("error", "只支持Excel文件（.xlsx或.xls）或CSV文件（.csv）"));
            }

            Map<String, Object> result;
            if (filename.endsWith(".csv")) {
                result = excelImportService.importCsv(file, productType);
            } else {
                result = excelImportService.importExcel(file, productType);
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("导入Excel文件失败", e);
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "导入失败: " + e.getMessage()));
        }
    }
}

