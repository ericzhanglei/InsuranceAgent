-- 为dividend_product_benefits表添加新字段
-- 注意：如果字段已存在，会报错但不会影响其他操作

-- 检查并添加红利实现率字段
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
               WHERE TABLE_SCHEMA = 'insurance_compliance' 
               AND TABLE_NAME = 'dividend_product_benefits' 
               AND COLUMN_NAME = 'dividend_realization_rate');
SET @sqlstmt := IF(@exist = 0, 
    'ALTER TABLE dividend_product_benefits ADD COLUMN dividend_realization_rate DECIMAL(10, 6) COMMENT ''红利实现率（%）'' AFTER dividend_rate',
    'SELECT ''字段 dividend_realization_rate 已存在'' AS message');
PREPARE stmt FROM @sqlstmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加累计红利实现率字段
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
               WHERE TABLE_SCHEMA = 'insurance_compliance' 
               AND TABLE_NAME = 'dividend_product_benefits' 
               AND COLUMN_NAME = 'cumulative_dividend_rate');
SET @sqlstmt := IF(@exist = 0, 
    'ALTER TABLE dividend_product_benefits ADD COLUMN cumulative_dividend_rate DECIMAL(10, 6) COMMENT ''累计红利实现率（%）自起始年份起累计'' AFTER dividend_realization_rate',
    'SELECT ''字段 cumulative_dividend_rate 已存在'' AS message');
PREPARE stmt FROM @sqlstmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 修改year字段允许为NULL（用于累计值记录）
ALTER TABLE dividend_product_benefits 
MODIFY COLUMN year INT NULL COMMENT '年份，累计值可以为NULL';

