-- 删除中国人寿相关的产品数据脚本
-- 只删除中国人寿（CHINA_LIFE）公司的产品数据

-- 临时禁用安全更新模式（仅当前会话）
SET SQL_SAFE_UPDATES = 0;

-- 1. 删除中国人寿产品的分红险收益信息
DELETE d FROM dividend_product_benefits d
INNER JOIN insurance_products p ON d.product_id = p.id
INNER JOIN insurance_companies c ON p.company_id = c.id
WHERE c.company_code = 'CHINA_LIFE';

-- 2. 删除中国人寿产品的费率信息
DELETE r FROM product_rates r
INNER JOIN insurance_products p ON r.product_id = p.id
INNER JOIN insurance_companies c ON p.company_id = c.id
WHERE c.company_code = 'CHINA_LIFE';

-- 3. 删除中国人寿产品的条款信息
DELETE cl FROM product_clauses cl
INNER JOIN insurance_products p ON cl.product_id = p.id
INNER JOIN insurance_companies c ON p.company_id = c.id
WHERE c.company_code = 'CHINA_LIFE';

-- 4. 删除中国人寿的产品基本信息
DELETE p FROM insurance_products p
INNER JOIN insurance_companies c ON p.company_id = c.id
WHERE c.company_code = 'CHINA_LIFE';

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 5. 可选：删除中国人寿保险公司记录
-- DELETE FROM insurance_companies WHERE company_code = 'CHINA_LIFE';

-- 查询删除后的数据统计
SELECT 
    (SELECT COUNT(*) FROM insurance_products 
     WHERE company_id IN (SELECT id FROM insurance_companies WHERE company_code = 'CHINA_LIFE')) AS remaining_china_life_products,
    (SELECT COUNT(*) FROM dividend_product_benefits 
     WHERE product_id IN (
         SELECT id FROM insurance_products 
         WHERE company_id IN (SELECT id FROM insurance_companies WHERE company_code = 'CHINA_LIFE')
     )) AS remaining_china_life_benefits;

