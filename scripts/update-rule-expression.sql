-- 更新RULE-001规则的规则表达式
-- 根据测试用例文档，规则表达式应该是：(费率表|条款费率|保险费率).*?(未备案|未经批准|未按照规定使用)

UPDATE rules 
SET rule_expression = '(费率表|条款费率|保险费率).*?(未备案|未经批准|未按照规定使用|未向监管机构备案)'
WHERE rule_code = 'RULE-001-条款费率违规';

-- 验证更新结果
SELECT id, rule_code, rule_name, rule_expression, rule_category, status 
FROM rules 
WHERE rule_code = 'RULE-001-条款费率违规';



