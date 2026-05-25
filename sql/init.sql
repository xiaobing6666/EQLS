CREATE DATABASE IF NOT EXISTS edu_quality_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE edu_quality_system;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS edu_class;
DROP TABLE IF EXISTS edu_student;
DROP TABLE IF EXISTS edu_teacher;
DROP TABLE IF EXISTS edu_course;
DROP TABLE IF EXISTS edu_grade;
DROP TABLE IF EXISTS edu_attendance;
DROP TABLE IF EXISTS edu_questionnaire;
DROP TABLE IF EXISTS edu_questionnaire_answer;
DROP TABLE IF EXISTS edu_evaluation_score;
DROP TABLE IF EXISTS edu_warning_record;
DROP TABLE IF EXISTS edu_improvement;
DROP TABLE IF EXISTS edu_course_class;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户表（四类角色：admin/teacher/student/supervisor）
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL COMMENT 'admin/teacher/student/supervisor',
    avatar VARCHAR(200) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    status TINYINT DEFAULT 1 COMMENT '1正常 0禁用',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 班级
CREATE TABLE edu_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major VARCHAR(80) COMMENT '专业',
    grade VARCHAR(20) COMMENT '年级，如2022',
    student_count INT DEFAULT 0,
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 学生扩展信息
CREATE TABLE edu_student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    student_no VARCHAR(30) UNIQUE COMMENT '学号',
    class_id BIGINT,
    major VARCHAR(80),
    grade VARCHAR(20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 教师扩展信息
CREATE TABLE edu_teacher (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    teacher_no VARCHAR(30) UNIQUE COMMENT '工号',
    department VARCHAR(80) COMMENT '学院/部门',
    title VARCHAR(30) COMMENT '职称'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程
CREATE TABLE edu_course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(30) UNIQUE,
    teacher_id BIGINT COMMENT '主讲教师user_id',
    credit DECIMAL(3,1) DEFAULT 2.0,
    semester VARCHAR(20) COMMENT '如2025-2026-2',
    category VARCHAR(30) COMMENT '必修/选修/实验',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课程-班级关联
CREATE TABLE edu_course_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 成绩
CREATE TABLE edu_grade (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT 'user_id',
    course_id BIGINT NOT NULL,
    semester VARCHAR(20),
    usual_score DECIMAL(5,2) DEFAULT 0 COMMENT '平时成绩',
    exam_score DECIMAL(5,2) DEFAULT 0 COMMENT '期末成绩',
    total_score DECIMAL(5,2) DEFAULT 0 COMMENT '综合成绩',
    grade_level VARCHAR(5) COMMENT '等级A/B/C/D/F',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    UNIQUE KEY uk_student_course_sem (student_id, course_id, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 考勤记录
CREATE TABLE edu_attendance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT 'user_id',
    course_id BIGINT NOT NULL,
    attend_date DATE NOT NULL,
    status TINYINT DEFAULT 1 COMMENT '1出勤 0缺勤 2请假 3迟到',
    semester VARCHAR(20),
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 评教问卷（学生对课程/教师评价）
CREATE TABLE edu_questionnaire (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    course_id BIGINT,
    semester VARCHAR(20),
    status TINYINT DEFAULT 1 COMMENT '1进行中 0已结束',
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 问卷答案
CREATE TABLE edu_questionnaire_answer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    questionnaire_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL COMMENT 'user_id',
    teaching_score DECIMAL(5,2) COMMENT '教学态度评分0-100',
    content_score DECIMAL(5,2) COMMENT '课程内容评分',
    interaction_score DECIMAL(5,2) COMMENT '互动效果评分',
    overall_score DECIMAL(5,2) COMMENT '总体满意度',
    comment TEXT,
    create_time DATETIME DEFAULT NOW(),
    UNIQUE KEY uk_q_student (questionnaire_id, student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 综合评估得分（对每个对象、每个维度汇总）
CREATE TABLE edu_evaluation_score (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    target_type VARCHAR(20) NOT NULL COMMENT 'student/teacher/course/class',
    target_id BIGINT NOT NULL,
    dimension VARCHAR(30) NOT NULL COMMENT '评估维度',
    score DECIMAL(5,2) DEFAULT 0,
    semester VARCHAR(20),
    calc_time DATETIME DEFAULT NOW(),
    UNIQUE KEY uk_eval (target_type, target_id, dimension, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预警记录
CREATE TABLE edu_warning_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT 'user_id',
    warn_type VARCHAR(30) COMMENT 'grade/attendance/comprehensive',
    warn_level TINYINT COMMENT '1轻度 2中度 3重度',
    warn_desc VARCHAR(500),
    semester VARCHAR(20),
    status TINYINT DEFAULT 0 COMMENT '0未处理 1已处理',
    handler_id BIGINT COMMENT '处理人',
    handle_time DATETIME,
    handle_note VARCHAR(500),
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 改进建议
CREATE TABLE edu_improvement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    target_type VARCHAR(20) COMMENT 'teacher/course/student',
    target_id BIGINT,
    category VARCHAR(50) COMMENT '建议类别',
    content TEXT NOT NULL,
    status TINYINT DEFAULT 0 COMMENT '0待采纳 1已采纳 2已忽略',
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 初始化数据 =====

-- 班级
INSERT INTO edu_class (class_name, major, grade, student_count) VALUES
('计科2201', '计算机科学与技术', '2022', 35),
('计科2202', '计算机科学与技术', '2022', 33),
('软工2201', '软件工程', '2022', 36),
('数学2201', '数学与应用数学', '2022', 30),
('物理2201', '应用物理学', '2022', 28);

-- 用户：密码统一 123456 (BCrypt)
-- BCrypt of "123456": $2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i
INSERT INTO sys_user (username, password, real_name, role, phone, email) VALUES
('admin',   '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '系统管理员', 'admin', '13800000001', 'admin@edu.cn'),
('supervisor1', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '王督导', 'supervisor', '13800000002', 'sup1@edu.cn'),
('teacher1', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '李明', 'teacher', '13800001001', 't1@edu.cn'),
('teacher2', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '张红', 'teacher', '13800001002', 't2@edu.cn'),
('teacher3', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '陈军', 'teacher', '13800001003', 't3@edu.cn'),
('teacher4', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '刘芳', 'teacher', '13800001004', 't4@edu.cn'),
('teacher5', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '赵伟', 'teacher', '13800001005', 't5@edu.cn'),
('2022001', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '张三', 'student', '13900000001', 's1@edu.cn'),
('2022002', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '李四', 'student', '13900000002', 's2@edu.cn'),
('2022003', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '王五', 'student', '13900000003', 's3@edu.cn'),
('2022004', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '赵六', 'student', '13900000004', 's4@edu.cn'),
('2022005', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '钱七', 'student', '13900000005', 's5@edu.cn'),
('2022006', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '孙八', 'student', '13900000006', 's6@edu.cn'),
('2022007', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '周九', 'student', '13900000007', 's7@edu.cn'),
('2022008', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '吴十', 'student', '13900000008', 's8@edu.cn'),
('2022009', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '郑一', 'student', '13900000009', 's9@edu.cn'),
('2022010', '$2b$10$lWoLij9jpnH/N56O/Zqdk.VnG9cIHFvyi5ZPyqiSbDlq9dBM5Dc.i', '冯二', 'student', '13900000010', 's10@edu.cn');

-- 教师扩展
INSERT INTO edu_teacher (user_id, teacher_no, department, title) VALUES
(3, 'T20220001', '计算机学院', '副教授'),
(4, 'T20220002', '计算机学院', '讲师'),
(5, 'T20220003', '计算机学院', '教授'),
(6, 'T20220004', '数学学院', '副教授'),
(7, 'T20220005', '物理学院', '讲师');

-- 学生扩展
INSERT INTO edu_student (user_id, student_no, class_id, major, grade) VALUES
(8,  '2022001', 1, '计算机科学与技术', '2022'),
(9,  '2022002', 1, '计算机科学与技术', '2022'),
(10, '2022003', 1, '计算机科学与技术', '2022'),
(11, '2022004', 1, '计算机科学与技术', '2022'),
(12, '2022005', 1, '计算机科学与技术', '2022'),
(13, '2022006', 2, '计算机科学与技术', '2022'),
(14, '2022007', 2, '计算机科学与技术', '2022'),
(15, '2022008', 3, '软件工程', '2022'),
(16, '2022009', 3, '软件工程', '2022'),
(17, '2022010', 3, '软件工程', '2022');

-- 课程
INSERT INTO edu_course (course_name, course_code, teacher_id, credit, semester, category) VALUES
('数据结构与算法', 'CS3001', 3, 3.0, '2025-2026-2', '必修'),
('数据库原理', 'CS3002', 4, 3.0, '2025-2026-2', '必修'),
('操作系统', 'CS3003', 5, 3.0, '2025-2026-2', '必修'),
('计算机网络', 'CS3004', 3, 2.0, '2025-2026-2', '必修'),
('机器学习基础', 'CS4001', 4, 2.0, '2025-2026-2', '选修'),
('高等数学', 'MA1001', 6, 4.0, '2025-2026-2', '必修'),
('大学物理', 'PH1001', 7, 3.0, '2025-2026-2', '必修');

-- 课程-班级关联
INSERT INTO edu_course_class (course_id, class_id) VALUES
(1,1),(1,2),(2,1),(2,2),(3,1),(4,1),(4,2),(5,1),(5,3),(6,1),(6,2),(6,3),(6,4),(7,1),(7,4);

-- 成绩（为10名学生生成7门课成绩）
INSERT INTO edu_grade (student_id, course_id, semester, usual_score, exam_score, total_score, grade_level) VALUES
(8, 1,'2025-2026-2',85,82,83,'B'),(8, 2,'2025-2026-2',90,88,89,'A'),(8, 3,'2025-2026-2',78,75,76,'C'),(8, 6,'2025-2026-2',92,90,91,'A'),
(9, 1,'2025-2026-2',72,68,70,'C'),(9, 2,'2025-2026-2',65,60,62,'D'),(9, 3,'2025-2026-2',88,85,86,'B'),(9, 6,'2025-2026-2',55,48,51,'F'),
(10,1,'2025-2026-2',95,93,94,'A'),(10,2,'2025-2026-2',88,90,89,'A'),(10,3,'2025-2026-2',82,80,81,'B'),(10,6,'2025-2026-2',88,85,86,'B'),
(11,1,'2025-2026-2',60,58,59,'F'),(11,2,'2025-2026-2',75,72,73,'C'),(11,3,'2025-2026-2',70,65,67,'D'),(11,6,'2025-2026-2',78,75,76,'C'),
(12,1,'2025-2026-2',88,86,87,'B'),(12,2,'2025-2026-2',92,94,93,'A'),(12,3,'2025-2026-2',85,83,84,'B'),(12,6,'2025-2026-2',90,88,89,'A'),
(13,1,'2025-2026-2',70,66,68,'D'),(13,2,'2025-2026-2',80,78,79,'C'),(13,4,'2025-2026-2',75,72,73,'C'),
(14,1,'2025-2026-2',82,79,80,'B'),(14,2,'2025-2026-2',85,82,83,'B'),(14,4,'2025-2026-2',78,76,77,'C'),
(15,3,'2025-2026-2',90,88,89,'A'),(15,5,'2025-2026-2',85,82,83,'B'),(15,6,'2025-2026-2',82,80,81,'B'),
(16,3,'2025-2026-2',65,60,62,'D'),(16,5,'2025-2026-2',70,68,69,'D'),(16,6,'2025-2026-2',58,52,55,'F'),
(17,3,'2025-2026-2',88,86,87,'B'),(17,5,'2025-2026-2',92,90,91,'A'),(17,6,'2025-2026-2',85,83,84,'B');

-- 考勤记录（近10次课，每个学生）
INSERT INTO edu_attendance (student_id, course_id, attend_date, status, semester) VALUES
(8,1,'2026-03-03',1,'2025-2026-2'),(8,1,'2026-03-10',1,'2025-2026-2'),(8,1,'2026-03-17',1,'2025-2026-2'),(8,1,'2026-03-24',1,'2025-2026-2'),(8,1,'2026-03-31',1,'2025-2026-2'),
(8,1,'2026-04-07',1,'2025-2026-2'),(8,1,'2026-04-14',1,'2025-2026-2'),(8,1,'2026-04-21',1,'2025-2026-2'),(8,1,'2026-04-28',1,'2025-2026-2'),(8,1,'2026-05-06',1,'2025-2026-2'),
(9,1,'2026-03-03',1,'2025-2026-2'),(9,1,'2026-03-10',0,'2025-2026-2'),(9,1,'2026-03-17',1,'2025-2026-2'),(9,1,'2026-03-24',0,'2025-2026-2'),(9,1,'2026-03-31',1,'2025-2026-2'),
(9,1,'2026-04-07',0,'2025-2026-2'),(9,1,'2026-04-14',1,'2025-2026-2'),(9,1,'2026-04-21',3,'2025-2026-2'),(9,1,'2026-04-28',0,'2025-2026-2'),(9,1,'2026-05-06',1,'2025-2026-2'),
(10,1,'2026-03-03',1,'2025-2026-2'),(10,1,'2026-03-10',1,'2025-2026-2'),(10,1,'2026-03-17',1,'2025-2026-2'),(10,1,'2026-03-24',1,'2025-2026-2'),(10,1,'2026-03-31',1,'2025-2026-2'),
(10,1,'2026-04-07',1,'2025-2026-2'),(10,1,'2026-04-14',1,'2025-2026-2'),(10,1,'2026-04-21',1,'2025-2026-2'),(10,1,'2026-04-28',1,'2025-2026-2'),(10,1,'2026-05-06',1,'2025-2026-2'),
(11,1,'2026-03-03',0,'2025-2026-2'),(11,1,'2026-03-10',0,'2025-2026-2'),(11,1,'2026-03-17',1,'2025-2026-2'),(11,1,'2026-03-24',0,'2025-2026-2'),(11,1,'2026-03-31',0,'2025-2026-2'),
(11,1,'2026-04-07',1,'2025-2026-2'),(11,1,'2026-04-14',0,'2025-2026-2'),(11,1,'2026-04-21',0,'2025-2026-2'),(11,1,'2026-04-28',1,'2025-2026-2'),(11,1,'2026-05-06',0,'2025-2026-2'),
(12,1,'2026-03-03',1,'2025-2026-2'),(12,1,'2026-03-10',1,'2025-2026-2'),(12,1,'2026-03-17',1,'2025-2026-2'),(12,1,'2026-03-24',1,'2025-2026-2'),(12,1,'2026-03-31',2,'2025-2026-2'),
(12,1,'2026-04-07',1,'2025-2026-2'),(12,1,'2026-04-14',1,'2025-2026-2'),(12,1,'2026-04-21',1,'2025-2026-2'),(12,1,'2026-04-28',1,'2025-2026-2'),(12,1,'2026-05-06',1,'2025-2026-2');

-- 评教问卷
INSERT INTO edu_questionnaire (title, course_id, semester, status) VALUES
('2025-2026-2学期 数据结构与算法 期中教学质量评价', 1, '2025-2026-2', 1),
('2025-2026-2学期 数据库原理 期中教学质量评价', 2, '2025-2026-2', 1),
('2025-2026-2学期 操作系统 期中教学质量评价', 3, '2025-2026-2', 1);

-- 问卷答案
INSERT INTO edu_questionnaire_answer (questionnaire_id, student_id, teaching_score, content_score, interaction_score, overall_score, comment) VALUES
(1, 8, 90, 88, 85, 88, '课程内容丰富，讲解清晰'),
(1, 9, 75, 70, 72, 72, '部分内容较难，希望多些例题'),
(1, 10, 95, 92, 90, 92, '老师讲解非常好，受益匪浅'),
(1, 11, 80, 78, 75, 78, '整体不错'),
(1, 12, 92, 90, 88, 90, '很好，期待下学期继续'),
(2, 8, 88, 85, 82, 85, '数据库课程非常实用'),
(2, 9, 70, 68, 65, 68, '希望多一些上机实践'),
(2, 10, 93, 91, 89, 91, '课程安排合理'),
(3, 10, 90, 88, 86, 88, '操作系统概念讲得很透彻'),
(3, 15, 85, 83, 80, 83, '理论与实践结合较好');

-- 综合评估分（系统计算结果）
INSERT INTO edu_evaluation_score (target_type, target_id, dimension, score, semester) VALUES
-- 学生综合评估（5维度：学业成绩/出勤情况/参与度/作业质量/学习态度）
('student', 8,  '学业成绩', 87.3,  '2025-2026-2'),
('student', 8,  '出勤情况', 100.0, '2025-2026-2'),
('student', 8,  '参与度',   92.0,  '2025-2026-2'),
('student', 8,  '作业质量', 88.0,  '2025-2026-2'),
('student', 8,  '学习态度', 95.0,  '2025-2026-2'),
('student', 8,  '综合评分', 91.6,  '2025-2026-2'),
('student', 9,  '学业成绩', 67.3,  '2025-2026-2'),
('student', 9,  '出勤情况', 60.0,  '2025-2026-2'),
('student', 9,  '参与度',   55.0,  '2025-2026-2'),
('student', 9,  '作业质量', 65.0,  '2025-2026-2'),
('student', 9,  '学习态度', 60.0,  '2025-2026-2'),
('student', 9,  '综合评分', 64.8,  '2025-2026-2'),
('student', 10, '学业成绩', 87.5,  '2025-2026-2'),
('student', 10, '出勤情况', 100.0, '2025-2026-2'),
('student', 10, '参与度',   90.0,  '2025-2026-2'),
('student', 10, '作业质量', 92.0,  '2025-2026-2'),
('student', 10, '学习态度', 93.0,  '2025-2026-2'),
('student', 10, '综合评分', 92.3,  '2025-2026-2'),
('student', 11, '学业成绩', 68.8,  '2025-2026-2'),
('student', 11, '出勤情况', 40.0,  '2025-2026-2'),
('student', 11, '参与度',   45.0,  '2025-2026-2'),
('student', 11, '作业质量', 60.0,  '2025-2026-2'),
('student', 11, '学习态度', 50.0,  '2025-2026-2'),
('student', 11, '综合评分', 57.7,  '2025-2026-2'),
('student', 12, '学业成绩', 88.3,  '2025-2026-2'),
('student', 12, '出勤情况', 90.0,  '2025-2026-2'),
('student', 12, '参与度',   85.0,  '2025-2026-2'),
('student', 12, '作业质量', 88.0,  '2025-2026-2'),
('student', 12, '学习态度', 90.0,  '2025-2026-2'),
('student', 12, '综合评分', 88.9,  '2025-2026-2'),
-- 教师综合评估（5维度：教学质量/学生满意度/教学方法/课堂管理/教学内容）
('teacher', 3, '教学质量',   87.2, '2025-2026-2'),
('teacher', 3, '学生满意度', 84.0, '2025-2026-2'),
('teacher', 3, '教学方法',   85.0, '2025-2026-2'),
('teacher', 3, '课堂管理',   88.0, '2025-2026-2'),
('teacher', 3, '教学内容',   86.0, '2025-2026-2'),
('teacher', 3, '综合评分',   85.6, '2025-2026-2'),
('teacher', 4, '教学质量',   76.4, '2025-2026-2'),
('teacher', 4, '学生满意度', 76.4, '2025-2026-2'),
('teacher', 4, '教学方法',   72.0, '2025-2026-2'),
('teacher', 4, '课堂管理',   78.0, '2025-2026-2'),
('teacher', 4, '教学内容',   75.0, '2025-2026-2'),
('teacher', 4, '综合评分',   76.4, '2025-2026-2'),
('teacher', 5, '教学质量',   82.3, '2025-2026-2'),
('teacher', 5, '学生满意度', 85.3, '2025-2026-2'),
('teacher', 5, '教学方法',   84.0, '2025-2026-2'),
('teacher', 5, '课堂管理',   86.0, '2025-2026-2'),
('teacher', 5, '教学内容',   85.0, '2025-2026-2'),
('teacher', 5, '综合评分',   83.8, '2025-2026-2'),
-- 课程综合评估（5维度：学生成绩/满意度/教学效果/内容难度/实践性）
('course', 1, '学生成绩', 80.0, '2025-2026-2'),
('course', 1, '满意度',   84.0, '2025-2026-2'),
('course', 1, '教学效果', 83.0, '2025-2026-2'),
('course', 1, '内容难度', 75.0, '2025-2026-2'),
('course', 1, '实践性',   78.0, '2025-2026-2'),
('course', 1, '综合评分', 82.0, '2025-2026-2'),
('course', 2, '学生成绩', 76.5, '2025-2026-2'),
('course', 2, '满意度',   76.5, '2025-2026-2'),
('course', 2, '教学效果', 76.0, '2025-2026-2'),
('course', 2, '内容难度', 72.0, '2025-2026-2'),
('course', 2, '实践性',   80.0, '2025-2026-2'),
('course', 2, '综合评分', 76.5, '2025-2026-2'),
('course', 3, '学生成绩', 78.5, '2025-2026-2'),
('course', 3, '满意度',   85.5, '2025-2026-2'),
('course', 3, '教学效果', 84.0, '2025-2026-2'),
('course', 3, '内容难度', 70.0, '2025-2026-2'),
('course', 3, '实践性',   75.0, '2025-2026-2'),
('course', 3, '综合评分', 82.0, '2025-2026-2');

-- 预警记录
INSERT INTO edu_warning_record (student_id, warn_type, warn_level, warn_desc, semester, status) VALUES
(9,  'attendance', 2, '出勤率仅60%，低于预警线70%，存在学业风险', '2025-2026-2', 0),
(9,  'grade',      2, '高等数学综合成绩51分，不及格，有补考风险', '2025-2026-2', 0),
(11, 'attendance', 3, '出勤率仅40%，严重偏低，请及时干预', '2025-2026-2', 0),
(11, 'grade',      3, '数据结构综合成绩59分，濒临不及格', '2025-2026-2', 0),
(11, 'comprehensive', 3, '综合评分57.7，处于重度预警区间，需立即关注', '2025-2026-2', 0),
(16, 'grade',      2, '高等数学成绩55分，不及格', '2025-2026-2', 0);

-- 改进建议
INSERT INTO edu_improvement (target_type, target_id, category, content) VALUES
('teacher', 4, '教学方法', '建议在数据库原理课程中增加更多上机实践环节，提升学生动手能力'),
('teacher', 4, '师生互动', '课堂互动频率较低，建议引入提问、小组讨论等方式活跃课堂氛围'),
('course',  2, '课程内容', '建议数据库原理课程增加NoSQL数据库相关内容，贴近当前技术趋势'),
('student', 9, '学习辅导', '建议联系辅导员对学号2022002同学进行学习辅导，重点关注出勤和高数成绩'),
('student', 11,'学习辅导', '学号2022004同学出勤率严重不足，建议家校联动，紧急干预');
