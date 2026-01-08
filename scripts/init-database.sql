-- 保险公司风控合规系统数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS insurance_compliance DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE insurance_compliance;

-- 法规文档表
CREATE TABLE IF NOT EXISTS regulation_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    regulation_name VARCHAR(256) NOT NULL COMMENT '法规名称',
    regulation_type VARCHAR(64) COMMENT '法规类型',
    publish_org VARCHAR(128) COMMENT '发布机构',
    publish_date DATE COMMENT '发布日期',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '失效日期',
    regulation_no VARCHAR(128) COMMENT '法规文号',
    file_path VARCHAR(512) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_format VARCHAR(32) COMMENT '文件格式',
    version VARCHAR(32) COMMENT '版本号',
    status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_regulation_name (regulation_name),
    INDEX idx_regulation_type (regulation_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法规文档表';

-- 法规条款表
CREATE TABLE IF NOT EXISTS regulation_articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    regulation_id BIGINT NOT NULL COMMENT '法规ID',
    article_number VARCHAR(64) NOT NULL COMMENT '条款编号',
    article_title VARCHAR(256) COMMENT '条款标题',
    article_content TEXT COMMENT '条款内容',
    article_type VARCHAR(32) COMMENT '条款类型',
    subject VARCHAR(128) COMMENT '适用对象',
    scope VARCHAR(256) COMMENT '适用范围',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_regulation_id (regulation_id),
    INDEX idx_article_number (article_number),
    INDEX idx_article_type (article_type),
    FOREIGN KEY (regulation_id) REFERENCES regulation_documents(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法规条款表';

-- 违规行为表
CREATE TABLE IF NOT EXISTS violation_behaviors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    article_id BIGINT NOT NULL COMMENT '条款ID',
    item_number VARCHAR(32) COMMENT '项号',
    behavior TEXT COMMENT '违规行为描述',
    violation_type VARCHAR(64) COMMENT '违规类型',
    severity VARCHAR(32) COMMENT '严重程度',
    penalty_info JSON COMMENT '处罚信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_article_id (article_id),
    INDEX idx_violation_type (violation_type),
    INDEX idx_severity (severity),
    FOREIGN KEY (article_id) REFERENCES regulation_articles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规行为表';

-- 规则表
CREATE TABLE IF NOT EXISTS rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rule_code VARCHAR(64) UNIQUE NOT NULL COMMENT '规则编码',
    rule_name VARCHAR(256) NOT NULL COMMENT '规则名称',
    rule_category VARCHAR(64) COMMENT '规则分类',
    rule_type VARCHAR(32) COMMENT '规则类型',
    rule_content TEXT COMMENT '规则内容',
    rule_expression TEXT COMMENT '规则表达式',
    priority INT DEFAULT 0 COMMENT '优先级',
    status VARCHAR(32) DEFAULT 'ACTIVE' COMMENT '状态',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '失效日期',
    version VARCHAR(32) COMMENT '版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_code (rule_code),
    INDEX idx_rule_category (rule_category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则表';

-- 解析任务表
CREATE TABLE IF NOT EXISTS parsing_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(64) UNIQUE NOT NULL COMMENT '任务ID',
    file_name VARCHAR(256) COMMENT '文件名',
    file_path VARCHAR(512) COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_format VARCHAR(32) COMMENT '文件格式',
    parse_type VARCHAR(32) COMMENT '解析类型',
    task_status VARCHAR(32) DEFAULT 'PENDING' COMMENT '任务状态',
    parsed_content TEXT COMMENT '解析内容',
    quality_score DECIMAL(5,2) COMMENT '质量评分',
    error_message TEXT COMMENT '错误信息',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_task_id (task_id),
    INDEX idx_task_status (task_status),
    INDEX idx_file_format (file_format)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='解析任务表';

-- 检查任务表
CREATE TABLE IF NOT EXISTS compliance_tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(64) UNIQUE NOT NULL COMMENT '任务ID',
    task_type VARCHAR(32) NOT NULL COMMENT '任务类型',
    target_type VARCHAR(32) COMMENT '目标类型',
    target_id VARCHAR(64) COMMENT '目标ID',
    target_content TEXT COMMENT '目标内容',
    task_status VARCHAR(32) DEFAULT 'PENDING' COMMENT '任务状态',
    compliance_score DECIMAL(5,2) COMMENT '合规性评分',
    risk_level VARCHAR(32) COMMENT '风险等级',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_task_type (task_type),
    INDEX idx_task_status (task_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检查任务表';

-- 检查结果表
CREATE TABLE IF NOT EXISTS compliance_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(64) NOT NULL COMMENT '任务ID',
    rule_id BIGINT COMMENT '规则ID',
    rule_code VARCHAR(64) COMMENT '规则编码',
    check_item VARCHAR(256) COMMENT '检查项',
    check_result VARCHAR(32) COMMENT '检查结果',
    risk_level VARCHAR(32) COMMENT '风险等级',
    violation_description TEXT COMMENT '违规描述',
    suggestion TEXT COMMENT '改进建议',
    regulation_reference TEXT COMMENT '法规依据',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_rule_id (rule_id),
    INDEX idx_check_result (check_result)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检查结果表';

-- 插入示例数据
INSERT INTO regulation_documents (regulation_name, regulation_type, publish_org, publish_date, effective_date, regulation_no, version, status) VALUES
('中华人民共和国保险法', '法律', '全国人民代表大会常务委员会', '2015-04-24', '2016-10-01', '主席令第XX号', '2015版', 'ACTIVE'),
('财产保险公司保险条款和保险费率管理办法', '部门规章', '国家金融监督管理总局', '2021-01-01', '2021-01-01', '银保监发[2021]XX号', '2021版', 'ACTIVE');

