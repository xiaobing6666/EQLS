package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduQuestionnaireAnswer;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

public interface EduQuestionnaireMapper extends BaseMapper<EduQuestionnaireAnswer> {

    @Select("SELECT id, title, course_id, semester, status FROM edu_questionnaire " +
            "WHERE course_id = #{courseId} AND semester = #{semester} AND status = 1 LIMIT 1")
    Map<String, Object> findActiveByCourse(@Param("courseId") Long courseId, @Param("semester") String semester);

    @Insert("INSERT IGNORE INTO edu_questionnaire (title, course_id, semester, status) " +
            "VALUES (#{title}, #{courseId}, #{semester}, 1)")
    @Options(useGeneratedKeys = true)
    int createQuestionnaire(@Param("title") String title, @Param("courseId") Long courseId, @Param("semester") String semester);

    @Select("SELECT COUNT(*) FROM edu_questionnaire_answer WHERE questionnaire_id = #{qId} AND student_id = #{studentId}")
    int countAnswer(@Param("qId") Long qId, @Param("studentId") Long studentId);
}
