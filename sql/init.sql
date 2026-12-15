-- 骨科术后康复云随访系统 建库建表脚本
-- MySQL 8。示例数据（模拟账号与业务数据）由后端首次启动时自动生成，均为模拟数据。

CREATE DATABASE IF NOT EXISTS ortho_rehab DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE ortho_rehab;

-- 1. 用户表（密码存 BCrypt 加盐哈希，不存明文）
CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt 加盐哈希密码',
  real_name VARCHAR(50),
  role VARCHAR(20) NOT NULL COMMENT 'patient/doctor/admin',
  phone VARCHAR(20),
  status TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 患者档案表
CREATE TABLE IF NOT EXISTS patient (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '关联 sys_user.id',
  name VARCHAR(50) NOT NULL,
  gender VARCHAR(10),
  age INT,
  surgery_type VARCHAR(100) COMMENT '手术类型',
  surgery_date DATE COMMENT '手术日期',
  limb_side VARCHAR(10) COMMENT '左肢/右肢',
  implant VARCHAR(100) COMMENT '植入物信息',
  allergy_history VARCHAR(200) COMMENT '过敏史',
  doctor_id BIGINT COMMENT '主管医生 id',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user (user_id), INDEX idx_doctor (doctor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 康复计划表
CREATE TABLE IF NOT EXISTS rehab_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  stage VARCHAR(20) COMMENT '康复阶段',
  action_name VARCHAR(100) COMMENT '训练动作名称',
  sets INT COMMENT '组数',
  reps INT COMMENT '每组次数',
  frequency VARCHAR(50) COMMENT '每日频次',
  start_date DATE, end_date DATE,
  status VARCHAR(10) DEFAULT 'published' COMMENT 'draft/published',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 训练记录表（打卡）
CREATE TABLE IF NOT EXISTS training_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  plan_id BIGINT,
  reps_done INT COMMENT '完成次数',
  angle DECIMAL(5,2) COMMENT '关节活动角度',
  vas_score DECIMAL(3,1) COMMENT 'VAS疼痛评分0-10',
  remark VARCHAR(200),
  record_date DATE NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_patient_date (patient_id, record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 留言表
CREATE TABLE IF NOT EXISTS message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT,
  content VARCHAR(500) NOT NULL,
  reply VARCHAR(500),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  reply_time DATETIME,
  INDEX idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 预警表
CREATE TABLE IF NOT EXISTS warning (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  patient_id BIGINT NOT NULL,
  type VARCHAR(50) COMMENT 'pain/low_compliance',
  detail VARCHAR(200),
  level VARCHAR(10) COMMENT 'warn/danger',
  handled TINYINT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_patient (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 操作日志表
CREATE TABLE IF NOT EXISTS operate_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50),
  operation VARCHAR(200),
  ip VARCHAR(50),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
