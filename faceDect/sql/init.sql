-- ============================================
-- 人脸识别签到系统 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS face_attendance
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE face_attendance;

-- 部门表
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '部门名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '部门表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    department_id BIGINT COMMENT '部门ID',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    avatar VARCHAR(500) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 人脸表
CREATE TABLE IF NOT EXISTS user_face (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    face_image_path VARCHAR(500) COMMENT '人脸图片路径',
    feature_data MEDIUMBLOB COMMENT '人脸特征数据',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) COMMENT '用户人脸表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS attendance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    check_in_time DATETIME COMMENT '签到时间',
    check_out_time DATETIME COMMENT '签退时间',
    check_in_image VARCHAR(500) COMMENT '签到图片',
    check_out_image VARCHAR(500) COMMENT '签退图片',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态: NORMAL/LATE/EARLY/ABSENT',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_check_in_time (check_in_time)
) COMMENT '签到记录表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '描述'
) COMMENT '系统配置表';

-- 插入默认部门
INSERT INTO sys_department (name, parent_id, sort_order) VALUES
('技术部', 0, 1),
('产品部', 0, 2),
('市场部', 0, 3),
('人事部', 0, 4);

-- 插入默认管理员 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin', '$2b$12$9SkCrR2MfEnKqiov4qdWQOUnpHCvdkdK8PZf.Xfm6xGE5hUpa4ooG', '系统管理员', 'ADMIN', 1);

-- 插入默认配置
INSERT INTO sys_config (config_key, config_value, description) VALUES
('check_in_start', '09:00', '签到开始时间'),
('check_in_end', '12:00', '签到截止时间'),
('late_threshold', '09:00', '迟到判定时间'),
('early_threshold', '18:00', '早退判定时间');
