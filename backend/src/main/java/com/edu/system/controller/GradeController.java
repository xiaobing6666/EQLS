package com.edu.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.EduCourse;
import com.edu.system.entity.EduGrade;
import com.edu.system.entity.EduWarningRecord;
import com.edu.system.mapper.EduCourseMapper;
import com.edu.system.mapper.EduGradeMapper;
import com.edu.system.mapper.EduWarningMapper;
import com.edu.system.service.EvaluationCompute;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    @Autowired private EduGradeMapper gradeMapper;
    @Autowired private EduWarningMapper warningMapper;
    @Autowired private EduCourseMapper courseMapper;
    @Autowired private EvaluationCompute evaluationCompute;
    @Autowired private SysConfigService configService;

    @GetMapping("/student/{studentId}")
    public R<?> byStudent(@PathVariable Long studentId) {
        return R.ok(gradeMapper.selectByStudent(studentId));
    }

    @GetMapping("/course/{courseId}")
    public R<?> byCourse(@PathVariable Long courseId) {
        return R.ok(gradeMapper.selectByCourse(courseId));
    }

    @GetMapping("/course/{courseId}/stats")
    public R<?> courseStats(@PathVariable Long courseId) {
        return R.ok(gradeMapper.selectStatsByCourse(courseId, configService.getCurrentSemester()));
    }

    @PostMapping
    public R<?> add(@RequestBody EduGrade grade) {
        applyScore(grade);
        gradeMapper.insert(grade);
        afterGradeSave(grade);
        return R.ok(grade);
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody EduGrade grade) {
        grade.setId(id);
        applyScore(grade);
        gradeMapper.updateById(grade);
        afterGradeSave(grade);
        return R.ok();
    }

    @GetMapping("/ranking")
    public R<?> ranking() {
        return R.ok(gradeMapper.selectCourseAvgRanking());
    }

    private void applyScore(EduGrade grade) {
        if (grade.getUsualScore() == null) grade.setUsualScore(BigDecimal.ZERO);
        if (grade.getExamScore() == null) grade.setExamScore(BigDecimal.ZERO);
        BigDecimal total = grade.getUsualScore().multiply(new BigDecimal("0.4"))
                .add(grade.getExamScore().multiply(new BigDecimal("0.6")));
        grade.setTotalScore(total.setScale(2, RoundingMode.HALF_UP));
        double score = total.doubleValue();
        grade.setGradeLevel(score >= 90 ? "A" : score >= 80 ? "B" : score >= 70 ? "C" : score >= 60 ? "D" : "F");
    }

    private void afterGradeSave(EduGrade grade) {
        double score = grade.getTotalScore().doubleValue();
        Long studentId = grade.getStudentId();
        Long courseId = grade.getCourseId();
        EduCourse course = courseMapper.selectById(courseId);
        String courseName = course != null ? course.getCourseName() : ("课程" + courseId);

        int[] thresholds = configService.getWarningThresholds("warning_threshold_grade");
        int severe = thresholds.length > 0 ? thresholds[0] : 45;
        int moderate = thresholds.length > 1 ? thresholds[1] : 60;

        // 精确匹配：用 grade.id 作为 refId
        LambdaQueryWrapper<EduWarningRecord> existQw = new LambdaQueryWrapper<>();
        existQw.eq(EduWarningRecord::getStudentId, studentId)
               .eq(EduWarningRecord::getWarnType, "grade")
               .eq(EduWarningRecord::getStatus, 0)
               .eq(EduWarningRecord::getRefId, grade.getId());
        EduWarningRecord existing = warningMapper.selectOne(existQw);

        if (score > 0 && score < moderate) {
            String desc = String.format("%s 综合成绩 %.1f 分，不及格，存在挂科风险", courseName, score);
            int level = score < severe ? 3 : 2;
            if (existing != null) {
                existing.setWarnLevel(level);
                existing.setWarnDesc(desc);
                warningMapper.updateById(existing);
            } else {
                EduWarningRecord w = new EduWarningRecord();
                w.setStudentId(studentId);
                w.setWarnType("grade");
                w.setWarnLevel(level);
                w.setWarnDesc(desc);
                w.setSemester(grade.getSemester());
                w.setRefId(grade.getId());
                w.setStatus(0);
                warningMapper.insert(w);
            }
        } else if (score >= moderate && existing != null) {
            existing.setStatus(1);
            existing.setHandleNote("成绩已改善，系统自动消除");
            existing.setHandleTime(java.time.LocalDateTime.now());
            warningMapper.updateById(existing);
        }

        // 触发评估重算
        try {
            evaluationCompute.computeStudent(studentId);
            evaluationCompute.computeCourse(courseId);
            if (course != null && course.getTeacherId() != null) {
                evaluationCompute.computeTeacher(course.getTeacherId());
            }
        } catch (Exception ignored) {}
    }
}
