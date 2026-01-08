-- 为dividend_product_benefits表添加新字段（简化版本）
-- 如果字段已存在会报错，但可以忽略

-- 添加红利实现率字段
ALTER TABLE dividend_product_benefits 
ADD COLUMN dividend_realization_rate DECIMAL(10, 6) COMMENT '红利实现率（%）' AFTER dividend_rate;

-- 添加累计红利实现率字段
ALTER TABLE dividend_product_benefits 
ADD COLUMN cumulative_dividend_rate DECIMAL(10, 6) COMMENT '累计红利实现率（%）自起始年份起累计' AFTER dividend_realization_rate;

-- 修改year字段允许为NULL（用于累计值记录）
ALTER TABLE dividend_product_benefits 
MODIFY COLUMN year INT NULL COMMENT '年份，累计值可以为NULL';

