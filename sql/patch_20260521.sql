-- ============================================================
-- 补丁 2026-05-21: 评估算法改进
-- 1. 系统配置表（学期参数化 + AHP权重 + 预警阈值）
-- 2. edu_warning_record 新增 ref_id 字段（精确预警匹配）
-- ============================================================

-- 1. 系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(50) NOT NULL UNIQUE,
    config_value VARCHAR(200),
    description VARCHAR(200),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sys_config (config_key, config_value, description) VALUES
('current_semester', '2025-2026-2', '当前学期'),
('evaluation_weights_student', '0.55,0.30,0.15', '学生评估权重:学业,出勤,作业(AHP)'),
('evaluation_weights_teacher', '0.35,0.20,0.20,0.15,0.10', '教师评估权重:教学质量,满意度,教学方法,教学内容,课堂管理(AHP)'),
('evaluation_weights_course', '0.35,0.25,0.20,0.10,0.10', '课程评估权重:学生成绩,满意度,教学效果,内容难度,实践性(AHP)'),
('warning_threshold_grade', '45,60', '成绩预警阈值:重度(低于),中度(低于)'),
('warning_threshold_attendance', '50,60,70', '出勤预警阈值:重度(低于),中度(低于),轻度(低于)'),
('warning_threshold_comprehensive', '55,62,70', '综合预警阈值:重度(低于),中度(低于),轻度(低于)');

-- 2. 预警表新增 ref_id 字段
ALTER TABLE edu_warning_record ADD COLUMN ref_id BIGINT COMMENT '关联实体ID(用于精确去重)';
ALTER TABLE edu_warning_record ADD INDEX idx_student_type_ref (student_id, warn_type, status);
