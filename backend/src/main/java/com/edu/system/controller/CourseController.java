package com.edu.system.controller;

import com.edu.system.entity.EduCourse;
import com.edu.system.mapper.EduCourseMapper;
import com.edu.system.mapper.EduGradeMapper;
import com.edu.system.mapper.EduAttendanceMapper;
import com.edu.system.service.EvaluationCompute;
import com.edu.system.service.SysConfigService;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired private EduCourseMapper courseMapper;
    @Autowired private EduGradeMapper gradeMapper;
    @Autowired private EduAttendanceMapper attendanceMapper;
    @Autowired private EvaluationCompute evaluationCompute;
    @Autowired private SysConfigService configService;

    @GetMapping
    public R<?> list() {
        return R.ok(courseMapper.selectCourseList());
    }

    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        Map<String, Object> data = new HashMap<>();
        EduCourse course = courseMapper.selectById(id);
        data.put("course", course);
        data.put("gradeStats", gradeMapper.selectStatsByCourse(id, configService.getCurrentSemester()));
        data.put("grades", gradeMapper.selectByCourse(id));
        data.put("attendanceStats", attendanceMapper.selectCourseAttendanceStats(id));
        return R.ok(data);
    }

    @PostMapping
    public R<?> add(@RequestBody EduCourse course) {
        courseMapper.insert(course);
        try {
            evaluationCompute.computeCourse(course.getId());
            if (course.getTeacherId() != null) evaluationCompute.computeTeacher(course.getTeacherId());
        } catch (Exception ignored) {}
        return R.ok(course);
    }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody EduCourse course) {
        course.setId(id);
        courseMapper.updateById(course);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        courseMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/electives/{studentId}")
    public R<?> electives(@PathVariable Long studentId) {
        return R.ok(courseMapper.selectAvailableElectives(studentId));
    }

    @PostMapping("/enroll")
    public R<?> enroll(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        Long courseId = Long.valueOf(body.get("courseId").toString());
        String semester = (String) body.getOrDefault("semester", configService.getCurrentSemester());
        Integer existing = gradeMapper.countEnrollment(studentId, courseId, semester);
        if (existing != null && existing > 0) return R.fail("已选过该课程");
        gradeMapper.insertEnrollment(studentId, courseId, semester);
        try {
            evaluationCompute.computeStudent(studentId);
            evaluationCompute.computeCourse(courseId);
        } catch (Exception ignored) {}
        return R.ok("选课成功");
    }

    @GetMapping("/teacher/{teacherId}")
    public R<?> byTeacher(@PathVariable Long teacherId) {
        List<Map<String, Object>> courses = courseMapper.selectByTeacher(teacherId);
        return R.ok(courses);
    }

    @GetMapping("/student/{studentId}")
    public R<?> byStudent(@PathVariable Long studentId) {
        return R.ok(courseMapper.selectByStudent(studentId));
    }
}
