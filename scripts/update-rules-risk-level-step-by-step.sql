-- 为现有规则设置风险等级（分步执行版本）
-- 如果上面的脚本不行，可以逐条执行以下SQL

-- ============================================
-- 步骤1：为高风险规则设置风险等级
-- ============================================

-- 1.1 创建临时表
CREATE TEMPORARY TABLE temp_high_risk_ids AS
SELECT id FROM rules 
WHERE rule_code LIKE 'RULE-001%'
   OR rule_code LIKE 'RULE-011%'
   OR rule_code LIKE 'RULE-012%'
   OR rule_code LIKE 'RULE-021%'
   OR rule_code LIKE 'RULE-023%'
   OR rule_code LIKE 'RULE-024%'
   OR rule_code LIKE 'RULE-025%';

-- 1.2 更新高风险规则
UPDATE rules r1
INNER JOIN temp_high_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

-- 1.3 删除临时表
DROP TEMPORARY TABLE temp_high_risk_ids;

-- ============================================
-- 步骤2：为中风险规则设置风险等级
-- ============================================

-- 2.1 创建临时表
CREATE TEMPORARY TABLE temp_medium_risk_ids AS
SELECT id FROM rules 
WHERE (risk_level IS NULL OR risk_level = '')
  AND (rule_code LIKE 'RULE-004%'
    OR rule_code LIKE 'RULE-005%'
    OR rule_code LIKE 'RULE-007%'
    OR rule_code LIKE 'RULE-008%'
    OR rule_code LIKE 'RULE-009%'
    OR rule_code LIKE 'RULE-010%'
    OR rule_code LIKE 'RULE-013%'
    OR rule_code LIKE 'RULE-016%'
    OR rule_code LIKE 'RULE-017%'
    OR rule_code LIKE 'RULE-018%'
    OR rule_code LIKE 'RULE-019%'
    OR rule_code LIKE 'RULE-020%'
    OR rule_code LIKE 'RULE-022%');

-- 2.2 更新中风险规则
UPDATE rules r1
INNER JOIN temp_medium_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 2.3 删除临时表
DROP TEMPORARY TABLE temp_medium_risk_ids;

-- ============================================
-- 步骤3：为剩余规则设置默认风险等级
-- ============================================

-- 3.1 创建临时表
CREATE TEMPORARY TABLE temp_default_risk_ids AS
SELECT id FROM rules 
WHERE risk_level IS NULL OR risk_level = '';

-- 3.2 更新默认风险等级
UPDATE rules r1
INNER JOIN temp_default_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 3.3 删除临时表
DROP TEMPORARY TABLE temp_default_risk_ids;

-- ============================================
-- 验证
-- ============================================

SELECT rule_code, rule_name, risk_level 
FROM rules 
WHERE rule_code LIKE 'RULE-021%';

