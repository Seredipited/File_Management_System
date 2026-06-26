-- 创建数据库
CREATE DATABASE IF NOT EXISTS file_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE file_management;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(500) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: USER-普通用户, ADMIN-管理员',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    total_space BIGINT DEFAULT 5368709120 COMMENT '总存储空间(字节) 默认5GB',
    used_space BIGINT DEFAULT 0 COMMENT '已用存储空间(字节)',
    third_party_type VARCHAR(20) COMMENT '第三方登录类型: wechat, qq, github',
    third_party_open_id VARCHAR(100) COMMENT '第三方登录openId',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_third_party (third_party_type, third_party_open_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 文件表
CREATE TABLE IF NOT EXISTS t_file (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    file_key VARCHAR(100) NOT NULL COMMENT '文件唯一标识',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父目录ID，0表示根目录',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_type VARCHAR(20) DEFAULT 'file' COMMENT '文件类型: folder-文件夹, file-文件',
    suffix VARCHAR(20) COMMENT '文件后缀',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    md5 VARCHAR(64) COMMENT '文件MD5',
    category VARCHAR(20) COMMENT '文件分类: text, image, video, audio, office, other',
    storage_path VARCHAR(500) COMMENT 'MinIO存储路径',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除: 0-正常, 1-回收站, 2-彻底删除',
    recycle_time DATETIME COMMENT '回收站删除时间(30天后自动清除)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_md5 (md5),
    INDEX idx_category (category),
    INDEX idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 分享表
CREATE TABLE IF NOT EXISTS t_share (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分享ID',
    share_code VARCHAR(20) NOT NULL UNIQUE COMMENT '分享码',
    share_url VARCHAR(500) COMMENT '分享链接',
    file_id BIGINT NOT NULL COMMENT '文件ID',
    user_id BIGINT NOT NULL COMMENT '分享者用户ID',
    extract_code VARCHAR(10) COMMENT '提取码',
    expire_time DATETIME COMMENT '过期时间',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-有效, 0-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_share_code (share_code),
    INDEX idx_user_id (user_id),
    INDEX idx_file_id (file_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分享表';

-- 插入默认管理员账号 (admin / admin123)
INSERT INTO t_user (username, password, nickname, role, status, total_space, used_space)
VALUES ('admin', MD5('admin123'), '系统管理员', 'ADMIN', 1, 10737418240, 0);

-- 插入测试普通用户 (test / test123)
INSERT INTO t_user (username, password, nickname, role, status, total_space, used_space)
VALUES ('test', MD5('test123'), '测试用户', 'USER', 1, 5368709120, 0);
