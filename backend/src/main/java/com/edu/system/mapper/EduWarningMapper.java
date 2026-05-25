package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduWarningRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduWarningMapper extends BaseMapper<EduWarningRecord> {

    @Select("SELECT w.*, u.real_name as student_name, s.student_no, cl.class_name " +
            "FROM edu_warning_record w " +
            "JOIN sys_user u ON w.student_id = u.id " +
            "JOIN edu_student s ON s.user_id = w.student_id " +
            "JOIN edu_class cl ON cl.id = s.class_id " +
            "ORDER BY w.warn_level DESC, w.create_time DESC")
    List<Map<String, Object>> selectAllWithInfo();

    @Select("SELECT w.*, u.real_name as student_name, s.student_no, cl.class_name " +
            "FROM edu_warning_record w " +
            "JOIN sys_user u ON w.student_id = u.id " +
            "JOIN edu_student s ON s.user_id = w.student_id " +
            "JOIN edu_class cl ON cl.id = s.class_id " +
            "WHERE w.student_id = #{studentId} ORDER BY w.create_time DESC")
    List<Map<String, Object>> selectByStudent(@Param("studentId") Long studentId);

    @Select("SELECT COUNT(*) as total, " +
            "SUM(CASE WHEN warn_level = 1 AND status = 0 THEN 1 ELSE 0 END) as level1, " +
            "SUM(CASE WHEN warn_level = 2 AND status = 0 THEN 1 ELSE 0 END) as level2, " +
            "SUM(CASE WHEN warn_level = 3 AND status = 0 THEN 1 ELSE 0 END) as level3, " +
            "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as unhandled " +
            "FROM edu_warning_record")
    Map<String, Object> selectWarningStats();

    @Select("SELECT w.*, u.real_name as student_name, s.student_no, cl.class_name " +
            "FROM edu_warning_record w " +
            "JOIN sys_user u ON w.student_id = u.id " +
            "JOIN edu_student s ON s.user_id = w.student_id " +
            "JOIN edu_class cl ON cl.id = s.class_id " +
            "WHERE w.student_id IN (" +
            "  SELECT DISTINCT g.student_id FROM edu_grade g " +
            "  JOIN edu_course c ON g.course_id = c.id WHERE c.teacher_id = #{teacherId}" +
            ") ORDER BY w.warn_level DESC, w.create_time DESC")
    List<Map<String, Object>> selectByTeacher(@Param("teacherId") Long teacherId);
}
