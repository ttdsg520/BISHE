-- 杨树种质资源信息管理系统 MySQL 8.0+
CREATE DATABASE IF NOT EXISTS poplar_germplasm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE poplar_germplasm;

-- 用户表（RBAC 简化为角色字段）
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(64)  NOT NULL COMMENT '登录名',
    password        VARCHAR(255) NOT NULL COMMENT 'BCrypt 密码',
    role            VARCHAR(32)  NOT NULL DEFAULT 'USER' COMMENT 'ADMIN/USER',
    email           VARCHAR(128) NULL COMMENT '邮箱',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 种质资源主表（含无性系谱系外键）
CREATE TABLE IF NOT EXISTS germplasm (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    code                VARCHAR(64)  NOT NULL COMMENT '种质编号 YP-年份-序号',
    name                VARCHAR(128) NOT NULL COMMENT '种质名称/无性系名',
    latin_name          VARCHAR(256) NULL COMMENT '拉丁名',
    section             VARCHAR(64)  NULL COMMENT '派系如黑杨派、青杨派',
    classification      VARCHAR(32)  NULL COMMENT '种/变种/杂交种/无性系',
    clone_type          VARCHAR(32)  NULL COMMENT '无性系/实生苗',
    origin              VARCHAR(256) NULL COMMENT '来源地',
    collect_date        DATE         NULL COMMENT '收集日期',
    location            VARCHAR(256) NULL COMMENT '保存地点',
    storage_status      VARCHAR(32)  NULL COMMENT '保存状态',
    father_id           BIGINT       NULL COMMENT '父本种质ID',
    mother_id           BIGINT       NULL COMMENT '母本种质ID',
    hybrid_combination  VARCHAR(256) NULL COMMENT '杂交组合描述',
    chromosome_info     VARCHAR(128) NULL COMMENT '染色体信息',
    description         TEXT         NULL COMMENT '描述',
    image_url           VARCHAR(255) NULL COMMENT '主图-整体形态',
    cold_resistance     VARCHAR(32)  NULL COMMENT '抗寒性（抗寒/较抗寒/敏感）',
    disease_resistance  VARCHAR(32)  NULL COMMENT '抗病性（抗病/中抗/感病）',
    crown_width         DECIMAL(10,2) NULL COMMENT '冠幅（米）',
    volume              DECIMAL(10,4) NULL COMMENT '材积（立方米）',
    create_by           BIGINT       NULL,
    create_time         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_code (code),
    KEY idx_name (name),
    KEY idx_section (section),
    KEY idx_father (father_id),
    KEY idx_mother (mother_id),
    CONSTRAINT fk_g_father FOREIGN KEY (father_id) REFERENCES germplasm (id) ON DELETE SET NULL,
    CONSTRAINT fk_g_mother FOREIGN KEY (mother_id) REFERENCES germplasm (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='杨树种质资源';

-- 多时期性状记录
CREATE TABLE IF NOT EXISTS trait_record (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    germplasm_id     BIGINT        NOT NULL COMMENT '种质ID',
    observation_year INT           NOT NULL COMMENT '观测年份',
    trait_type       VARCHAR(64)   NOT NULL COMMENT 'HEIGHT/DBH/CROWN/VOLUME/...',
    trait_value      DECIMAL(14,4) NULL,
    trait_unit       VARCHAR(32)   NULL,
    recorder         VARCHAR(64)   NULL,
    remark           VARCHAR(512)  NULL,
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_germ_year_type (germplasm_id, observation_year, trait_type),
    KEY idx_germplasm (germplasm_id),
    KEY idx_year (observation_year),
    CONSTRAINT fk_trait_germ FOREIGN KEY (germplasm_id) REFERENCES germplasm (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='性状时序数据';

-- 标签
CREATE TABLE IF NOT EXISTS tag (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(128) NOT NULL,
    dimension    VARCHAR(32)  NOT NULL COMMENT 'TAXONOMY/GEO/TRAIT/RELATION',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name_dim (name, dimension),
    KEY idx_dimension (dimension)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签字典';

CREATE TABLE IF NOT EXISTS germplasm_tag (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    germplasm_id   BIGINT NOT NULL,
    tag_id         BIGINT NOT NULL,
    UNIQUE KEY uk_germ_tag (germplasm_id, tag_id),
    KEY idx_tag (tag_id),
    CONSTRAINT fk_gt_germ FOREIGN KEY (germplasm_id) REFERENCES germplasm (id) ON DELETE CASCADE,
    CONSTRAINT fk_gt_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='种质-标签';

-- 同义词（语义联想）
CREATE TABLE IF NOT EXISTS synonym (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    word          VARCHAR(128) NOT NULL,
    synonym_word  VARCHAR(128) NOT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_word (word),
    UNIQUE KEY uk_word_syn (word(64), synonym_word(64))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查询同义词';

-- 查询日志（共现分析）
CREATE TABLE IF NOT EXISTS query_log (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    query_keyword VARCHAR(256) NOT NULL,
    user_id       BIGINT       NULL,
    query_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_kw (query_keyword(64))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查询日志';

-- 规则配置（权重、模板等，可热更新）
CREATE TABLE IF NOT EXISTS rule_config (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key   VARCHAR(128) NOT NULL,
    config_value VARCHAR(512) NOT NULL,
    description  VARCHAR(256) NULL,
    UNIQUE KEY uk_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐与规则配置';

CREATE TABLE IF NOT EXISTS sys_operation_log (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(64)  NULL,
    operation   VARCHAR(128) NULL,
    detail      TEXT         NULL,
    ip          VARCHAR(64)  NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- 初始化：默认 admin / admin123（BCrypt 在应用启动时写入更安全，此处占位）
INSERT INTO rule_config (config_key, config_value, description) VALUES
('weight.TAXONOMY', '0.30', '分类标签维度权重'),
('weight.GEO', '0.20', '地理标签维度权重'),
('weight.TRAIT', '0.25', '性状标签维度权重'),
('weight.RELATION', '0.25', '亲本关系维度权重'),
('suggest.alpha', '0.6', 'TF-IDF 系数'),
('suggest.beta', '0.4', '共现系数')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

INSERT IGNORE INTO synonym (word, synonym_word) VALUES
('抗病', '抗病虫害'),
('抗寒', '抗寒性'),
('高生长', '生长势'),
('黑杨', '黑杨派');
