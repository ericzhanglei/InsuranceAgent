-- 产品条款自动生成服务数据库表结构

-- 1. 条款模板表
CREATE TABLE IF NOT EXISTS clause_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    product_type VARCHAR(50) NOT NULL COMMENT '产品类型：DIVIDEND(分红险), UNIVERSAL(万能险), INVESTMENT(投连险)',
    template_structure TEXT COMMENT '模板结构（JSON格式）',
    version VARCHAR(20) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
    description TEXT COMMENT '模板描述',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE, INACTIVE',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    INDEX idx_product_type (product_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='条款模板表';

-- 2. 历史条款库表
CREATE TABLE IF NOT EXISTS historical_clauses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_type VARCHAR(50) NOT NULL COMMENT '产品类型',
    insurance_company VARCHAR(100) NOT NULL COMMENT '保险公司',
    product_name VARCHAR(200) NOT NULL COMMENT '产品名称',
    product_code VARCHAR(100) COMMENT '产品代码',
    version VARCHAR(20) NOT NULL COMMENT '版本号',
    release_date DATE COMMENT '发布日期',
    filing_number VARCHAR(100) COMMENT '备案号',
    key_elements TEXT COMMENT '关键要素（JSON格式）',
    clause_content LONGTEXT COMMENT '条款全文',
    benefit_demo TEXT COMMENT '利益演示表（JSON格式）',
    risk_prompt TEXT COMMENT '风险提示内容',
    risk_questionnaire TEXT COMMENT '风险告知问卷（JSON格式）',
    file_path VARCHAR(500) COMMENT '原始文件路径',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_type (product_type),
    INDEX idx_insurance_company (insurance_company),
    INDEX idx_product_name (product_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='历史条款库表';

-- 3. 参数配置表
CREATE TABLE IF NOT EXISTS parameter_configs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_type VARCHAR(50) NOT NULL COMMENT '产品类型',
    parameter_name VARCHAR(100) NOT NULL COMMENT '参数名称',
    parameter_value TEXT COMMENT '参数值（JSON格式）',
    parameter_type VARCHAR(50) NOT NULL COMMENT '参数类型：BASIC_INFO, PRODUCT_PARAM, COVERAGE, BENEFIT_DEMO',
    description TEXT COMMENT '参数说明',
    is_required BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否必填',
    validation_rule TEXT COMMENT '验证规则（JSON格式）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_type (product_type),
    INDEX idx_parameter_name (parameter_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参数配置表';

-- 4. 生成的条款表
CREATE TABLE IF NOT EXISTS generated_clauses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clause_id VARCHAR(100) NOT NULL UNIQUE COMMENT '条款ID（UUID）',
    product_type VARCHAR(50) NOT NULL COMMENT '产品类型',
    product_name VARCHAR(200) NOT NULL COMMENT '产品名称',
    product_code VARCHAR(100) COMMENT '产品代码',
    insurance_company VARCHAR(100) COMMENT '保险公司',
    template_id BIGINT COMMENT '使用的模板ID',
    reference_product_id BIGINT COMMENT '参考产品ID（从产品数据服务）',
    input_parameters TEXT COMMENT '输入参数（JSON格式）',
    clause_content LONGTEXT COMMENT '生成的条款内容',
    benefit_demo TEXT COMMENT '利益演示表（JSON格式）',
    risk_prompt TEXT COMMENT '风险提示内容',
    risk_questionnaire TEXT COMMENT '风险告知问卷（JSON格式）',
    compliance_check_result TEXT COMMENT '合规检查结果（JSON格式）',
    version VARCHAR(20) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT, PENDING_REVIEW, REVIEWED, PUBLISHED',
    generate_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    INDEX idx_clause_id (clause_id),
    INDEX idx_product_type (product_type),
    INDEX idx_status (status),
    INDEX idx_reference_product_id (reference_product_id),
    FOREIGN KEY (template_id) REFERENCES clause_templates(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生成的条款表';

-- 5. 条款版本历史表
CREATE TABLE IF NOT EXISTS clause_version_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clause_id VARCHAR(100) NOT NULL COMMENT '条款ID',
    version VARCHAR(20) NOT NULL COMMENT '版本号',
    clause_content LONGTEXT COMMENT '条款内容',
    change_summary TEXT COMMENT '变更摘要',
    change_details TEXT COMMENT '变更详情（JSON格式）',
    changed_by VARCHAR(100) COMMENT '修改人',
    change_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_clause_id (clause_id),
    INDEX idx_version (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='条款版本历史表';

-- 6. 审核记录表
CREATE TABLE IF NOT EXISTS clause_review_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clause_id VARCHAR(100) NOT NULL COMMENT '条款ID',
    review_stage VARCHAR(50) NOT NULL COMMENT '审核阶段：PRODUCT_MANAGER, COMPLIANCE, LEGAL',
    reviewer VARCHAR(100) NOT NULL COMMENT '审核人',
    review_status VARCHAR(20) NOT NULL COMMENT '审核状态：APPROVED, REJECTED, PENDING',
    review_comment TEXT COMMENT '审核意见',
    review_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_clause_id (clause_id),
    INDEX idx_review_stage (review_stage),
    INDEX idx_review_status (review_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

-- 7. 知识库查询日志表
CREATE TABLE IF NOT EXISTS knowledge_base_query_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    query_type VARCHAR(50) NOT NULL COMMENT '查询类型：HISTORICAL_CLAUSE, REGULATION, SIMILARITY_MATCH',
    query_keyword VARCHAR(200) COMMENT '查询关键词',
    query_result_count INT COMMENT '查询结果数量',
    query_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id VARCHAR(100) COMMENT '用户ID',
    INDEX idx_query_type (query_type),
    INDEX idx_query_time (query_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库查询日志表';

