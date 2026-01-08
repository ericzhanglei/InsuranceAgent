-- 为rules表添加risk_level字段（手动执行版本，兼容安全更新模式）
-- 用于存储规则的风险等级（高风险、中风险、低风险）

-- 步骤1：添加risk_level字段
ALTER TABLE rules 
ADD COLUMN risk_level VARCHAR(32) COMMENT '风险等级（高风险、中风险、低风险）' AFTER rule_expression;

-- 步骤2：为高风险规则设置风险等级（使用INNER JOIN，兼容安全更新模式）

-- 2.1 高风险规则：根据规则编码
UPDATE rules r1
INNER JOIN (
    SELECT rule_code FROM rules 
    WHERE rule_code LIKE 'RULE-001%'
       OR rule_code LIKE 'RULE-011%'
       OR rule_code LIKE 'RULE-012%'
       OR rule_code LIKE 'RULE-021%'
       OR rule_code LIKE 'RULE-023%'
       OR rule_code LIKE 'RULE-024%'
       OR rule_code LIKE 'RULE-025%'
) r2 ON r1.rule_code = r2.rule_code
SET r1.risk_level = '高风险';

-- 2.2 高风险规则：根据规则名称
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE risk_level IS NULL
      AND (rule_name LIKE '%未披露%' 
        OR rule_name LIKE '%未备案%' 
        OR rule_name LIKE '%虚假%'
        OR rule_name LIKE '%欺骗%')
) r2 ON r1.id = r2.id
SET r1.risk_level = '高风险';

-- 步骤3：为中风险规则设置风险等级

-- 3.1 中风险规则：根据规则编码
UPDATE rules r1
INNER JOIN (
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
) r2 ON r1.rule_code = r2.rule_code
SET r1.risk_level = '中风险';

-- 3.2 中风险规则：根据规则名称
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE risk_level IS NULL
      AND (rule_name LIKE '%不明确%' 
        OR rule_name LIKE '%不完整%'
        OR rule_name LIKE '%缺失%'
        OR rule_name LIKE '%未说明%'
        OR rule_name LIKE '%未告知%'
        OR rule_name LIKE '%未提示%')
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 步骤4：为剩余规则设置默认风险等级（中风险）
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE risk_level IS NULL
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 步骤5：添加索引以提高查询性能
CREATE INDEX idx_risk_level ON rules(risk_level);

-- 验证：查询风险等级分布
SELECT risk_level, COUNT(*) as count 
FROM rules 
GROUP BY risk_level;

