-- 检查rules表的索引
SHOW INDEX FROM insurance_compliance.rules;

-- 如果索引不存在，手动创建（如果JPA没有自动创建）
-- CREATE INDEX idx_status ON insurance_compliance.rules(status);
-- CREATE INDEX idx_category_status ON insurance_compliance.rules(rule_category, status);
-- CREATE INDEX idx_rule_code ON insurance_compliance.rules(rule_code);

-- 检查表的数据量
SELECT COUNT(*) as total_rules FROM insurance_compliance.rules;
SELECT COUNT(*) as active_rules FROM insurance_compliance.rules WHERE status = 'ACTIVE';

-- 检查查询性能（执行计划）
EXPLAIN SELECT * FROM insurance_compliance.rules WHERE status = 'ACTIVE' LIMIT 20;


