-- 为现有规则设置风险等级（完全兼容MySQL安全更新模式）
-- 使用主键id进行JOIN，确保安全更新模式兼容

-- 步骤1：为高风险规则设置风险等级

-- 1.1 高风险规则：根据规则编码（使用主键id进行JOIN）
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE rule_code LIKE 'RULE-001%'
       OR rule_code LIKE 'RULE-011%'
       OR rule_code LIKE 'RULE-012%'
       OR rule_code LIKE 'RULE-021%'
       OR rule_code LIKE 'RULE-023%'
       OR rule_code LIKE 'RULE-024%'
       OR rule_code LIKE 'RULE-025%'
) r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

-- 1.2 高风险规则：根据规则名称（使用主键id进行JOIN）
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE (risk_level IS NULL OR risk_level = '')
      AND (rule_name LIKE '%未披露%' 
        OR rule_name LIKE '%未备案%' 
        OR rule_name LIKE '%虚假%'
        OR rule_name LIKE '%欺骗%')
) r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

-- 步骤2：为中风险规则设置风险等级

-- 2.1 中风险规则：根据规则编码（使用主键id进行JOIN）
UPDATE rules r1
INNER JOIN (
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
        OR rule_code LIKE 'RULE-022%')
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 2.2 中风险规则：根据规则名称（使用主键id进行JOIN）
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE (risk_level IS NULL OR risk_level = '')
      AND (rule_name LIKE '%不明确%' 
        OR rule_name LIKE '%不完整%'
        OR rule_name LIKE '%缺失%'
        OR rule_name LIKE '%未说明%'
        OR rule_name LIKE '%未告知%'
        OR rule_name LIKE '%未提示%')
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 步骤3：为剩余规则设置默认风险等级（中风险）
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE risk_level IS NULL OR risk_level = ''
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 验证：查询风险等级分布
SELECT risk_level, COUNT(*) as count 
FROM rules 
GROUP BY risk_level;

-- 验证：查询RULE-021的风险等级
SELECT rule_code, rule_name, risk_level 
FROM rules 
WHERE rule_code LIKE 'RULE-021%';

