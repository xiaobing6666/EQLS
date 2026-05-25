package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduGrade;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduGradeMapper extends BaseMapper<EduGrade> {

    @Select("SELECT g.*, u.real_name as student_name, c.course_name, " +
            "s.student_no, s.class_id, cl.class_name " +
            "FROM edu_grade g " +
            "JOIN sys_user u ON g.student_id = u.id " +
            "JOIN edu_course c ON g.course_id = c.id " +
            "JOIN edu_student s ON s.user_id = g.student_id " +
            "JOIN edu_class cl ON cl.id = s.class_id " +
            "WHERE g.student_id = #{studentId} ORDER BY g.course_id")
    List<Map<String, Object>> selectByStudent(@Param("studentId") Long studentId);

    @Select("SELECT g.*, u.real_name as student_name, s.student_no " +
            "FROM edu_grade g " +
            "JOIN sys_user u ON g.student_id = u.id " +
            "JOIN edu_student s ON s.user_id = g.student_id " +
            "WHERE g.course_id = #{courseId} ORDER BY g.total_score DESC")
    List<Map<String, Object>> selectByCourse(@Param("courseId") Long courseId);

    @Select("SELECT AVG(total_score) as avg_score, MAX(total_score) as max_score, " +
            "MIN(total_score) as min_score, COUNT(*) as total, " +
            "SUM(CASE WHEN total_score >= 90 THEN 1 ELSE 0 END) as count_a, " +
            "SUM(CASE WHEN total_score >= 80 AND total_score < 90 THEN 1 ELSE 0 END) as count_b, " +
            "SUM(CASE WHEN total_score >= 70 AND total_score < 80 THEN 1 ELSE 0 END) as count_c, " +
            "SUM(CASE WHEN total_score >= 60 AND total_score < 70 THEN 1 ELSE 0 END) as count_d, " +
            "SUM(CASE WHEN total_score < 60 THEN 1 ELSE 0 END) as count_f " +
            "FROM edu_grade WHERE course_id = #{courseId} AND semester = #{semester} AND total_score > 0")
    Map<String, Object> selectStatsByCourse(@Param("courseId") Long courseId, @Param("semester") String semester);

    @Select("SELECT c.course_name, AVG(g.total_score) as avg_score, COUNT(g.id) as student_count " +
            "FROM edu_grade g JOIN edu_course c ON g.course_id = c.id " +
            "WHERE c.teacher_id = #{teacherId} AND g.total_score > 0 GROUP BY g.course_id, c.course_name")
    List<Map<String, Object>> selectCourseStatsByTeacher(@Param("teacherId") Long teacherId);

    @Select("SELECT AVG(total_score) as avg_score, COUNT(*) as total_students, " +
            "SUM(CASE WHEN total_score < 60 THEN 1 ELSE 0 END) as fail_count " +
            "FROM edu_grade WHERE semester = #{semester} AND total_score > 0")
    Map<String, Object> selectOverallStats(@Param("semester") String semester);

    @Select("SELECT AVG(total_score) as avg_score, AVG(usual_score) as avg_usual " +
            "FROM edu_grade WHERE student_id = #{studentId} AND semester = #{semester} AND total_score > 0")
    Map<String, Object> selectStudentAvg(@Param("studentId") Long studentId, @Param("semester") String semester);

    @Select("SELECT AVG(g.total_score) as avg_score FROM edu_grade g " +
            "JOIN edu_course c ON g.course_id = c.id " +
            "WHERE c.teacher_id = #{teacherId} AND g.semester = #{semester} AND g.total_score > 0")
    Map<String, Object> selectTeacherCoursesAvg(@Param("teacherId") Long teacherId, @Param("semester") String semester);

    @Select("SELECT c.course_name, AVG(g.total_score) as avg_score " +
            "FROM edu_grade g JOIN edu_course c ON g.course_id = c.id " +
            "WHERE g.total_score > 0 " +
            "GROUP BY g.course_id, c.course_name ORDER BY avg_score DESC")
    List<Map<String, Object>> selectCourseAvgRanking();

    @Select("SELECT COUNT(*) FROM edu_grade WHERE student_id = #{studentId} AND course_id = #{courseId} AND semester = #{semester}")
    Integer countEnrollment(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("semester") String semester);

    @Insert("INSERT INTO edu_grade (student_id, course_id, semester, usual_score, exam_score, total_score, grade_level) " +
            "VALUES (#{studentId}, #{courseId}, #{semester}, 0, 0, 0, NULL)")
    int insertEnrollment(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("semester") String semester);
}
