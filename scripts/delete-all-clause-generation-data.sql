-- 删除所有条款生成相关数据脚本（包括模板和历史条款库）
-- 警告：此脚本会删除所有数据，包括模板和历史条款库，请谨慎使用！
-- 建议：测试时优先使用 delete-generated-clauses.sql，只删除生成的条款数据

-- 设置安全更新模式（允许删除）
SET SQL_SAFE_UPDATES = 0;

-- 开始事务
START TRANSACTION;

-- 1. 删除审核记录（关联到生成的条款）
DELETE FROM clause_review_records;

-- 2. 删除条款版本历史（关联到生成的条款）
DELETE FROM clause_version_history;

-- 3. 删除知识库查询日志
DELETE FROM knowledge_base_query_logs;

-- 4. 删除生成的条款（主表）
DELETE FROM generated_clauses;

-- 5. 删除参数配置（可选，根据需求决定是否删除）
-- DELETE FROM parameter_configs;

-- 6. 删除历史条款库（可选，根据需求决定是否删除）
-- DELETE FROM historical_clauses;

-- 7. 删除模板（可选，根据需求决定是否删除）
-- DELETE FROM clause_templates;

-- 提交事务
COMMIT;

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 显示删除结果
SELECT '删除完成！' AS message;
SELECT 'generated_clauses' AS table_name, COUNT(*) AS remaining_count FROM generated_clauses
UNION ALL
SELECT 'clause_review_records', COUNT(*) FROM clause_review_records
UNION ALL
SELECT 'clause_version_history', COUNT(*) FROM clause_version_history
UNION ALL
SELECT 'knowledge_base_query_logs', COUNT(*) FROM knowledge_base_query_logs
UNION ALL
SELECT 'clause_templates', COUNT(*) FROM clause_templates
UNION ALL
SELECT 'historical_clauses', COUNT(*) FROM historical_clauses;

