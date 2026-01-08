-- 添加分红方式字段到保险产品表
-- 执行时间：2026-01-07

-- 检查是否已存在dividend_type列，如果不存在则添加
ALTER TABLE insurance_products 
ADD COLUMN IF NOT EXISTS dividend_type VARCHAR(32) COMMENT '分红方式（现金分红、增额分红）' AFTER age_range;

-- 如果数据库不支持 IF NOT EXISTS，使用以下语句
-- ALTER TABLE insurance_products ADD COLUMN dividend_type VARCHAR(32) COMMENT '分红方式（现金分红、增额分红）' AFTER age_range;

-- 更新现有数据的默认分红方式（可选）
-- UPDATE insurance_products SET dividend_type = '现金分红' WHERE product_type = 'DIVIDEND' AND dividend_type IS NULL;

