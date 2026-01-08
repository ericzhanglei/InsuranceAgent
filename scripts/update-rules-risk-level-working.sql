-- 为现有规则设置风险等级（完全兼容MySQL安全更新模式）
-- 使用临时表 + JOIN方式，确保安全更新模式兼容

-- ============================================
-- 步骤1：为高风险规则设置风险等级
-- ============================================

-- 1.1 创建临时表存储高风险规则的ID（根据规则编码）
CREATE TEMPORARY TABLE IF NOT EXISTS temp_high_risk_ids AS
SELECT id FROM rules 
WHERE rule_code LIKE 'RULE-001%'
   OR rule_code LIKE 'RULE-011%'
   OR rule_code LIKE 'RULE-012%'
   OR rule_code LIKE 'RULE-021%'
   OR rule_code LIKE 'RULE-023%'
   OR rule_code LIKE 'RULE-024%'
   OR rule_code LIKE 'RULE-025%';

-- 1.2 使用临时表更新高风险规则（通过主键JOIN）
UPDATE rules r1
INNER JOIN temp_high_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

-- 1.3 删除临时表
DROP TEMPORARY TABLE IF EXISTS temp_high_risk_ids;

-- 1.4 为高风险规则（根据规则名称）创建临时表
CREATE TEMPORARY TABLE IF NOT EXISTS temp_high_risk_by_name_ids AS
SELECT id FROM rules 
WHERE (risk_level IS NULL OR risk_level = '')
  AND (rule_name LIKE '%未披露%' 
    OR rule_name LIKE '%未备案%' 
    OR rule_name LIKE '%虚假%'
    OR rule_name LIKE '%欺骗%');

-- 1.5 更新高风险规则（根据规则名称）
UPDATE rules r1
INNER JOIN temp_high_risk_by_name_ids r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

DROP TEMPORARY TABLE IF EXISTS temp_high_risk_by_name_ids;

-- ============================================
-- 步骤2：为中风险规则设置风险等级
-- ============================================

-- 2.1 创建临时表存储中风险规则的ID（根据规则编码）
CREATE TEMPORARY TABLE IF NOT EXISTS temp_medium_risk_ids AS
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

-- 2.2 更新中风险规则（根据规则编码）
UPDATE rules r1
INNER JOIN temp_medium_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

DROP TEMPORARY TABLE IF EXISTS temp_medium_risk_ids;

-- 2.3 创建临时表存储中风险规则的ID（根据规则名称）
CREATE TEMPORARY TABLE IF NOT EXISTS temp_medium_risk_by_name_ids AS
SELECT id FROM rules 
WHERE (risk_level IS NULL OR risk_level = '')
  AND (rule_name LIKE '%不明确%' 
    OR rule_name LIKE '%不完整%'
    OR rule_name LIKE '%缺失%'
    OR rule_name LIKE '%未说明%'
    OR rule_name LIKE '%未告知%'
    OR rule_name LIKE '%未提示%');

-- 2.4 更新中风险规则（根据规则名称）
UPDATE rules r1
INNER JOIN temp_medium_risk_by_name_ids r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

DROP TEMPORARY TABLE IF EXISTS temp_medium_risk_by_name_ids;

-- ============================================
-- 步骤3：为剩余规则设置默认风险等级（中风险）
-- ============================================

CREATE TEMPORARY TABLE IF NOT EXISTS temp_default_risk_ids AS
SELECT id FROM rules 
WHERE risk_level IS NULL OR risk_level = '';

UPDATE rules r1
INNER JOIN temp_default_risk_ids r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

DROP TEMPORARY TABLE IF EXISTS temp_default_risk_ids;

-- ============================================
-- 验证查询
-- ============================================

-- 查询风险等级分布
SELECT risk_level, COUNT(*) as count 
FROM rules 
GROUP BY risk_level;

-- 查询RULE-021的风险等级
SELECT rule_code, rule_name, risk_level 
FROM rules 
WHERE rule_code LIKE 'RULE-021%';

