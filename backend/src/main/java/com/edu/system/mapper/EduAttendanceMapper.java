package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduAttendance;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduAttendanceMapper extends BaseMapper<EduAttendance> {

    @Select("SELECT COUNT(*) as total, " +
            "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as present, " +
            "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as absent, " +
            "SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as leave_count, " +
            "SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as late " +
            "FROM edu_attendance WHERE student_id = #{studentId} AND course_id = #{courseId}")
    Map<String, Object> selectStudentCourseAttendance(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Select("SELECT a.student_id, u.real_name as student_name, s.student_no, " +
            "COUNT(*) as total, " +
            "SUM(CASE WHEN a.status = 1 THEN 1 ELSE 0 END) as present, " +
            "SUM(CASE WHEN a.status = 0 THEN 1 ELSE 0 END) as absent, " +
            "SUM(CASE WHEN a.status = 2 THEN 1 ELSE 0 END) as leave_count, " +
            "SUM(CASE WHEN a.status = 3 THEN 1 ELSE 0 END) as late, " +
            "SUM(CASE WHEN a.status IN (1,2,3) THEN 1 ELSE 0 END) as attended, " +
            "ROUND(SUM(CASE WHEN a.status IN (1,2,3) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1) as rate " +
            "FROM edu_attendance a " +
            "JOIN sys_user u ON u.id = a.student_id " +
            "LEFT JOIN edu_student s ON s.user_id = a.student_id " +
            "WHERE a.course_id = #{courseId} GROUP BY a.student_id, u.real_name, s.student_no " +
            "ORDER BY rate ASC")
    List<Map<String, Object>> selectCourseAttendanceStats(@Param("courseId") Long courseId);

    @Select("SELECT COUNT(*) as total, " +
            "SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) as attended, " +
            "ROUND(SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1) as rate " +
            "FROM edu_attendance WHERE student_id = #{studentId} AND semester = #{semester}")
    Map<String, Object> selectStudentOverallAttendance(@Param("studentId") Long studentId, @Param("semester") String semester);

    @Select("SELECT COUNT(*) as total, " +
            "ROUND(SUM(CASE WHEN a.status IN (1,2,3) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1) as rate " +
            "FROM edu_attendance a JOIN edu_course c ON a.course_id = c.id " +
            "WHERE c.teacher_id = #{teacherId} AND a.semester = #{semester}")
    Map<String, Object> selectTeacherCoursesAttendance(@Param("teacherId") Long teacherId, @Param("semester") String semester);

    @Select("SELECT a.*, c.course_name FROM edu_attendance a JOIN edu_course c ON a.course_id = c.id " +
            "WHERE a.student_id = #{studentId} ORDER BY a.attend_date DESC LIMIT 30")
    List<Map<String, Object>> selectStudentRecentAttendance(@Param("studentId") Long studentId);

    @Select("SELECT COUNT(*) as total, " +
            "SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) as attended, " +
            "ROUND(SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1) as rate " +
            "FROM edu_attendance WHERE student_id = #{studentId} AND course_id = #{courseId}")
    Map<String, Object> selectStudentCourseAttendanceRate(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Select("SELECT g.student_id, u.real_name as student_name, s.student_no, " +
            "COALESCE(att.total, 0) as total, " +
            "COALESCE(att.present, 0) as present, " +
            "COALESCE(att.absent, 0) as absent, " +
            "COALESCE(att.leave_count, 0) as leave_count, " +
            "COALESCE(att.late, 0) as late, " +
            "COALESCE(att.attended, 0) as attended, " +
            "COALESCE(att.rate, 0) as rate " +
            "FROM edu_grade g " +
            "JOIN sys_user u ON u.id = g.student_id " +
            "LEFT JOIN edu_student s ON s.user_id = g.student_id " +
            "LEFT JOIN ( " +
            "  SELECT student_id, COUNT(*) as total, " +
            "    SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as present, " +
            "    SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as absent, " +
            "    SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as leave_count, " +
            "    SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as late, " +
            "    SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) as attended, " +
            "    ROUND(SUM(CASE WHEN status IN (1,2,3) THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 1) as rate " +
            "  FROM edu_attendance WHERE course_id = #{courseId} GROUP BY student_id " +
            ") att ON att.student_id = g.student_id " +
            "WHERE g.course_id = #{courseId} " +
            "ORDER BY rate ASC, g.student_id ASC")
    List<Map<String, Object>> selectCourseEnrolledStudents(@Param("courseId") Long courseId);
}
