-- 删除生成的条款相关测试数据脚本
-- 注意：此脚本只删除生成的条款数据，不会删除模板和历史条款库

-- 设置安全更新模式（允许删除）
SET SQL_SAFE_UPDATES = 0;

-- 开始事务
START TRANSACTION;

-- 1. 删除审核记录（关联到生成的条款）
DELETE FROM clause_review_records;

-- 2. 删除条款版本历史（关联到生成的条款）
DELETE FROM clause_version_history;

-- 3. 删除知识库查询日志（测试数据）
DELETE FROM knowledge_base_query_logs;

-- 4. 删除生成的条款（主表）
DELETE FROM generated_clauses;

-- 提交事务
COMMIT;

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 显示删除结果
SELECT '删除完成！' AS message;
SELECT COUNT(*) AS remaining_generated_clauses FROM generated_clauses;
SELECT COUNT(*) AS remaining_review_records FROM clause_review_records;
SELECT COUNT(*) AS remaining_version_history FROM clause_version_history;
SELECT COUNT(*) AS remaining_query_logs FROM knowledge_base_query_logs;

