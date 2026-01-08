-- 为rules表添加risk_level字段
-- 用于存储规则的风险等级（高风险、中风险、低风险）

ALTER TABLE rules 
ADD COLUMN risk_level VARCHAR(32) COMMENT '风险等级（高风险、中风险、低风险）' AFTER rule_expression;

-- 为现有规则设置默认风险等级（根据规则编码判断，使用主键id）
-- 方法：先查询符合条件的规则ID，然后更新

-- 高风险规则：使用rule_code（已建立索引）
UPDATE rules 
SET risk_level = '高风险' 
WHERE rule_code IN (
    SELECT rule_code FROM (
        SELECT rule_code FROM rules 
        WHERE rule_code LIKE 'RULE-001%'
           OR rule_code LIKE 'RULE-011%'
           OR rule_code LIKE 'RULE-012%'
           OR rule_code LIKE 'RULE-021%'
           OR rule_code LIKE 'RULE-023%'
           OR rule_code LIKE 'RULE-024%'
           OR rule_code LIKE 'RULE-025%'
    ) AS temp
);

-- 高风险规则：根据规则名称（使用主键id）
UPDATE rules 
SET risk_level = '高风险' 
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE risk_level IS NULL
          AND (rule_name LIKE '%未披露%' 
            OR rule_name LIKE '%未备案%' 
            OR rule_name LIKE '%虚假%'
            OR rule_name LIKE '%欺骗%')
    ) AS temp
);

-- 中风险规则：使用rule_code（已建立索引）
UPDATE rules 
SET risk_level = '中风险' 
WHERE rule_code IN (
    SELECT rule_code FROM (
        SELECT rule_code FROM rules 
        WHERE risk_level IS NULL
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

-- 中风险规则：根据规则名称（使用主键id）
UPDATE rules 
SET risk_level = '中风险' 
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE risk_level IS NULL
          AND (rule_name LIKE '%不明确%' 
            OR rule_name LIKE '%不完整%'
            OR rule_name LIKE '%缺失%'
            OR rule_name LIKE '%未说明%'
            OR rule_name LIKE '%未告知%'
            OR rule_name LIKE '%未提示%')
    ) AS temp
);

-- 默认中风险：使用主键id
UPDATE rules 
SET risk_level = '中风险' 
WHERE id IN (
    SELECT id FROM (
        SELECT id FROM rules 
        WHERE risk_level IS NULL
    ) AS temp
);

-- 添加索引以提高查询性能
CREATE INDEX idx_risk_level ON rules(risk_level);

