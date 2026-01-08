-- 直接测试规则表达式匹配
-- 测试内容包含：费率表 和 未向监管机构备案

-- 查看规则配置
SELECT 
    id, 
    rule_code, 
    rule_name, 
    rule_category,
    rule_expression,
    status
FROM rules 
WHERE rule_code LIKE 'RULE-001%' OR id = 1;

-- 如果规则表达式为空或有问题，更新它
UPDATE rules 
SET rule_expression = '(费率表|条款费率|保险费率).*?(未备案|未经批准|未按照规定使用|未向监管机构备案)'
WHERE id = 1;

-- 验证更新
SELECT id, rule_code, rule_expression FROM rules WHERE id = 1;



