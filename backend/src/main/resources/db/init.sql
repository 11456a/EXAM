-- 在线考试系统 数据库初始化脚本
-- MySQL 8.0
CREATE DATABASE IF NOT EXISTS online_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_exam;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(128) NOT NULL COMMENT 'BCrypt 密码哈希',
    real_name VARCHAR(64) COMMENT '姓名（测试数据使用虚拟姓名）',
    role VARCHAR(16) NOT NULL DEFAULT 'STUDENT' COMMENT 'ADMIN/TEACHER/STUDENT',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(32) NOT NULL UNIQUE COMMENT 'ADMIN/TEACHER/STUDENT',
    role_name VARCHAR(64) NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 题目分类表
CREATE TABLE IF NOT EXISTS question_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    parent_id BIGINT NOT NULL DEFAULT 0,
    sort INT NOT NULL DEFAULT 0,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 题目表（选项以 JSON 存储，避免额外 JOIN，支撑常数级 SQL）
CREATE TABLE IF NOT EXISTS question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    type VARCHAR(16) NOT NULL COMMENT 'SINGLE/MULTI/JUDGE/SUBJECTIVE',
    stem VARCHAR(1000) NOT NULL COMMENT '题干',
    options_json JSON COMMENT '选项 JSON 数组，判断题/主观题为 NULL',
    answer VARCHAR(500) NOT NULL COMMENT '答案：单选A/多选ABD/判断T/F/主观题评分要点',
    analysis VARCHAR(1000) COMMENT '解析',
    score DECIMAL(6,2) NOT NULL DEFAULT 1.00 COMMENT '建议分值',
    stem_md5 CHAR(32) NOT NULL COMMENT '题干 MD5，用于重复题干拦截',
    difficulty TINYINT NOT NULL DEFAULT 3 COMMENT '1易 2中 3难',
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stem_md5 (stem_md5),
    KEY idx_category (category_id),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 试卷表
CREATE TABLE IF NOT EXISTS paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    total_score DECIMAL(6,2) NOT NULL COMMENT '设定总分',
    duration_minutes INT NOT NULL COMMENT '考试时长（分钟）',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1发布',
    creator_id BIGINT NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 试卷-题目关联表
CREATE TABLE IF NOT EXISTS paper_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    paper_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort INT NOT NULL COMMENT '题序',
    score DECIMAL(6,2) NOT NULL COMMENT '该题分值',
    KEY idx_paper (paper_id),
    UNIQUE KEY uk_paper_question (paper_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 考试记录表
CREATE TABLE IF NOT EXISTS exam_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    paper_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL COMMENT '应结束时间 = start + duration',
    submit_time DATETIME COMMENT '实际提交时间',
    status VARCHAR(16) NOT NULL DEFAULT 'ONGOING' COMMENT 'ONGOING/SUBMITTED/OVERDUE',
    objective_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    subjective_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    total_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_paper_user (paper_id, user_id) COMMENT '同一考生不可重复开考（事务 + Redis 锁双保险）',
    KEY idx_paper_score (paper_id, total_score),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 作答明细表
CREATE TABLE IF NOT EXISTS answer_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer VARCHAR(1000) COMMENT '考生答案',
    correct_answer VARCHAR(500) COMMENT '标准答案快照',
    score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    is_correct TINYINT NOT NULL DEFAULT 0,
    KEY idx_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始角色
INSERT IGNORE INTO sys_role (role_code, role_name) VALUES
('ADMIN', '管理员'), ('TEACHER', '教师'), ('STUDENT', '学生');

-- 初始账号（密码为 BCrypt("123456")，仅用于本地开发；禁止使用真实学生信息）
INSERT IGNORE INTO sys_user (username, password_hash, real_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '管理员', 'ADMIN'),
('teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '教师甲', 'TEACHER'),
('student01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '考生甲', 'STUDENT');
