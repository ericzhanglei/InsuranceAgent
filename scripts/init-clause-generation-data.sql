-- 产品条款自动生成服务初始化数据脚本
-- 执行顺序：
-- 1. 先执行 init-clause-generation-tables.sql 创建表结构
-- 2. 再执行本脚本初始化模板和历史条款数据

-- ============================================
-- 第一部分：初始化条款模板数据
-- ============================================

-- 1. 分红险模板
INSERT INTO clause_templates (template_name, product_type, template_structure, version, description, status, created_by, updated_by)
VALUES (
    '分红险标准模板',
    'DIVIDEND',
    '{
        "sections": [
            {"name": "保险合同构成", "order": 1, "required": true},
            {"name": "投保范围", "order": 2, "required": true},
            {"name": "保险责任", "order": 3, "required": true},
            {"name": "责任免除", "order": 4, "required": true},
            {"name": "保险金额和保险费", "order": 5, "required": true},
            {"name": "保险期间", "order": 6, "required": true},
            {"name": "红利分配", "order": 7, "required": true},
            {"name": "现金价值", "order": 8, "required": true},
            {"name": "合同解除", "order": 9, "required": true},
            {"name": "争议处理", "order": 10, "required": true}
        ],
        "benefitDemo": {
            "type": "dividend",
            "tiers": 2,
            "tier1": {"name": "保证利益演示", "assumedRate": 0},
            "tier2": {"name": "红利利益演示", "maxAssumedRate": 0.045}
        }
    }',
    'V1.0',
    '分红险标准条款模板，包含10个标准章节，支持两档利益演示（保证利益、红利利益）',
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
            {"name": "保险合同构成", "order": 1, "required": true},
            {"name": "投保范围", "order": 2, "required": true},
            {"name": "保险责任", "order": 3, "required": true},
            {"name": "责任免除", "order": 4, "required": true},
            {"name": "保险金额和保险费", "order": 5, "required": true},
            {"name": "保险期间", "order": 6, "required": true},
            {"name": "账户管理", "order": 7, "required": true},
            {"name": "结算利率", "order": 8, "required": true},
            {"name": "保额调整", "order": 9, "required": false},
            {"name": "合同解除", "order": 10, "required": true},
            {"name": "争议处理", "order": 11, "required": true}
        ],
        "benefitDemo": {
            "type": "universal",
            "tiers": 2,
            "tier1": {"name": "最低保证利益演示", "assumedRate": "minGuaranteedRate"},
            "tier2": {"name": "万能结息利益演示", "maxAssumedRate": 0.04}
        }
    }',
    'V1.0',
    '万能险标准条款模板，包含账户管理、结算利率等特殊章节，支持两档利益演示',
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
            {"name": "保险合同构成", "order": 1, "required": true},
            {"name": "投保范围", "order": 2, "required": true},
            {"name": "保险责任", "order": 3, "required": true},
            {"name": "责任免除", "order": 4, "required": true},
            {"name": "保险金额和保险费", "order": 5, "required": true},
            {"name": "保险期间", "order": 6, "required": true},
            {"name": "投资账户", "order": 7, "required": true},
            {"name": "费用扣除", "order": 8, "required": true},
            {"name": "账户价值", "order": 9, "required": true},
            {"name": "合同解除", "order": 10, "required": true},
            {"name": "争议处理", "order": 11, "required": true}
        ],
        "benefitDemo": {
            "type": "investment",
            "tiers": 3,
            "tier1": {"name": "乐观情景演示", "maxAssumedRate": 0.06},
            "tier2": {"name": "中性情景演示", "maxAssumedRate": 0.035},
            "tier3": {"name": "悲观情景演示", "maxAssumedRate": -0.01, "mustIncludeNegative": true}
        }
    }',
    'V1.0',
    '投连险标准条款模板，包含投资账户、费用扣除等特殊章节，支持三档利益演示（包含负收益）',
    'ACTIVE',
    'system',
    'system'
);

-- ============================================
-- 第二部分：初始化历史条款库数据
-- ============================================

-- 注意：由于条款内容较长，这里只插入关键信息，完整的条款内容可以从Markdown文件导入
-- 实际使用时，可以通过API或导入工具批量导入完整条款内容

-- 1. 中国人寿 - 国寿鑫益丰年养老年金保险（分红型）
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'DIVIDEND',
    '中国人寿',
    '国寿鑫益丰年养老年金保险（分红型）',
    'CL-DIV-2024-001',
    'V1.0',
    '2024-01-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["养老年金","身故保险金"],"收益模式":"分红型","费用结构":["初始费用","账户管理费"],"分红比例":"根据公司经营状况确定，红利可能为零"}',
    'docs/导入数据/历史条款库/中国人寿_国寿鑫益丰年养老年金保险_分红险_V1.0.md'
);

