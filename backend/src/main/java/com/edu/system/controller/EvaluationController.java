package com.edu.system.controller;

import com.edu.system.mapper.EduEvaluationMapper;
import com.edu.system.service.EvaluationCompute;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired private EduEvaluationMapper evaluationMapper;
    @Autowired private EvaluationCompute evaluationCompute;
    @Autowired private SysConfigService configService;

    @GetMapping("/students")
    public R<?> studentRanking(@RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        List<Map<String, Object>> ranking = evaluationMapper.selectStudentRanking(semester);
        Map<String, Object> avgMap = evaluationMapper.selectStudentAvgScore(semester);
        Map<String, Object> result = new HashMap<>();
        result.put("ranking", ranking);
        result.put("avgScore", avgMap);
        return R.ok(result);
    }

    @GetMapping("/teachers")
    public R<?> teacherScores(@RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        return R.ok(evaluationMapper.selectTeacherScores(semester));
    }

    @GetMapping("/courses")
    public R<?> courseScores(@RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        return R.ok(evaluationMapper.selectCourseScores(semester));
    }

    @GetMapping("/student/{studentId}")
    public R<?> studentDetail(@PathVariable Long studentId,
                              @RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        return R.ok(evaluationMapper.selectByTarget("student", studentId, semester));
    }

    @GetMapping("/teacher/{teacherId}")
    public R<?> teacherDetail(@PathVariable Long teacherId,
                              @RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        return R.ok(evaluationMapper.selectByTarget("teacher", teacherId, semester));
    }

    @GetMapping("/course/{courseId}")
    public R<?> courseDetail(@PathVariable Long courseId,
                             @RequestParam(required = false) String semester) {
        if (semester == null || semester.isEmpty()) semester = configService.getCurrentSemester();
        return R.ok(evaluationMapper.selectByTarget("course", courseId, semester));
    }

    @PostMapping("/compute/student/{id}")
    public R<?> computeStudent(@PathVariable Long id) {
        evaluationCompute.computeStudent(id);
        return R.ok("已重算");
    }

    @PostMapping("/compute/teacher/{id}")
    public R<?> computeTeacher(@PathVariable Long id) {
        evaluationCompute.computeTeacher(id);
        return R.ok("已重算");
    }

    @PostMapping("/compute/course/{id}")
    public R<?> computeCourse(@PathVariable Long id) {
        evaluationCompute.computeCourse(id);
        return R.ok("已重算");
    }

    @PostMapping("/compute/all")
    public R<?> computeAll() {
        evaluationCompute.computeAll();
        return R.ok("已重算全部");
    }
}
