package com.edu.system.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

public interface QuestionnaireMapper {

    @Select("SELECT AVG(qa.teaching_score) as teaching, AVG(qa.content_score) as content, " +
            "AVG(qa.interaction_score) as interaction, AVG(qa.overall_score) as overall " +
            "FROM edu_questionnaire_answer qa " +
            "JOIN edu_questionnaire q ON q.id = qa.questionnaire_id " +
            "WHERE q.course_id IN (SELECT id FROM edu_course WHERE teacher_id = #{teacherId}) " +
            "AND q.semester = #{semester}")
    Map<String, Object> avgForTeacher(@Param("teacherId") Long teacherId, @Param("semester") String semester);

    @Select("SELECT AVG(qa.teaching_score) as teaching, AVG(qa.content_score) as content, " +
            "AVG(qa.interaction_score) as interaction, AVG(qa.overall_score) as overall " +
            "FROM edu_questionnaire_answer qa " +
            "JOIN edu_questionnaire q ON q.id = qa.questionnaire_id " +
            "WHERE q.course_id = #{courseId} AND q.semester = #{semester}")
    Map<String, Object> avgForCourse(@Param("courseId") Long courseId, @Param("semester") String semester);
}
