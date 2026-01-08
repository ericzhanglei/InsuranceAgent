-- 产品数据分析数据库表结构
-- 支持多种产品类型（分红险、万能险、投连险等）和多公司

-- 1. 保险公司表
CREATE TABLE IF NOT EXISTS insurance_companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_code VARCHAR(64) UNIQUE NOT NULL COMMENT '公司代码',
    company_name VARCHAR(256) NOT NULL COMMENT '公司名称',
    company_type VARCHAR(32) COMMENT '公司类型（寿险、财险、综合）',
    registration_date DATE COMMENT '注册日期',
    status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '状态（ACTIVE、INACTIVE）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_company_code (company_code),
    INDEX idx_company_name (company_name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险公司表';

-- 2. 产品基本信息表（通用表，支持所有产品类型）
CREATE TABLE IF NOT EXISTS insurance_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(64) UNIQUE NOT NULL COMMENT '产品代码',
    product_name VARCHAR(256) NOT NULL COMMENT '产品名称',
    company_id BIGINT NOT NULL COMMENT '保险公司ID',
    product_type VARCHAR(32) NOT NULL COMMENT '产品类型（DIVIDEND分红险、UNIVERSAL万能险、INVESTMENT投连险）',
    product_category VARCHAR(64) COMMENT '产品分类',
    approval_number VARCHAR(128) COMMENT '备案/批准文号',
    approval_date DATE COMMENT '批准/备案日期',
    launch_date DATE COMMENT '上市日期',
    status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '产品状态（ACTIVE、INACTIVE、DISCONTINUED）',
    min_premium DECIMAL(15, 2) COMMENT '最低保费',
    max_premium DECIMAL(15, 2) COMMENT '最高保费',
    min_coverage DECIMAL(15, 2) COMMENT '最低保额',
    max_coverage DECIMAL(15, 2) COMMENT '最高保额',
    payment_period VARCHAR(64) COMMENT '缴费期（如：趸交、5年、10年、20年）',
    coverage_period VARCHAR(64) COMMENT '保障期（如：终身、至80岁）',
    age_range VARCHAR(64) COMMENT '投保年龄范围（如：0-65岁）',
    product_description TEXT COMMENT '产品描述',
    data_source VARCHAR(64) COMMENT '数据来源（MANUAL手动、API、IMPORT导入）',
    data_version INT DEFAULT 1 COMMENT '数据版本',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_code (product_code),
    INDEX idx_company_id (company_id),
    INDEX idx_product_type (product_type),
    INDEX idx_launch_date (launch_date),
    INDEX idx_status (status),
    INDEX idx_company_type (company_id, product_type),
    FOREIGN KEY (company_id) REFERENCES insurance_companies(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险产品基本信息表';

-- 3. 产品费率表（通用费率信息）
CREATE TABLE IF NOT EXISTS product_rates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    rate_type VARCHAR(32) NOT NULL COMMENT '费率类型（PREMIUM保费、COMMISSION佣金、SURRENDER退保、LOAN贷款）',
    age INT COMMENT '年龄',
    gender VARCHAR(8) COMMENT '性别（MALE、FEMALE、UNISEX）',
    coverage_amount DECIMAL(15, 2) COMMENT '保额',
    premium_amount DECIMAL(15, 2) COMMENT '保费',
    rate_value DECIMAL(10, 6) COMMENT '费率值',
    rate_unit VARCHAR(32) COMMENT '费率单位（PER_THOUSAND每千元、PERCENT百分比）',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '失效日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_rate_type (rate_type),
    INDEX idx_effective_date (effective_date),
    FOREIGN KEY (product_id) REFERENCES insurance_products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品费率表';

-- 4. 分红险产品收益信息表
CREATE TABLE IF NOT EXISTS dividend_product_benefits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    year INT NOT NULL COMMENT '年份',
    dividend_rate DECIMAL(10, 6) COMMENT '分红率（%）',
    dividend_realization_rate DECIMAL(10, 6) COMMENT '红利实现率（%）',
    cumulative_dividend_rate DECIMAL(10, 6) COMMENT '累计红利实现率（%）自起始年份起累计',
    dividend_amount DECIMAL(15, 2) COMMENT '分红金额',
    yield_rate DECIMAL(10, 6) COMMENT '收益率（%）',
    cash_value DECIMAL(15, 2) COMMENT '现金价值',
    surrender_value DECIMAL(15, 2) COMMENT '退保价值',
    data_source VARCHAR(64) COMMENT '数据来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_year (year),
    INDEX idx_product_year (product_id, year),
    FOREIGN KEY (product_id) REFERENCES insurance_products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红险产品收益信息表';

-- 5. 万能险产品账户信息表
CREATE TABLE IF NOT EXISTS universal_product_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    account_type VARCHAR(32) COMMENT '账户类型（GUARANTEED保证、BONUS奖励）',
    month INT NOT NULL COMMENT '月份（1-12）',
    year INT NOT NULL COMMENT '年份',
    settlement_rate DECIMAL(10, 6) COMMENT '结算利率（%）',
    account_value DECIMAL(15, 2) COMMENT '账户价值',
    minimum_guaranteed_rate DECIMAL(10, 6) COMMENT '最低保证利率（%）',
    data_source VARCHAR(64) COMMENT '数据来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_year_month (year, month),
    INDEX idx_product_year_month (product_id, year, month),
    FOREIGN KEY (product_id) REFERENCES insurance_products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='万能险产品账户信息表';

-- 6. 投连险产品投资账户信息表
CREATE TABLE IF NOT EXISTS investment_product_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    account_name VARCHAR(128) COMMENT '账户名称',
    account_type VARCHAR(32) COMMENT '账户类型（AGGRESSIVE激进、BALANCED平衡、CONSERVATIVE保守）',
    date DATE NOT NULL COMMENT '日期',
    unit_price DECIMAL(15, 6) COMMENT '单位净值',
    total_value DECIMAL(15, 2) COMMENT '账户总价值',
    return_rate DECIMAL(10, 6) COMMENT '收益率（%）',
    data_source VARCHAR(64) COMMENT '数据来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_date (date),
    INDEX idx_product_date (product_id, date),
    FOREIGN KEY (product_id) REFERENCES insurance_products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投连险产品投资账户信息表';

-- 7. 产品条款信息表（JSON格式存储，支持灵活扩展）
CREATE TABLE IF NOT EXISTS product_clauses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    clause_type VARCHAR(32) COMMENT '条款类型（COVERAGE保障、EXCLUSION免除、SPECIAL特殊约定）',
    clause_title VARCHAR(256) COMMENT '条款标题',
    clause_content TEXT COMMENT '条款内容',
    clause_order INT COMMENT '条款顺序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_clause_type (clause_type),
    FOREIGN KEY (product_id) REFERENCES insurance_products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品条款信息表';

-- 8. 数据采集任务表
CREATE TABLE IF NOT EXISTS data_collection_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id VARCHAR(64) UNIQUE NOT NULL COMMENT '任务ID',
    task_name VARCHAR(256) COMMENT '任务名称',
    task_type VARCHAR(32) NOT NULL COMMENT '任务类型（MANUAL手动、API、IMPORT导入）',
    product_type VARCHAR(32) COMMENT '产品类型',
    data_source VARCHAR(128) COMMENT '数据源',
    status VARCHAR(32) DEFAULT 'PENDING' COMMENT '状态（PENDING、PROCESSING、SUCCESS、FAILED）',
    total_count INT DEFAULT 0 COMMENT '总记录数',
    success_count INT DEFAULT 0 COMMENT '成功记录数',
    failed_count INT DEFAULT 0 COMMENT '失败记录数',
    error_message TEXT COMMENT '错误信息',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_task_id (task_id),
    INDEX idx_status (status),
    INDEX idx_task_type (task_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据采集任务表';

-- 9. 数据采集任务详情表
CREATE TABLE IF NOT EXISTS data_collection_task_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id VARCHAR(64) NOT NULL COMMENT '任务ID',
    record_index INT COMMENT '记录序号',
    record_data TEXT COMMENT '原始数据（JSON格式）',
    status VARCHAR(32) DEFAULT 'PENDING' COMMENT '状态（PENDING、SUCCESS、FAILED）',
    error_message TEXT COMMENT '错误信息',
    processed_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_task_id (task_id),
    INDEX idx_status (status),
    FOREIGN KEY (task_id) REFERENCES data_collection_tasks(task_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据采集任务详情表';

-- 插入示例保险公司数据
INSERT INTO insurance_companies (company_code, company_name, company_type, status) VALUES
('PICC', '中国人民保险集团股份有限公司', '综合', 'ACTIVE'),
('PINGAN', '中国平安保险（集团）股份有限公司', '综合', 'ACTIVE'),
('CPIC', '中国太平洋保险（集团）股份有限公司', '综合', 'ACTIVE'),
('NCI', '新华人寿保险股份有限公司', '寿险', 'ACTIVE'),
('TAIKANG', '泰康保险集团股份有限公司', '寿险', 'ACTIVE'),
('SUNLIFE', '中英人寿保险有限公司', '寿险', 'ACTIVE'),
('AIA', '友邦保险有限公司', '寿险', 'ACTIVE'),
('ALLIANZ', '中德安联人寿保险有限公司', '寿险', 'ACTIVE')
ON DUPLICATE KEY UPDATE company_name=VALUES(company_name);

