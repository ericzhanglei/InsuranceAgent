-- 初始化条款模板数据

-- 1. 分红险模板
INSERT INTO clause_templates (template_name, product_type, template_structure, version, description, status, created_by, updated_by)
VALUES (
    '分红险标准模板',
    'DIVIDEND',
    '{
        "sections": [
            {"name": "保险合同构成", "order": 1},
            {"name": "投保范围", "order": 2},
            {"name": "保险责任", "order": 3},
            {"name": "责任免除", "order": 4},
            {"name": "保险金额和保险费", "order": 5},
            {"name": "保险期间", "order": 6},
            {"name": "红利分配", "order": 7},
            {"name": "现金价值", "order": 8},
            {"name": "合同解除", "order": 9},
            {"name": "争议处理", "order": 10}
        ]
    }',
    'V1.0',
    '分红险标准条款模板，包含10个标准章节',
    'ACTIVE',
    'system',
    'system'
);

-- 2. 万能险模板
INSERT INTO clause_templates (template_name, product_type, template_structure, version, description, status, created_by, updated_by)
VALUES (
    '万能险标准模板',
    'UNIVERSAL',
    '{
        "sections": [
            {"name": "保险合同构成", "order": 1},
            {"name": "投保范围", "order": 2},
            {"name": "保险责任", "order": 3},
            {"name": "责任免除", "order": 4},
            {"name": "保险金额和保险费", "order": 5},
            {"name": "保险期间", "order": 6},
            {"name": "账户管理", "order": 7},
            {"name": "结算利率", "order": 8},
            {"name": "保额调整", "order": 9},
            {"name": "合同解除", "order": 10},
            {"name": "争议处理", "order": 11}
        ]
    }',
    'V1.0',
    '万能险标准条款模板，包含账户管理、结算利率等特殊章节',
    'ACTIVE',
    'system',
    'system'
);

-- 3. 投连险模板
INSERT INTO clause_templates (template_name, product_type, template_structure, version, description, status, created_by, updated_by)
VALUES (
    '投连险标准模板',
    'INVESTMENT',
    '{
        "sections": [
            {"name": "保险合同构成", "order": 1},
            {"name": "投保范围", "order": 2},
            {"name": "保险责任", "order": 3},
            {"name": "责任免除", "order": 4},
            {"name": "保险金额和保险费", "order": 5},
            {"name": "保险期间", "order": 6},
            {"name": "投资账户", "order": 7},
            {"name": "费用扣除", "order": 8},
            {"name": "账户价值", "order": 9},
            {"name": "合同解除", "order": 10},
            {"name": "争议处理", "order": 11}
        ]
    }',
    'V1.0',
    '投连险标准条款模板，包含投资账户、费用扣除等特殊章节',
    'ACTIVE',
    'system',
    'system'
);

