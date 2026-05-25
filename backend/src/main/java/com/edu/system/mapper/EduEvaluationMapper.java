package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduEvaluationScore;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduEvaluationMapper extends BaseMapper<EduEvaluationScore> {

    @Select("SELECT e.*, u.real_name as student_name, s.student_no " +
            "FROM edu_evaluation_score e " +
            "JOIN sys_user u ON e.target_id = u.id " +
            "JOIN edu_student s ON s.user_id = e.target_id " +
            "WHERE e.target_type = 'student' AND e.dimension = '综合评分' AND e.semester = #{semester} " +
            "ORDER BY e.score DESC")
    List<Map<String, Object>> selectStudentRanking(@Param("semester") String semester);

    @Select("SELECT e.*, u.real_name as teacher_name, t.department " +
            "FROM edu_evaluation_score e " +
            "JOIN sys_user u ON e.target_id = u.id " +
            "JOIN edu_teacher t ON t.user_id = e.target_id " +
            "WHERE e.target_type = 'teacher' AND e.semester = #{semester}")
    List<Map<String, Object>> selectTeacherScores(@Param("semester") String semester);

    @Select("SELECT e.*, c.course_name " +
            "FROM edu_evaluation_score e " +
            "JOIN edu_course c ON e.target_id = c.id " +
            "WHERE e.target_type = 'course' AND e.semester = #{semester}")
    List<Map<String, Object>> selectCourseScores(@Param("semester") String semester);

    @Select("SELECT dimension, score FROM edu_evaluation_score " +
            "WHERE target_type = #{type} AND target_id = #{id} AND semester = #{semester}")
    List<Map<String, Object>> selectByTarget(@Param("type") String type, @Param("id") Long id, @Param("semester") String semester);

    @Select("SELECT AVG(score) as avg_score FROM edu_evaluation_score " +
            "WHERE target_type = 'student' AND dimension = '综合评分' AND semester = #{semester}")
    Map<String, Object> selectStudentAvgScore(@Param("semester") String semester);
}
