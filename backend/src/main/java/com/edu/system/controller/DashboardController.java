package com.edu.system.controller;

import com.edu.system.mapper.*;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private EduGradeMapper gradeMapper;
    @Autowired private EduWarningMapper warningMapper;
    @Autowired private EduEvaluationMapper evaluationMapper;
    @Autowired private EduStudentMapper studentMapper;
    @Autowired private EduTeacherMapper teacherMapper;
    @Autowired private EduCourseMapper courseMapper;
    @Autowired private EduAttendanceMapper attendanceMapper;
    @Autowired private SysConfigService configService;

    @GetMapping("/overview")
    public R<?> overview() {
        String semester = configService.getCurrentSemester();
        Map<String, Object> data = new HashMap<>();
        data.put("studentCount", studentMapper.selectStudentList().size());
        data.put("teacherCount", teacherMapper.selectTeacherList().size());
        data.put("courseCount", courseMapper.selectCourseList().size());
        data.put("warnStats", warningMapper.selectWarningStats());
        data.put("gradeStats", gradeMapper.selectOverallStats(semester));
        data.put("courseRanking", gradeMapper.selectCourseAvgRanking());
        data.put("studentRanking", evaluationMapper.selectStudentRanking(semester));
        return R.ok(data);
    }

    @GetMapping("/teacher/{teacherId}")
    public R<?> teacherDashboard(@PathVariable Long teacherId) {
        String semester = configService.getCurrentSemester();
        Map<String, Object> data = new HashMap<>();
        data.put("courses", courseMapper.selectByTeacher(teacherId));
        data.put("courseStats", gradeMapper.selectCourseStatsByTeacher(teacherId));
        data.put("evalScores", evaluationMapper.selectByTarget("teacher", teacherId, semester));
        return R.ok(data);
    }

    @GetMapping("/student/{studentId}")
    public R<?> studentDashboard(@PathVariable Long studentId) {
        String semester = configService.getCurrentSemester();
        Map<String, Object> data = new HashMap<>();
        data.put("grades", gradeMapper.selectByStudent(studentId));
        data.put("evalScores", evaluationMapper.selectByTarget("student", studentId, semester));
        data.put("warnings", warningMapper.selectByStudent(studentId));
        data.put("attendance", attendanceMapper.selectStudentOverallAttendance(studentId, semester));
        data.put("recentAttendance", attendanceMapper.selectStudentRecentAttendance(studentId));
        return R.ok(data);
    }

    @GetMapping("/supervisor")
    public R<?> supervisorDashboard() {
        String semester = configService.getCurrentSemester();
        Map<String, Object> data = new HashMap<>();
        data.put("studentCount", studentMapper.selectStudentList().size());
        data.put("teacherCount", teacherMapper.selectTeacherList().size());
        data.put("warnStats", warningMapper.selectWarningStats());
        data.put("allWarnings", warningMapper.selectAllWithInfo());
        data.put("teacherScores", evaluationMapper.selectTeacherScores(semester));
        data.put("courseScores", evaluationMapper.selectCourseScores(semester));
        data.put("gradeStats", gradeMapper.selectOverallStats(semester));
        data.put("courseRanking", gradeMapper.selectCourseAvgRanking());
        return R.ok(data);
    }
}
