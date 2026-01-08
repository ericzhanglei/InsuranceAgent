-- 插入示例规则数据

USE insurance_compliance;

-- 插入规则示例
INSERT INTO rules (rule_code, rule_name, rule_category, rule_type, rule_content, rule_expression, priority, status, effective_date, version) VALUES
('RULE_001', '条款费率备案检查', '条款费率规则', '义务性', '保险条款和保险费率应当依法报保险监督管理机构批准或者备案', 'contains("备案") OR contains("批准")', 10, 'ACTIVE', '2024-01-01', '1.0'),
('RULE_002', '禁止销售误导', '销售行为规则', '禁止性', '不得欺骗投保人、被保险人或者受益人', 'contains("欺骗") OR contains("误导")', 10, 'ACTIVE', '2024-01-01', '1.0'),
('RULE_003', '禁止隐瞒重要情况', '销售行为规则', '禁止性', '不得对投保人隐瞒与保险合同有关的重要情况', 'contains("隐瞒")', 10, 'ACTIVE', '2024-01-01', '1.0'),
('RULE_004', '禁止违规回扣', '销售行为规则', '禁止性', '不得给予投保人保险合同约定以外的保险费回扣', 'contains("回扣")', 10, 'ACTIVE', '2024-01-01', '1.0'),
('RULE_005', '禁止虚假资料', '数据真实性规则', '禁止性', '不得编制或者提供虚假的报告、报表、文件、资料', 'contains("虚假") OR contains("伪造")', 10, 'ACTIVE', '2024-01-01', '1.0');


