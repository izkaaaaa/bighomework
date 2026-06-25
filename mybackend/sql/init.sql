-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS campus_lost_found DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_lost_found;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    real_name VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role INT DEFAULT 0 COMMENT '0-普通用户 1-管理员',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 物品分类表
CREATE TABLE IF NOT EXISTS item_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL,
    sort_order INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 失物招领表
CREATE TABLE IF NOT EXISTS lost_found_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    location VARCHAR(200),
    type INT NOT NULL COMMENT '0-寻物 1-失物',
    status INT DEFAULT 0 COMMENT '0-待处理 1-已认领 2-已过期',
    image_url VARCHAR(500),
    contact_info VARCHAR(100),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_type (type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 认领记录表
CREATE TABLE IF NOT EXISTS claim_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    claim_description TEXT,
    status INT DEFAULT 0 COMMENT '0-待审核 1-已通过 2-已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_item_id (item_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 系统公告表
CREATE TABLE IF NOT EXISTS sys_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    receiver_id BIGINT COMMENT '接收人ID，NULL表示发给所有人',
    title VARCHAR(200) NOT NULL,
    content TEXT,
    is_read INT DEFAULT 0 COMMENT '0-未读 1-已读',
    publisher VARCHAR(50),
    claim_record_id BIGINT COMMENT '关联的认领记录ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 如果已有数据库，执行以下 ALTER 语句补齐缺失字段
ALTER TABLE sys_notice
    ADD COLUMN IF NOT EXISTS receiver_id BIGINT COMMENT '接收人ID' AFTER id,
    ADD COLUMN IF NOT EXISTS is_read INT DEFAULT 0 COMMENT '0-未读 1-已读' AFTER content;
