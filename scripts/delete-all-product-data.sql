-- 删除所有产品数据脚本（更彻底的清理）
-- 警告：此脚本会删除所有产品相关数据，包括手动创建的数据
-- 执行前请务必备份数据！

-- 临时禁用安全更新模式（仅当前会话）
SET SQL_SAFE_UPDATES = 0;

-- 1. 删除分红险产品收益信息
DELETE FROM dividend_product_benefits;

-- 2. 删除万能险产品账户信息
DELETE FROM universal_product_accounts;

-- 3. 删除投连险产品投资账户信息
DELETE FROM investment_product_accounts;

-- 4. 删除产品费率信息
DELETE FROM product_rates;

-- 5. 删除产品条款信息
DELETE FROM product_clauses;

-- 6. 删除产品基本信息
DELETE FROM insurance_products;

-- 7. 删除数据采集任务详情
DELETE FROM data_collection_task_details;

-- 8. 删除数据采集任务
DELETE FROM data_collection_tasks;

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 9. 可选：删除所有保险公司（如果只用于测试）
-- DELETE FROM insurance_companies;

-- 重置自增ID（可选，如果需要从1开始）
-- ALTER TABLE insurance_products AUTO_INCREMENT = 1;
-- ALTER TABLE dividend_product_benefits AUTO_INCREMENT = 1;
-- ALTER TABLE data_collection_tasks AUTO_INCREMENT = 1;

-- 查询删除后的数据统计
SELECT 
    (SELECT COUNT(*) FROM insurance_products) AS remaining_products,
    (SELECT COUNT(*) FROM dividend_product_benefits) AS remaining_benefits,
    (SELECT COUNT(*) FROM insurance_companies) AS remaining_companies,
    (SELECT COUNT(*) FROM data_collection_tasks) AS remaining_tasks;

