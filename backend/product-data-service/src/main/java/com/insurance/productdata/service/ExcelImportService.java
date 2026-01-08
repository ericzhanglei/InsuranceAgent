package com.insurance.productdata.service;

import com.insurance.productdata.entity.*;
import com.insurance.productdata.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Excel导入服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelImportService {

    private final InsuranceCompanyRepository companyRepository;
    private final InsuranceProductRepository productRepository;
    private final DividendProductBenefitRepository benefitRepository;

    /**
     * 导入Excel文件
     */
    @Transactional
    public Map<String, Object> importExcel(MultipartFile file, String productType) throws Exception {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failedCount = 0;
        List<String> errors = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new RuntimeException("Excel文件为空或格式不正确");
            }

            // 读取表头，确定列索引
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new RuntimeException("Excel文件没有表头");
            }

            Map<String, Integer> columnIndexMap = new HashMap<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String headerValue = getCellValueAsString(cell).trim();
                    if (!headerValue.isEmpty()) {
                        // 存储原始列名
                        columnIndexMap.put(headerValue, i);
                        // 也存储去除空格和特殊字符的版本
                        String normalized = headerValue.replaceAll("\\s+", "").replaceAll("[（）()]", "");
                        if (!normalized.equals(headerValue)) {
                            columnIndexMap.put(normalized, i);
                        }
                    }
                }
            }

            log.info("Excel列映射 (共{}列): {}", columnIndexMap.size(), columnIndexMap);
            log.info("Excel总行数: {}", sheet.getLastRowNum() + 1);

            // 从第二行开始读取数据
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    log.debug("第{}行为空，跳过", rowIndex + 1);
                    continue;
                }

                // 检查是否为空行
                boolean isEmptyRow = true;
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    if (cell != null) {
                        String cellValue = getCellValueAsString(cell);
                        if (cellValue != null && !cellValue.trim().isEmpty()) {
                            isEmptyRow = false;
                            break;
                        }
                    }
                }
                
                if (isEmptyRow) {
                    log.debug("第{}行为空行，跳过", rowIndex + 1);
                    continue;
                }

                try {
                    // 解析产品数据
                    Map<String, Object> productData = parseProductRow(row, columnIndexMap, productType, rowIndex + 1);
                    
                    // 验证产品名称
                    String productName = (String) productData.get("productName");
                    if (productName == null || productName.trim().isEmpty()) {
                        throw new RuntimeException("产品名称不能为空");
                    }
                    
                    // 导入产品
                    importProduct(productData, productType);
                    successCount++;
                    log.info("成功导入第{}行数据，产品名称: {}", rowIndex + 1, productName);
                } catch (Exception e) {
                    log.error("导入第{}行数据失败: {}", rowIndex + 1, e.getMessage());
                    errors.add(String.format("第%d行: %s", rowIndex + 1, e.getMessage()));
                    failedCount++;
                }
            }

            result.put("successCount", successCount);
            result.put("failedCount", failedCount);
            result.put("errors", errors);
            result.put("totalRows", sheet.getLastRowNum());

        } catch (Exception e) {
            log.error("导入Excel文件失败", e);
            throw new RuntimeException("导入Excel文件失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 导入CSV文件
     */
    @Transactional
    public Map<String, Object> importCsv(MultipartFile file, String productType) throws Exception {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failedCount = 0;
        List<String> errors = new ArrayList<>();

        // 先读取文件字节，然后检测编码
        byte[] fileBytes = file.getInputStream().readAllBytes();
        java.nio.charset.Charset charset = detectCharset(fileBytes);
        log.info("检测到CSV文件编码: {}", charset.name());
        
        String content = new String(fileBytes, charset);
        List<String> lines = Arrays.asList(content.split("\\r?\\n"));

        if (lines.isEmpty()) {
            throw new RuntimeException("CSV文件为空");
        }

        try {
            // 查找表头行（包含"序号"或"名称"的行）
            int headerRowIndex = -1;
            for (int i = 0; i < Math.min(5, lines.size()); i++) {
                String headerLine = lines.get(i);
                if (headerLine.contains("序号") || headerLine.contains("名称") || headerLine.contains("产品名称")) {
                    headerRowIndex = i;
                    break;
                }
            }

            if (headerRowIndex == -1) {
                throw new RuntimeException("找不到CSV表头行");
            }

            // 解析表头
            String[] headers = parseCsvLine(lines.get(headerRowIndex));
            Map<String, Integer> columnIndexMap = new HashMap<>();
            for (int i = 0; i < headers.length; i++) {
                String header = headers[i].trim();
                if (!header.isEmpty()) {
                    columnIndexMap.put(header, i);
                }
            }

            log.info("CSV列映射 (共{}列): {}", columnIndexMap.size(), columnIndexMap);
            log.info("CSV总行数: {}", lines.size());

            // 从表头下一行开始读取数据
            for (int rowIndex = headerRowIndex + 1; rowIndex < lines.size(); rowIndex++) {
                String dataLine = lines.get(rowIndex).trim();
                if (dataLine.isEmpty()) {
                    continue;
                }

                String[] values = parseCsvLine(dataLine);
                
                // 检查是否为空行
                boolean isEmptyRow = true;
                for (String value : values) {
                    if (value != null && !value.trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }
                }
                
                if (isEmptyRow) {
                    continue;
                }

                try {
                    // 解析产品数据
                    Map<String, Object> productData = parseCsvProductRow(values, columnIndexMap, productType, rowIndex + 1);
                    
                    // 验证产品名称
                    String productName = (String) productData.get("productName");
                    if (productName == null || productName.trim().isEmpty()) {
                        throw new RuntimeException("产品名称不能为空");
                    }
                    
                    // 导入产品
                    importProduct(productData, productType);
                    successCount++;
                    log.info("成功导入第{}行数据，产品名称: {}", rowIndex + 1, productName);
                } catch (Exception e) {
                    log.error("导入第{}行数据失败: {}", rowIndex + 1, e.getMessage());
                    errors.add(String.format("第%d行: %s", rowIndex + 1, e.getMessage()));
                    failedCount++;
                }
            }

            result.put("successCount", successCount);
            result.put("failedCount", failedCount);
            result.put("errors", errors);
            result.put("totalRows", lines.size() - headerRowIndex - 1);

        } catch (Exception e) {
            log.error("导入CSV文件失败", e);
            throw new RuntimeException("导入CSV文件失败: " + e.getMessage(), e);
        }

        return result;
    }

    /**
     * 检测文件编码
     * 支持UTF-8、GBK、GB2312等常见中文编码
     */
    private java.nio.charset.Charset detectCharset(byte[] bytes) {
        // 检查UTF-8 BOM
        if (bytes.length >= 3 && 
            (bytes[0] & 0xFF) == 0xEF && 
            (bytes[1] & 0xFF) == 0xBB && 
            (bytes[2] & 0xFF) == 0xBF) {
            return java.nio.charset.StandardCharsets.UTF_8;
        }
        
        // 尝试UTF-8解码
        try {
            String utf8Content = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            // 检查是否包含乱码特征（连续的替换字符）
            if (!utf8Content.contains("\uFFFD") && isValidChineseContent(utf8Content)) {
                return java.nio.charset.StandardCharsets.UTF_8;
            }
        } catch (Exception e) {
            // UTF-8解码失败
        }
        
        // 尝试GBK解码
        try {
            java.nio.charset.Charset gbk = java.nio.charset.Charset.forName("GBK");
            String gbkContent = new String(bytes, gbk);
            if (isValidChineseContent(gbkContent)) {
                return gbk;
            }
        } catch (Exception e) {
            // GBK解码失败
        }
        
        // 默认使用UTF-8
        return java.nio.charset.StandardCharsets.UTF_8;
    }
    
    /**
     * 检查内容是否包含有效的中文字符
     */
    private boolean isValidChineseContent(String content) {
        // 检查是否包含常见的中文关键词
        return content.contains("产品") || 
               content.contains("名称") || 
               content.contains("序号") ||
               content.contains("保险") ||
               content.contains("国寿") ||
               content.contains("分红");
    }

    /**
     * 解析CSV行
     */
    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(current.toString());
                    current = new StringBuilder();
                } else {
                    current.append(c);
                }
            }
        }
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }

    /**
     * 解析CSV产品行数据
     */
    private Map<String, Object> parseCsvProductRow(String[] values, Map<String, Integer> columnIndexMap, String productType, int rowNumber) {
        Map<String, Object> productData = new HashMap<>();

        // 获取或创建保险公司（中国人寿）
        String companyCode = "CHINA_LIFE";
        String companyName = "中国人寿保险股份有限公司";
        InsuranceCompany company = companyRepository.findByCompanyCode(companyCode)
            .orElseGet(() -> {
                InsuranceCompany newCompany = new InsuranceCompany();
                newCompany.setCompanyCode(companyCode);
                newCompany.setCompanyName(companyName);
                newCompany.setCompanyType("寿险");
                newCompany.setStatus("ACTIVE");
                return companyRepository.save(newCompany);
            });

        productData.put("companyId", company.getId());
        productData.put("companyCode", companyCode);
        productData.put("companyName", companyName);

        // 产品名称
        String productName = getCsvCellValue(values, columnIndexMap, "名称", "产品名称", "产品");
        if (productName == null || productName.trim().isEmpty()) {
            throw new RuntimeException("产品名称不能为空");
        }
        productData.put("productName", productName.trim());

        // 产品代码
        String productCode = getCsvCellValue(values, columnIndexMap, "代码", "产品代码");
        if (productCode == null || productCode.trim().isEmpty()) {
            productCode = "CL-" + Math.abs(productName.hashCode());
        }
        productData.put("productCode", productCode.trim());

        // 产品状态
        String statusStr = getCsvCellValue(values, columnIndexMap, "状态", "产品状态");
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            String status = statusStr.trim();
            if ("在售".equals(status)) {
                productData.put("status", "ACTIVE");
            } else if ("停售".equals(status) || "已停售".equals(status)) {
                productData.put("status", "INACTIVE");
            } else {
                productData.put("status", "ACTIVE");
            }
        } else {
            productData.put("status", "ACTIVE");
        }

        // 上市年份
        String yearStr = getCsvCellValue(values, columnIndexMap, "年份", "上市年份", "上市日期");
        if (yearStr != null && !yearStr.trim().isEmpty()) {
            try {
                if (yearStr.trim().matches("^\\d{4}$")) {
                    productData.put("launchDate", LocalDate.of(Integer.parseInt(yearStr.trim()), 1, 1));
                } else {
                    productData.put("launchDate", parseDate(yearStr));
                }
            } catch (Exception e) {
                log.warn("第{}行：解析上市日期失败: {}", rowNumber, yearStr);
            }
        }

        // 产品类别
        String category = getCsvCellValue(values, columnIndexMap, "类别", "产品类别");
        if (category != null && !category.trim().isEmpty()) {
            productData.put("productCategory", category.trim());
        } else {
            productData.put("productCategory", "分红险");
        }

        // 保险期限
        String coveragePeriod = getCsvCellValue(values, columnIndexMap, "期限", "保险期限");
        if (coveragePeriod != null && !coveragePeriod.trim().isEmpty()) {
            productData.put("coveragePeriod", coveragePeriod.trim());
        }

        // 缴费期限
        String paymentPeriod = getCsvCellValue(values, columnIndexMap, "缴费", "缴费期限");
        if (paymentPeriod != null && !paymentPeriod.trim().isEmpty()) {
            productData.put("paymentPeriod", paymentPeriod.trim());
        }

        // 分红方式
        String dividendType = getCsvCellValue(values, columnIndexMap, "分红", "分红方式");
        if (dividendType != null && !dividendType.trim().isEmpty()) {
            String type = dividendType.trim();
            if ("现金".equals(type)) {
                productData.put("dividendType", "现金分红");
            } else if ("增额".equals(type)) {
                productData.put("dividendType", "增额分红");
            } else {
                productData.put("dividendType", type);
            }
        }

        productData.put("productType", productType);

        // 解析分红险收益数据
        if ("DIVIDEND".equals(productType)) {
            List<Map<String, Object>> benefits = new ArrayList<>();
            
            // 累计红利实现率
            String cumulativeStr = getCsvCellValue(values, columnIndexMap, "累计", "累计红利实现率");
            if (cumulativeStr != null && !cumulativeStr.trim().isEmpty()) {
                try {
                    BigDecimal cumulativeRate = new BigDecimal(cumulativeStr.trim().replace("%", ""));
                    productData.put("cumulativeDividendRate", cumulativeRate);
                } catch (NumberFormatException e) {
                    log.warn("第{}行：解析累计红利实现率失败: {}", rowNumber, cumulativeStr);
                }
            }
            
            // 解析各年份分红率（如2023、2022、2021、2020）
            log.debug("第{}行：开始解析年份分红率，列映射: {}", rowNumber, columnIndexMap.keySet());
            for (Map.Entry<String, Integer> entry : columnIndexMap.entrySet()) {
                String colName = entry.getKey().trim();
                
                // 跳过累计列
                if (colName.contains("累计")) {
                    continue;
                }
                
                // 检查是否是年份列（纯数字4位）
                if (colName.matches("^\\d{4}$")) {
                    try {
                        int year = Integer.parseInt(colName);
                        if (year >= 2010 && year <= 2030) {
                            Integer colIndex = entry.getValue();
                            if (colIndex != null && colIndex < values.length) {
                                String rateStr = values[colIndex].trim();
                                log.debug("第{}行：找到{}年列，索引={}, 值={}", rowNumber, year, colIndex, rateStr);
                                if (!rateStr.isEmpty()) {
                                    try {
                                        BigDecimal rate = new BigDecimal(rateStr.replace("%", ""));
                                        Map<String, Object> benefit = new HashMap<>();
                                        benefit.put("year", year);
                                        benefit.put("dividendRealizationRate", rate);
                                        benefits.add(benefit);
                                        log.info("第{}行：成功解析{}年分红率: {}%", rowNumber, year, rate);
                                    } catch (NumberFormatException e) {
                                        log.warn("第{}行：解析{}年分红率失败: {}", rowNumber, year, rateStr);
                                    }
                                }
                            }
                        }
                    } catch (NumberFormatException e) {
                        // 不是年份列，跳过
                    }
                }
            }
            
            log.info("第{}行：共解析到{}条年份分红率数据", rowNumber, benefits.size());
            
            // 按年份降序排序
            benefits.sort((a, b) -> {
                Integer yearA = (Integer) a.get("year");
                Integer yearB = (Integer) b.get("year");
                return yearB.compareTo(yearA);
            });
            
            productData.put("benefits", benefits);
        }

        return productData;
    }

    /**
     * 获取CSV单元格值
     */
    private String getCsvCellValue(String[] values, Map<String, Integer> columnIndexMap, String... possibleNames) {
        for (String name : possibleNames) {
            Integer index = columnIndexMap.get(name);
            if (index != null && index < values.length) {
                return values[index].trim();
            }
        }
        return null;
    }

    /**
     * 解析产品行数据
     */
    private Map<String, Object> parseProductRow(Row row, Map<String, Integer> columnIndexMap, String productType, int rowNumber) {
        Map<String, Object> productData = new HashMap<>();

        // 获取或创建保险公司（中国人寿）
        String companyCode = "CHINA_LIFE";
        String companyName = "中国人寿保险股份有限公司";
        InsuranceCompany company = companyRepository.findByCompanyCode(companyCode)
            .orElseGet(() -> {
                InsuranceCompany newCompany = new InsuranceCompany();
                newCompany.setCompanyCode(companyCode);
                newCompany.setCompanyName(companyName);
                newCompany.setCompanyType("寿险");
                newCompany.setStatus("ACTIVE");
                return companyRepository.save(newCompany);
            });

        productData.put("companyId", company.getId());
        productData.put("companyCode", companyCode);
        productData.put("companyName", companyName);

        // 根据Excel列名映射解析数据
        // 产品名称 - 支持更多列名变体
        String productName = getCellValue(row, columnIndexMap, 
            "产品名称", "产品", "险种名称", "险种", "产品名称/险种名称", 
            "产品全称", "保险产品名称", "名称");
        
        // 如果还是找不到，尝试从所有列中查找非空值作为产品名称
        if (productName == null || productName.trim().isEmpty()) {
            log.warn("第{}行：未找到产品名称列，尝试从所有列中查找", rowNumber);
            // 尝试查找第一个非空字符串列作为产品名称
            for (int i = 0; i < row.getLastCellNum(); i++) {
                Cell cell = row.getCell(i);
                if (cell != null) {
                    String cellValue = getCellValueAsString(cell);
                    if (cellValue != null && !cellValue.trim().isEmpty() && cellValue.length() > 1) {
                        // 排除明显不是产品名称的列（如数字、日期等）
                        if (!cellValue.matches("^\\d+(\\.\\d+)?$") && 
                            !cellValue.matches("^\\d{4}[-/年]\\d{1,2}")) {
                            productName = cellValue.trim();
                            log.info("第{}行：使用第{}列作为产品名称: {}", rowNumber, i + 1, productName);
                            break;
                        }
                    }
                }
            }
        }
        
        if (productName == null || productName.trim().isEmpty()) {
            throw new RuntimeException("产品名称不能为空，请检查Excel文件格式");
        }
        productData.put("productName", productName.trim());

        // 产品代码（如果没有，根据产品名称生成）
        String productCode = getCellValue(row, columnIndexMap, "产品代码", "代码", "备案号");
        if (productCode == null || productCode.trim().isEmpty()) {
            productCode = "DIV-" + productName.hashCode();
        }
        productData.put("productCode", productCode.trim());

        // 上市日期/年份
        String launchDateStr = getCellValue(row, columnIndexMap, "上市日期", "生效日期", "备案日期", "年份");
        if (launchDateStr != null && !launchDateStr.trim().isEmpty()) {
            try {
                // 如果只是年份（4位数字），转为该年1月1日
                if (launchDateStr.trim().matches("^\\d{4}$")) {
                    productData.put("launchDate", LocalDate.of(Integer.parseInt(launchDateStr.trim()), 1, 1));
                } else {
                    LocalDate launchDate = parseDate(launchDateStr);
                    productData.put("launchDate", launchDate);
                }
            } catch (Exception e) {
                log.warn("解析上市日期失败: {}", launchDateStr);
            }
        }

        // 产品状态（在售/停售）
        String statusStr = getCellValue(row, columnIndexMap, "状态", "产品状态");
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            String status = statusStr.trim();
            if ("在售".equals(status)) {
                productData.put("status", "ACTIVE");
            } else if ("停售".equals(status) || "已停售".equals(status)) {
                productData.put("status", "INACTIVE");
            } else if ("已停用".equals(status)) {
                productData.put("status", "DISCONTINUED");
            } else {
                productData.put("status", "ACTIVE");
            }
        } else {
            productData.put("status", "ACTIVE");
        }

        // 产品类别（年金险、两全险、终身寿）
        String categoryStr = getCellValue(row, columnIndexMap, "类别", "产品类别", "险种类别");
        if (categoryStr != null && !categoryStr.trim().isEmpty()) {
            productData.put("productCategory", categoryStr.trim());
        } else {
            productData.put("productCategory", "分红险");
        }

        // 保险期限
        String coveragePeriod = getCellValue(row, columnIndexMap, "期限", "保险期限", "保障期限", "保障期");
        if (coveragePeriod != null && !coveragePeriod.trim().isEmpty()) {
            productData.put("coveragePeriod", coveragePeriod.trim());
        }

        // 缴费期限
        String paymentPeriod = getCellValue(row, columnIndexMap, "缴费", "缴费期限", "缴费期", "交费期");
        if (paymentPeriod != null && !paymentPeriod.trim().isEmpty()) {
            productData.put("paymentPeriod", paymentPeriod.trim());
        }

        // 分红方式
        String dividendType = getCellValue(row, columnIndexMap, "分红", "分红方式", "红利分配方式");
        if (dividendType != null && !dividendType.trim().isEmpty()) {
            String type = dividendType.trim();
            if ("现金".equals(type)) {
                productData.put("dividendType", "现金分红");
            } else if ("增额".equals(type)) {
                productData.put("dividendType", "增额分红");
            } else {
                productData.put("dividendType", type);
            }
        }

        // 产品类型
        productData.put("productType", productType);

        // 如果是分红险，解析收益数据
        if ("DIVIDEND".equals(productType)) {
            List<Map<String, Object>> benefits = new ArrayList<>();
            
            // 解析累计红利实现率（整行数据，不是按年份的）
            BigDecimal cumulativeDividendRate = getCellValueAsDecimal(row, columnIndexMap, 
                "自2013年起累计红利实现率", "累计红利实现率", "累计实现率", "自起始年份起累计红利实现率", "累计");
            if (cumulativeDividendRate != null) {
                productData.put("cumulativeDividendRate", cumulativeDividendRate);
            }
            
            // 尝试从列名中提取年份信息（如"2023"、"2022"、"2021"、"2020"等）
            log.debug("第{}行：开始解析年份分红率(Excel)，列映射: {}", rowNumber, columnIndexMap.keySet());
            for (Map.Entry<String, Integer> entry : columnIndexMap.entrySet()) {
                String colName = entry.getKey().trim();
                // 跳过累计红利实现率列
                if (colName.contains("累计") || (colName.contains("自") && colName.contains("起"))) {
                    continue;
                }
                
                // 检查是否是纯年份列（如"2023"、"2022"）或包含年份的列
                Integer year = null;
                if (colName.matches("^\\d{4}$")) {
                    // 纯年份列名
                    year = Integer.parseInt(colName);
                } else if (colName.matches(".*\\d{4}.*") || colName.contains("年")) {
                    year = extractYearFromColumnName(colName);
                }
                
                if (year != null && year >= 2010 && year <= 2030) {
                    Map<String, Object> benefit = new HashMap<>();
                    benefit.put("year", year);
                    
                    BigDecimal value = getCellValueAsDecimal(row, entry.getValue());
                    log.debug("第{}行：找到{}年列(Excel)，索引={}, 值={}", rowNumber, year, entry.getValue(), value);
                    if (value != null) {
                        // 判断是分红率、红利实现率还是收益率
                        if (colName.contains("红利实现率") || colName.contains("实现率")) {
                            benefit.put("dividendRealizationRate", value);
                        } else if (colName.contains("分红率") || colName.contains("分红")) {
                            benefit.put("dividendRate", value);
                        } else if (colName.contains("收益")) {
                            benefit.put("yieldRate", value);
                        } else {
                            // 默认作为红利实现率
                            benefit.put("dividendRealizationRate", value);
                        }
                        benefits.add(benefit);
                        log.info("第{}行：成功解析{}年分红率(Excel): {}%", rowNumber, year, value);
                    }
                }
            }
            
            log.info("第{}行：共解析到{}条年份分红率数据(Excel)", rowNumber, benefits.size());
            
            // 按年份降序排序
            benefits.sort((a, b) -> {
                Integer yearA = (Integer) a.get("year");
                Integer yearB = (Integer) b.get("year");
                return yearB.compareTo(yearA);
            });
            
            productData.put("benefits", benefits);
        }

        return productData;
    }

    /**
     * 导入产品数据
     */
    @Transactional
    private void importProduct(Map<String, Object> productData, String productType) {
        // 1. 创建或更新产品
        String productCode = (String) productData.get("productCode");
        InsuranceProduct product = productRepository.findByProductCode(productCode)
            .orElse(new InsuranceProduct());

        product.setProductCode(productCode);
        product.setProductName((String) productData.get("productName"));
        product.setCompanyId((Long) productData.get("companyId"));
        product.setProductType(productType);
        
        // 产品类别
        if (productData.containsKey("productCategory")) {
            product.setProductCategory((String) productData.get("productCategory"));
        } else {
            product.setProductCategory("分红险");
        }
        
        // 上市日期
        if (productData.containsKey("launchDate")) {
            product.setLaunchDate((LocalDate) productData.get("launchDate"));
        }
        
        // 产品状态
        if (productData.containsKey("status")) {
            product.setStatus((String) productData.get("status"));
        } else {
            product.setStatus("ACTIVE");
        }
        
        // 保险期限
        if (productData.containsKey("coveragePeriod")) {
            product.setCoveragePeriod((String) productData.get("coveragePeriod"));
        }
        
        // 缴费期限
        if (productData.containsKey("paymentPeriod")) {
            product.setPaymentPeriod((String) productData.get("paymentPeriod"));
        }
        
        // 分红方式
        if (productData.containsKey("dividendType")) {
            product.setDividendType((String) productData.get("dividendType"));
        }
        
        product.setDataSource("IMPORT");
        if (product.getDataVersion() == null) {
            product.setDataVersion(1);
        } else {
            product.setDataVersion(product.getDataVersion() + 1);
        }

        product = productRepository.save(product);

        // 2. 如果是分红险，导入收益数据
        if ("DIVIDEND".equals(productType)) {
            // 2.1 保存累计红利实现率（year为NULL的记录）
            if (productData.containsKey("cumulativeDividendRate")) {
                BigDecimal cumulativeRate = (BigDecimal) productData.get("cumulativeDividendRate");
                if (cumulativeRate != null) {
                    // 查找是否已存在累计值记录（year为NULL）
                    List<DividendProductBenefit> cumulativeRecords = benefitRepository.findByProductId(product.getId())
                        .stream()
                        .filter(b -> b.getYear() == null)
                        .collect(java.util.stream.Collectors.toList());
                    
                    if (!cumulativeRecords.isEmpty()) {
                        // 更新现有记录
                        DividendProductBenefit cumulative = cumulativeRecords.get(0);
                        cumulative.setCumulativeDividendRate(cumulativeRate);
                        cumulative.setDataSource("IMPORT");
                        benefitRepository.save(cumulative);
                    } else {
                        // 创建新记录
                        DividendProductBenefit cumulative = new DividendProductBenefit();
                        cumulative.setProductId(product.getId());
                        cumulative.setYear(null); // 累计值记录，year为NULL
                        cumulative.setCumulativeDividendRate(cumulativeRate);
                        cumulative.setDataSource("IMPORT");
                        benefitRepository.save(cumulative);
                    }
                }
            }
            
            // 2.2 保存各年份的收益数据
            if (productData.containsKey("benefits")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> benefits = (List<Map<String, Object>>) productData.get("benefits");
                
                log.info("开始保存{}条年份分红率数据，产品ID: {}, 产品名称: {}", 
                    benefits.size(), product.getId(), product.getProductName());
                
                int savedCount = 0;
                for (Map<String, Object> benefitData : benefits) {
                    Integer year = (Integer) benefitData.get("year");
                    if (year == null) {
                        log.warn("跳过空年份数据: {}", benefitData);
                        continue;
                    }
                    
                    BigDecimal dividendRealizationRate = (BigDecimal) benefitData.get("dividendRealizationRate");
                    log.debug("处理{}年分红率: dividendRealizationRate={}", year, dividendRealizationRate);

                    // 检查是否已存在该年份的数据
                    List<DividendProductBenefit> existing = benefitRepository.findByProductIdAndYear(product.getId(), year);
                    
                    DividendProductBenefit benefit;
                    if (!existing.isEmpty()) {
                        // 更新现有数据
                        benefit = existing.get(0);
                        log.debug("更新现有{}年记录, ID: {}", year, benefit.getId());
                    } else {
                        // 创建新数据
                        benefit = new DividendProductBenefit();
                        benefit.setProductId(product.getId());
                        benefit.setYear(year);
                        benefit.setDataSource("IMPORT");
                        log.debug("创建新的{}年记录", year);
                    }
                    
                    // 设置分红率数据
                    if (benefitData.containsKey("dividendRate")) {
                        benefit.setDividendRate((BigDecimal) benefitData.get("dividendRate"));
                    }
                    if (benefitData.containsKey("dividendRealizationRate")) {
                        benefit.setDividendRealizationRate((BigDecimal) benefitData.get("dividendRealizationRate"));
                    }
                    if (benefitData.containsKey("yieldRate")) {
                        benefit.setYieldRate((BigDecimal) benefitData.get("yieldRate"));
                    }
                    
                    // 保存并刷新
                    benefit = benefitRepository.saveAndFlush(benefit);
                    savedCount++;
                    log.info("已保存{}年分红率数据: ID={}, dividendRealizationRate={}", 
                        year, benefit.getId(), benefit.getDividendRealizationRate());
                }
                
                log.info("完成保存年份分红率数据，共保存{}条", savedCount);
            } else {
                log.warn("productData中没有benefits数据");
            }
        }
    }

    // 辅助方法
    private String getCellValue(Row row, Map<String, Integer> columnIndexMap, String... possibleNames) {
        for (String name : possibleNames) {
            Integer index = columnIndexMap.get(name);
            if (index != null) {
                return getCellValueAsString(row.getCell(index));
            }
        }
        return null;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double numValue = cell.getNumericCellValue();
                    // 如果是整数，返回整数格式
                    if (numValue == (long) numValue) {
                        return String.valueOf((long) numValue);
                    } else {
                        return String.valueOf(numValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private Integer getCellValueAsInteger(Row row, Map<String, Integer> columnIndexMap, String columnName) {
        Integer index = columnIndexMap.get(columnName);
        if (index == null) return null;
        
        Cell cell = row.getCell(index);
        if (cell == null) return null;
        
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                return Integer.parseInt(cell.getStringCellValue().trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private BigDecimal getCellValueAsDecimal(Row row, Map<String, Integer> columnIndexMap, String... possibleNames) {
        for (String name : possibleNames) {
            Integer index = columnIndexMap.get(name);
            if (index != null) {
                return getCellValueAsDecimal(row, index);
            }
        }
        return null;
    }

    private BigDecimal getCellValueAsDecimal(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) return null;
        
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                String value = cell.getStringCellValue().trim();
                // 移除百分号
                if (value.endsWith("%")) {
                    value = value.substring(0, value.length() - 1);
                }
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        
        // 尝试多种日期格式
        String[] patterns = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy年MM月dd日",
            "yyyy-MM",
            "yyyy/MM",
            "yyyy年MM月"
        };
        
        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return LocalDate.parse(dateStr.trim(), formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }
        
        throw new RuntimeException("无法解析日期格式: " + dateStr);
    }

    private Integer extractYearFromColumnName(String columnName) {
        // 尝试从列名中提取年份（4位数字）
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d{4})");
        java.util.regex.Matcher matcher = pattern.matcher(columnName);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}

