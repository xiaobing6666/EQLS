package com.edu.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.EduAttendance;
import com.edu.system.entity.EduWarningRecord;
import com.edu.system.mapper.EduAttendanceMapper;
import com.edu.system.mapper.EduCourseMapper;
import com.edu.system.mapper.EduWarningMapper;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired private EduAttendanceMapper attendanceMapper;
    @Autowired private EduWarningMapper warningMapper;
    @Autowired private EduCourseMapper courseMapper;
    @Autowired private SysConfigService configService;

    @GetMapping("/student/{studentId}")
    public R<?> byStudent(@PathVariable Long studentId) {
        String semester = configService.getCurrentSemester();
        Map<String, Object> overall = attendanceMapper.selectStudentOverallAttendance(studentId, semester);
        List<Map<String, Object>> recent = attendanceMapper.selectStudentRecentAttendance(studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("overall", overall);
        result.put("recent", recent);
        return R.ok(result);
    }

    @GetMapping("/course/{courseId}")
    public R<?> byCourse(@PathVariable Long courseId) {
        return R.ok(attendanceMapper.selectCourseEnrolledStudents(courseId));
    }

    @PostMapping
    public R<?> add(@RequestBody EduAttendance attendance) {
        attendanceMapper.insert(attendance);
        afterAttendanceSave(attendance);
        return R.ok();
    }

    private void afterAttendanceSave(EduAttendance attendance) {
        Long studentId = attendance.getStudentId();
        Long courseId = attendance.getCourseId();
        String semester = configService.getCurrentSemester();
        int[] thresholds = configService.getWarningThresholds("warning_threshold_attendance");
        int severe = thresholds.length > 0 ? thresholds[0] : 50;
        int moderate = thresholds.length > 1 ? thresholds[1] : 60;
        int mild = thresholds.length > 2 ? thresholds[2] : 70;

        try {
            Map<String, Object> stats = attendanceMapper.selectStudentCourseAttendanceRate(studentId, courseId);
            if (stats == null) return;
            Number totalNum = (Number) stats.get("total");
            Number rateNum = (Number) stats.get("rate");
            if (totalNum == null || totalNum.intValue() < 3) return;
            double rate = rateNum != null ? rateNum.doubleValue() : 100.0;

            String courseName = courseMapper.selectById(courseId) != null
                    ? courseMapper.selectById(courseId).getCourseName() : ("课程" + courseId);

            // 精确匹配：用 studentId + warnType + status + courseId 作为 refId
            LambdaQueryWrapper<EduWarningRecord> qw = new LambdaQueryWrapper<>();
            qw.eq(EduWarningRecord::getStudentId, studentId)
              .eq(EduWarningRecord::getWarnType, "attendance")
              .eq(EduWarningRecord::getStatus, 0)
              .eq(EduWarningRecord::getRefId, courseId);
            EduWarningRecord existing = warningMapper.selectOne(qw);

            if (rate < mild) {
                int level = rate < severe ? 3 : rate < moderate ? 2 : 1;
                String desc = String.format("%s 出勤率 %.1f%%，出勤不足，请注意", courseName, rate);
                if (existing != null) {
                    existing.setWarnLevel(level);
                    existing.setWarnDesc(desc);
                    warningMapper.updateById(existing);
                } else {
                    EduWarningRecord w = new EduWarningRecord();
                    w.setStudentId(studentId);
                    w.setWarnType("attendance");
                    w.setWarnLevel(level);
                    w.setWarnDesc(desc);
                    w.setSemester(semester);
                    w.setRefId(courseId);
                    w.setStatus(0);
                    warningMapper.insert(w);
                }
            } else if (rate >= mild && existing != null) {
                existing.setStatus(1);
                existing.setHandleNote("出勤率已改善，系统自动消除");
                existing.setHandleTime(java.time.LocalDateTime.now());
                warningMapper.updateById(existing);
            }
        } catch (Exception ignored) {}
    }
}
