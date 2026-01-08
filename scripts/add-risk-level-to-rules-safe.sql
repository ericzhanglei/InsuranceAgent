-- 为rules表添加risk_level字段（安全模式兼容版本）
-- 用于存储规则的风险等级（高风险、中风险、低风险）

-- 1. 添加risk_level字段（如果不存在）
-- 注意：如果字段已存在会报错"Duplicate column name"，可以忽略此错误，直接执行后续UPDATE语句
-- 或者先检查字段是否存在：
-- SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'rules' AND COLUMN_NAME = 'risk_level';

ALTER TABLE rules 
ADD COLUMN risk_level VARCHAR(32) COMMENT '风险等级（高风险、中风险、低风险）' AFTER rule_expression;

-- 2. 为现有规则设置默认风险等级（使用临时表方式，兼容安全更新模式）

-- 2.1 高风险规则：根据规则编码（使用rule_code索引）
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

-- 2.2 高风险规则：根据规则名称（使用主键id）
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

-- 2.3 中风险规则：根据规则编码（使用rule_code索引）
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

-- 2.4 中风险规则：根据规则名称（使用主键id）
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

-- 2.5 默认中风险：使用主键id
UPDATE rules r1
INNER JOIN (
    SELECT id FROM rules 
    WHERE risk_level IS NULL
) r2 ON r1.id = r2.id
SET r1.risk_level = '中风险';

-- 3. 添加索引以提高查询性能（如果不存在）
-- 注意：如果索引已存在会报错，可以忽略
CREATE INDEX idx_risk_level ON rules(risk_level);