-- 2. 太平洋保险 - 太保金佑人生分红险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'DIVIDEND',
    '太平洋保险',
    '太保金佑人生终身寿险（分红型）',
    'CPIC-DIV-2024-001',
    'V1.0',
    '2024-04-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残"],"收益模式":"分红型","费用结构":["初始费用","账户管理费"]}',
    'docs/导入数据/历史条款库/太平洋保险_太保金佑人生分红险_分红险_V1.0.md'
);

-- 3. 新华保险 - 新华惠鑫年金保险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'DIVIDEND',
    '新华保险',
    '新华惠鑫年金保险（分红型）',
    'NCI-DIV-2024-001',
    'V1.0',
    '2024-05-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残","年金给付"],"收益模式":"分红型"}',
    'docs/导入数据/历史条款库/新华保险_新华惠鑫年金保险_分红险_V1.0.md'
);

-- 4. 泰康人寿 - 幸福享佑年金保险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'DIVIDEND',
    '泰康人寿',
    '泰康幸福享佑年金保险（分红型）',
    'TK-DIV-2024-002',
    'V1.0',
    '2024-01-15',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残","年金给付"],"收益模式":"分红型"}',
    'docs/导入数据/历史条款库/泰康人寿_幸福享佑年金保险_分红险_V1.0.md'
);

-- 5. 泰康人寿 - 保盈两全保险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'DIVIDEND',
    '泰康人寿',
    '泰康保盈两全保险（分红型）',
    'TK-DIV-2024-003',
    'V1.0',
    '2024-02-15',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残","满期保险金"],"收益模式":"分红型"}',
    'docs/导入数据/历史条款库/泰康人寿_保盈两全保险_分红险_V1.0.md'
);

-- 6. 平安保险 - 平安智盈人生万能险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'UNIVERSAL',
    '平安保险',
    '平安智盈人生万能保险',
    'PA-UNI-2024-001',
    'V2.0',
    '2024-01-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故保险金","全残保险金"],"收益模式":"万能型","费用结构":["初始费用","账户管理费","风险保险费"],"最低保证利率":2.5}',
    'docs/导入数据/历史条款库/平安保险_平安智盈人生万能险_万能险_V2.0.md'
);

-- 7. 阳光保险 - 阳光财富人生万能险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'UNIVERSAL',
    '阳光保险',
    '阳光财富人生终身寿险（万能型）',
    'SSIC-UNI-2024-001',
    'V1.0',
    '2024-06-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残"],"收益模式":"万能型","最低保证利率":2.5}',
    'docs/导入数据/历史条款库/阳光保险_阳光财富人生万能险_万能险_V1.0.md'
);

-- 8. 泰康人寿 - 聚福团体终身寿险（万能型）
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'UNIVERSAL',
    '泰康人寿',
    '泰康聚福团体终身寿险（万能型）',
    'TK-UNI-2024-002',
    'V1.0',
    '2024-03-15',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残"],"收益模式":"万能型","最低保证利率":2.5}',
    'docs/导入数据/历史条款库/泰康人寿_聚福团体终身寿险_万能险_V1.0.md'
);

-- 9. 泰康人寿 - 财富优选终身寿险（投连险）
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'INVESTMENT',
    '泰康人寿',
    '财富优选终身寿险（投资连结型）',
    'TK-INV-2024-001',
    'V1.0',
    '2024-01-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故保险金","全残保险金"],"收益模式":"投资连结型","费用结构":["初始费用","账户管理费","风险保险费"],"投资账户":["激进型","稳健型","保守型"]}',
    'docs/导入数据/历史条款库/泰康人寿_财富优选终身寿险_投连险_V1.0.md'
);

-- 10. 友邦保险 - 友邦全佑一生投连险
INSERT INTO historical_clauses (
    product_type, insurance_company, product_name, product_code, version,
    release_date, filing_number, key_elements, file_path
)
VALUES (
    'INVESTMENT',
    '友邦保险',
    '友邦全佑一生终身寿险（投资连结型）',
    'AIA-INV-2024-001',
    'V1.0',
    '2024-07-01',
    '银保监备案[2024]XXX号',
    '{"保障范围":["身故","全残"],"收益模式":"投资连结型","投资账户":["成长型","平衡型","稳健型"],"投资风险":"投资收益不确定，可能出现负收益和本金损失"}',
    'docs/导入数据/历史条款库/友邦保险_友邦全佑一生投连险_投连险_V1.0.md'
);

-- ============================================
-- 说明：
-- 1. 模板数据已初始化，包含三种产品类型的标准模板
-- 2. 历史条款库数据已初始化基本信息，完整的条款内容需要从Markdown文件导入
-- 3. 可以通过API接口或导入工具批量导入完整条款内容
-- ============================================

