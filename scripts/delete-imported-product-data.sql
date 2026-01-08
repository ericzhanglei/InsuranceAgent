-- 删除之前导入的产品数据脚本
-- 注意：此脚本会删除所有通过导入方式创建的产品数据
-- 执行前请确认是否需要备份数据

-- 临时禁用安全更新模式（仅当前会话）
SET SQL_SAFE_UPDATES = 0;

-- 1. 删除分红险产品收益信息（先删除子表数据）
-- 方式1：删除data_source为IMPORT的记录
DELETE FROM dividend_product_benefits 
WHERE data_source = 'IMPORT';

-- 方式2：删除关联到导入产品的收益信息（使用JOIN避免子查询问题）
DELETE d FROM dividend_product_benefits d
INNER JOIN insurance_products p ON d.product_id = p.id
WHERE p.data_source = 'IMPORT';

-- 2. 删除产品费率信息
DELETE r FROM product_rates r
INNER JOIN insurance_products p ON r.product_id = p.id
WHERE p.data_source = 'IMPORT';

-- 3. 删除产品条款信息
DELETE c FROM product_clauses c
INNER JOIN insurance_products p ON c.product_id = p.id
WHERE p.data_source = 'IMPORT';

-- 4. 删除产品基本信息
DELETE FROM insurance_products 
WHERE data_source = 'IMPORT';

-- 5. 删除数据采集任务详情
DELETE d FROM data_collection_task_details d
INNER JOIN data_collection_tasks t ON d.task_id = t.task_id
WHERE t.task_type = 'IMPORT';

-- 6. 删除数据采集任务
DELETE FROM data_collection_tasks 
WHERE task_type = 'IMPORT';

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 7. 可选：删除中国人寿保险公司（如果只用于测试）
-- 注意：如果该保险公司还有其他产品，请不要执行此步骤
-- DELETE FROM insurance_companies WHERE company_code = 'CHINA_LIFE';

-- 查询删除后的数据统计
SELECT 
    (SELECT COUNT(*) FROM insurance_products WHERE data_source = 'IMPORT') AS remaining_imported_products,
    (SELECT COUNT(*) FROM dividend_product_benefits WHERE data_source = 'IMPORT') AS remaining_imported_benefits,
    (SELECT COUNT(*) FROM data_collection_tasks WHERE task_type = 'IMPORT') AS remaining_import_tasks;

