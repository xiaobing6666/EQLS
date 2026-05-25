-- patch_20260516.sql: Apply modifications from 修改意见_20260516

-- 1. Add creator_id and creator_role to edu_improvement
ALTER TABLE edu_improvement
  ADD COLUMN IF NOT EXISTS creator_id BIGINT NULL COMMENT '创建人user_id' AFTER id,
  ADD COLUMN IF NOT EXISTS creator_role VARCHAR(20) NULL COMMENT 'admin/teacher/student/supervisor' AFTER creator_id;

-- 2. Ensure edu_questionnaire exists for all active courses (auto-created on demand, but seed the first 3)
INSERT IGNORE INTO edu_questionnaire (title, course_id, semester, status) VALUES
('2025-2026-2学期 软件工程 期中教学质量评价',    4, '2025-2026-2', 1),
('2025-2026-2学期 计算机网络 期中教学质量评价',  5, '2025-2026-2', 1),
('2025-2026-2学期 离散数学 期中教学质量评价',    6, '2025-2026-2', 1),
('2025-2026-2学期 Java程序设计 期中教学质量评价',7, '2025-2026-2', 1);

-- 3. Re-trigger evaluation computation for all existing grade/attendance data
-- (handled by backend EvaluationCompute.computeAll() call at startup or via admin dashboard button)
