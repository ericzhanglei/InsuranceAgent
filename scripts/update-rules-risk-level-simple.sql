-- 为现有规则设置风险等级（简化版本，使用WHERE id IN）
-- 如果临时表方式不行，可以使用这个版本

-- 步骤1：为高风险规则设置风险等级
UPDATE rules 
SET risk_level = '高风险'
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE rule_code LIKE 'RULE-001%'
           OR rule_code LIKE 'RULE-011%'
           OR rule_code LIKE 'RULE-012%'
           OR rule_code LIKE 'RULE-021%'
           OR rule_code LIKE 'RULE-023%'
           OR rule_code LIKE 'RULE-024%'
           OR rule_code LIKE 'RULE-025%'
    ) AS temp
);

-- 步骤2：为高风险规则（根据规则名称）设置风险等级
UPDATE rules 
SET risk_level = '高风险'
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE (risk_level IS NULL OR risk_level = '')
          AND (rule_name LIKE '%未披露%' 
            OR rule_name LIKE '%未备案%' 
            OR rule_name LIKE '%虚假%'
            OR rule_name LIKE '%欺骗%')
    ) AS temp
);

-- 步骤3：为中风险规则设置风险等级
UPDATE rules 
SET risk_level = '中风险'
WHERE id IN (
    SELECT id FROM (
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
    ) AS temp
);

-- 步骤4：为中风险规则（根据规则名称）设置风险等级
UPDATE rules 
SET risk_level = '中风险'
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE (risk_level IS NULL OR risk_level = '')
          AND (rule_name LIKE '%不明确%' 
            OR rule_name LIKE '%不完整%'
            OR rule_name LIKE '%缺失%'
            OR rule_name LIKE '%未说明%'
            OR rule_name LIKE '%未告知%'
            OR rule_name LIKE '%未提示%')
    ) AS temp
);

-- 步骤5：为剩余规则设置默认风险等级（中风险）
UPDATE rules 
SET risk_level = '中风险'
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE risk_level IS NULL OR risk_level = ''
    ) AS temp
);

-- 验证：查询风险等级分布
SELECT risk_level, COUNT(*) as count 
FROM rules 
GROUP BY risk_level;

-- 验证：查询RULE-021的风险等级
SELECT rule_code, rule_name, risk_level 
FROM rules 
WHERE rule_code LIKE 'RULE-021%';

