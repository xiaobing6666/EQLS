package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.EduEvaluationScore;
import com.edu.system.entity.EduWarningRecord;
import com.edu.system.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class EvaluationCompute {

    @Autowired private EduEvaluationMapper evaluationMapper;
    @Autowired private EduGradeMapper gradeMapper;
    @Autowired private EduAttendanceMapper attendanceMapper;
    @Autowired private EduCourseMapper courseMapper;
    @Autowired private EduStudentMapper studentMapper;
    @Autowired private EduTeacherMapper teacherMapper;
    @Autowired private EduWarningMapper warningMapper;
    @Autowired private QuestionnaireMapper qMapper;
    @Autowired private SysConfigService configService;

    // ==================== 学生评估（3维度：学业、出勤、作业）====================

    @Transactional
    public void computeStudent(Long studentId) {
        String semester = configService.getCurrentSemester();
        double[] weights = configService.getWeights("evaluation_weights_student");
        double wAcademic = weights.length > 0 ? weights[0] : 0.55;
        double wAttendance = weights.length > 1 ? weights[1] : 0.30;
        double wHomework = weights.length > 2 ? weights[2] : 0.15;

        // 学业成绩
        Map<String, Object> gradeAvg = gradeMapper.selectStudentAvg(studentId, semester);
        Double academic = gradeAvg != null && gradeAvg.get("avg_score") != null
                ? ((Number) gradeAvg.get("avg_score")).doubleValue() : null;

        // 出勤情况（按学期过滤）
        Map<String, Object> attMap = attendanceMapper.selectStudentOverallAttendance(studentId, semester);
        Double attendance = attMap != null && attMap.get("rate") != null
                ? ((Number) attMap.get("rate")).doubleValue() : null;

        // 作业质量
        Double homework = gradeAvg != null && gradeAvg.get("avg_usual") != null
                ? ((Number) gradeAvg.get("avg_usual")).doubleValue() : null;

        // 存储各维度分数（null 的维度不写入）
        if (academic != null) upsertScore("student", studentId, "学业成绩", academic, semester);
        if (attendance != null) upsertScore("student", studentId, "出勤情况", attendance, semester);
        if (homework != null) upsertScore("student", studentId, "作业质量", homework, semester);

        // 综合评分：标记排除 + 权重按比例重分配
        Double overall = computeWeightedOverall(
                new double[]{wAcademic, wAttendance, wHomework},
                new Double[]{academic, attendance, homework}
        );

        if (overall != null) {
            upsertScore("student", studentId, "综合评分", overall, semester);
            triggerComprehensiveWarning(studentId, overall, semester);
        }
    }

    // ==================== 教师评估（5维度，AHP加权）====================

    @Transactional
    public void computeTeacher(Long teacherId) {
        String semester = configService.getCurrentSemester();
        double[] weights = configService.getWeights("evaluation_weights_teacher");
        double wTQ = weights.length > 0 ? weights[0] : 0.35;
        double wSA = weights.length > 1 ? weights[1] : 0.20;
        double wME = weights.length > 2 ? weights[2] : 0.20;
        double wCO = weights.length > 3 ? weights[3] : 0.15;
        double wCM = weights.length > 4 ? weights[4] : 0.10;

        // 教学质量
        Map<String, Object> gradeAvg = gradeMapper.selectTeacherCoursesAvg(teacherId, semester);
        Double teachingQuality = gradeAvg != null && gradeAvg.get("avg_score") != null
                ? ((Number) gradeAvg.get("avg_score")).doubleValue() : null;

        // 来自问卷
        Map<String, Object> qa = qMapper.avgForTeacher(teacherId, semester);
        Double satisfaction = qa != null && qa.get("overall") != null
                ? ((Number) qa.get("overall")).doubleValue() : null;
        Double method = qa != null && qa.get("interaction") != null
                ? ((Number) qa.get("interaction")).doubleValue() : null;
        Double content = qa != null && qa.get("content") != null
                ? ((Number) qa.get("content")).doubleValue() : null;
        Double teaching = qa != null && qa.get("teaching") != null
                ? ((Number) qa.get("teaching")).doubleValue() : null;

        // 课堂管理（按学期过滤）
        Map<String, Object> attMap = attendanceMapper.selectTeacherCoursesAttendance(teacherId, semester);
        Double classManagement = attMap != null && attMap.get("rate") != null
                ? ((Number) attMap.get("rate")).doubleValue() : null;

        // 教学内容：优先用 teaching，否则用 content
        Double contentDim = teaching != null && teaching > 0 ? teaching : content;

        // 存储各维度
        if (teachingQuality != null) upsertScore("teacher", teacherId, "教学质量", teachingQuality, semester);
        if (satisfaction != null) upsertScore("teacher", teacherId, "学生满意度", satisfaction, semester);
        if (method != null) upsertScore("teacher", teacherId, "教学方法", method, semester);
        if (classManagement != null) upsertScore("teacher", teacherId, "课堂管理", classManagement, semester);
        if (contentDim != null) upsertScore("teacher", teacherId, "教学内容", contentDim, semester);

        // 综合评分
        Double overall = computeWeightedOverall(
                new double[]{wTQ, wSA, wME, wCO, wCM},
                new Double[]{teachingQuality, satisfaction, method, contentDim, classManagement}
        );

        if (overall != null) {
            upsertScore("teacher", teacherId, "综合评分", overall, semester);
        }
    }

    // ==================== 课程评估（5维度，AHP加权）====================

    @Transactional
    public void computeCourse(Long courseId) {
        String semester = configService.getCurrentSemester();
        double[] weights = configService.getWeights("evaluation_weights_course");
        double wSG = weights.length > 0 ? weights[0] : 0.35;
        double wSA = weights.length > 1 ? weights[1] : 0.25;
        double wTE = weights.length > 2 ? weights[2] : 0.20;
        double wDI = weights.length > 3 ? weights[3] : 0.10;
        double wPR = weights.length > 4 ? weights[4] : 0.10;

        // 学生成绩（按学期过滤）
        Map<String, Object> stats = gradeMapper.selectStatsByCourse(courseId, semester);
        Double studentGrade = stats != null && stats.get("avg_score") != null
                ? ((Number) stats.get("avg_score")).doubleValue() : null;

        // 问卷维度
        Map<String, Object> qa = qMapper.avgForCourse(courseId, semester);
        Double satisfaction = qa != null && qa.get("overall") != null
                ? ((Number) qa.get("overall")).doubleValue() : null;
        Double teaching = qa != null && qa.get("teaching") != null
                ? ((Number) qa.get("teaching")).doubleValue() : null;
        Double contentScore = qa != null && qa.get("content") != null
                ? ((Number) qa.get("content")).doubleValue() : null;
        Double interaction = qa != null && qa.get("interaction") != null
                ? ((Number) qa.get("interaction")).doubleValue() : null;

        // 内容难度
        Double difficulty = contentScore != null
                ? 100 - Math.max(0, 100 - contentScore) * 0.5 : null;

        // 存储各维度
        if (studentGrade != null) upsertScore("course", courseId, "学生成绩", studentGrade, semester);
        if (satisfaction != null) upsertScore("course", courseId, "满意度", satisfaction, semester);
        if (teaching != null) upsertScore("course", courseId, "教学效果", teaching, semester);
        if (difficulty != null) upsertScore("course", courseId, "内容难度", difficulty, semester);
        if (interaction != null) upsertScore("course", courseId, "实践性", interaction, semester);

        // 综合评分
        Double overall = computeWeightedOverall(
                new double[]{wSG, wSA, wTE, wDI, wPR},
                new Double[]{studentGrade, satisfaction, teaching, difficulty, interaction}
        );

        if (overall != null) {
            upsertScore("course", courseId, "综合评分", overall, semester);
        }
    }

    // ==================== 批量计算 ====================

    @Transactional
    public void computeAll() {
        List<Map<String, Object>> students = studentMapper.selectStudentList();
        for (Map<String, Object> s : students) {
            Long uid = ((Number) s.get("id")).longValue();
            computeStudent(uid);
        }
        List<Map<String, Object>> teachers = teacherMapper.selectTeacherList();
        for (Map<String, Object> t : teachers) {
            Long uid = ((Number) t.get("id")).longValue();
            computeTeacher(uid);
        }
        List<Map<String, Object>> courses = courseMapper.selectCourseList();
        for (Map<String, Object> c : courses) {
            Long cid = ((Number) c.get("id")).longValue();
            computeCourse(cid);
        }
    }

    // ==================== 内部方法 ====================

    private void triggerComprehensiveWarning(Long studentId, double overall, String semester) {
        int[] thresholds = configService.getWarningThresholds("warning_threshold_comprehensive");
        int severe = thresholds.length > 0 ? thresholds[0] : 55;
        int moderate = thresholds.length > 1 ? thresholds[1] : 62;
        int mild = thresholds.length > 2 ? thresholds[2] : 70;

        LambdaQueryWrapper<EduWarningRecord> qw = new LambdaQueryWrapper<>();
        qw.eq(EduWarningRecord::getStudentId, studentId)
          .eq(EduWarningRecord::getWarnType, "comprehensive")
          .eq(EduWarningRecord::getStatus, 0);
        EduWarningRecord existing = warningMapper.selectOne(qw);

        if (overall < mild) {
            int level = overall < severe ? 3 : overall < moderate ? 2 : 1;
            String desc = String.format("综合评分 %.1f 分，综合表现偏低，请关注学习状态", overall);
            if (existing != null) {
                existing.setWarnLevel(level);
                existing.setWarnDesc(desc);
                warningMapper.updateById(existing);
            } else {
                EduWarningRecord w = new EduWarningRecord();
                w.setStudentId(studentId);
                w.setWarnType("comprehensive");
                w.setWarnLevel(level);
                w.setWarnDesc(desc);
                w.setSemester(semester);
                w.setStatus(0);
                warningMapper.insert(w);
            }
        } else if (overall >= mild && existing != null) {
            existing.setStatus(1);
            existing.setHandleNote("综合评分已改善，系统自动消除");
            existing.setHandleTime(LocalDateTime.now());
            warningMapper.updateById(existing);
        }
    }

    private void upsertScore(String type, Long id, String dimension, double score, String semester) {
        LambdaQueryWrapper<EduEvaluationScore> qw = new LambdaQueryWrapper<>();
        qw.eq(EduEvaluationScore::getTargetType, type)
          .eq(EduEvaluationScore::getTargetId, id)
          .eq(EduEvaluationScore::getDimension, dimension)
          .eq(EduEvaluationScore::getSemester, semester);
        EduEvaluationScore existing = evaluationMapper.selectOne(qw);
        BigDecimal val = BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
        if (existing != null) {
            existing.setScore(val);
            evaluationMapper.updateById(existing);
        } else {
            EduEvaluationScore s = new EduEvaluationScore();
            s.setTargetType(type);
            s.setTargetId(id);
            s.setDimension(dimension);
            s.setScore(val);
            s.setSemester(semester);
            evaluationMapper.insert(s);
        }
    }

    /**
     * 标记排除 + 权重按比例重分配
     * 有效维度按原权重占比重新归一化，缺失维度不参与计算
     */
    private Double computeWeightedOverall(double[] weights, Double[] values) {
        double totalWeight = 0;
        double weightedSum = 0;
        for (int i = 0; i < weights.length; i++) {
            if (values[i] != null) {
                weightedSum += weights[i] * values[i];
                totalWeight += weights[i];
            }
        }
        if (totalWeight <= 0) return null;
        return round1(weightedSum / totalWeight);
    }

    private double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
