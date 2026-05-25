package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduCourse;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduCourseMapper extends BaseMapper<EduCourse> {

    @Select("SELECT c.*, u.real_name as teacher_name, t.department " +
            "FROM edu_course c LEFT JOIN sys_user u ON c.teacher_id = u.id " +
            "LEFT JOIN edu_teacher t ON t.user_id = u.id " +
            "WHERE c.status = 1 ORDER BY c.id")
    List<Map<String, Object>> selectCourseList();

    @Select("SELECT c.*, u.real_name as teacher_name, t.department " +
            "FROM edu_course c LEFT JOIN sys_user u ON c.teacher_id = u.id " +
            "LEFT JOIN edu_teacher t ON t.user_id = u.id " +
            "WHERE c.teacher_id = #{teacherId} AND c.status = 1")
    List<Map<String, Object>> selectByTeacher(@Param("teacherId") Long teacherId);

    @Select("SELECT DISTINCT c.*, u.real_name as teacher_name " +
            "FROM edu_course c " +
            "LEFT JOIN sys_user u ON c.teacher_id = u.id " +
            "JOIN edu_grade g ON g.course_id = c.id " +
            "WHERE g.student_id = #{studentId}")
    List<Map<String, Object>> selectByStudent(@Param("studentId") Long studentId);

    @Select("SELECT c.*, u.real_name as teacher_name FROM edu_course c " +
            "LEFT JOIN sys_user u ON c.teacher_id = u.id " +
            "WHERE c.status = 1 AND c.category = '选修' " +
            "AND c.id NOT IN (SELECT course_id FROM edu_grade WHERE student_id = #{studentId})")
    List<Map<String, Object>> selectAvailableElectives(@Param("studentId") Long studentId);
}
