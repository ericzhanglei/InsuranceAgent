-- 备份产品数据脚本（在执行删除前建议先备份）
-- 使用方法：mysql -u root -p insurance_compliance < scripts/backup-product-data.sql > backup_$(date +%Y%m%d_%H%M%S).sql

-- 备份产品基本信息
SELECT * FROM insurance_products 
WHERE data_source = 'IMPORT' 
INTO OUTFILE '/tmp/backup_insurance_products.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"' 
LINES TERMINATED BY '\n';

-- 备份分红险收益信息
SELECT * FROM dividend_product_benefits 
WHERE data_source = 'IMPORT' 
   OR product_id IN (SELECT id FROM insurance_products WHERE data_source = 'IMPORT')
INTO OUTFILE '/tmp/backup_dividend_product_benefits.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"' 
LINES TERMINATED BY '\n';

-- 备份数据采集任务
SELECT * FROM data_collection_tasks 
WHERE task_type = 'IMPORT'
INTO OUTFILE '/tmp/backup_data_collection_tasks.csv'
FIELDS TERMINATED BY ',' 
ENCLOSED BY '"' 
LINES TERMINATED BY '\n';

-- 注意：Windows系统可能需要使用不同的路径格式
-- 或者使用以下方式导出为SQL格式：

-- 导出为SQL INSERT语句（推荐方式）
-- mysqldump -u root -p insurance_compliance insurance_products dividend_product_benefits data_collection_tasks --where="data_source='IMPORT'" > backup_imported_data.sql

