-- 按日期删除生成的条款数据脚本
-- 用法：修改 @delete_before_date 变量为要删除的日期
-- 示例：删除 2025-12-30 之前的所有生成条款

SET SQL_SAFE_UPDATES = 0;

-- 设置要删除的日期（修改此日期）
SET @delete_before_date = '2025-12-31 00:00:00';

-- 开始事务
START TRANSACTION;

-- 1. 删除指定日期之前的审核记录
DELETE cr FROM clause_review_records cr
INNER JOIN generated_clauses gc ON cr.clause_id = gc.clause_id
WHERE gc.generate_time < @delete_before_date;

-- 2. 删除指定日期之前的条款版本历史
DELETE cvh FROM clause_version_history cvh
INNER JOIN generated_clauses gc ON cvh.clause_id = gc.clause_id
WHERE gc.generate_time < @delete_before_date;

-- 3. 删除指定日期之前生成的条款
DELETE FROM generated_clauses
WHERE generate_time < @delete_before_date;

-- 提交事务
COMMIT;

-- 恢复安全更新模式
SET SQL_SAFE_UPDATES = 1;

-- 显示删除结果
SELECT CONCAT('已删除 ', @delete_before_date, ' 之前的所有生成条款') AS message;
SELECT COUNT(*) AS remaining_generated_clauses FROM generated_clauses;

