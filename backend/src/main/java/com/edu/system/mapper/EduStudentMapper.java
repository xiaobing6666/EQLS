package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduStudent;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduStudentMapper extends BaseMapper<EduStudent> {

    @Select("SELECT u.id, u.username, u.real_name, u.phone, u.email, u.status, " +
            "s.student_no, s.major, s.grade, cl.class_name, cl.id as class_id " +
            "FROM sys_user u " +
            "LEFT JOIN edu_student s ON s.user_id = u.id " +
            "LEFT JOIN edu_class cl ON cl.id = s.class_id " +
            "WHERE u.role = 'student' ORDER BY u.id")
    List<Map<String, Object>> selectStudentList();

    @Select("SELECT u.id, u.real_name, u.phone, u.email, " +
            "s.student_no, s.major, s.grade, cl.class_name " +
            "FROM sys_user u " +
            "JOIN edu_student s ON s.user_id = u.id " +
            "JOIN edu_class cl ON cl.id = s.class_id " +
            "WHERE s.class_id = #{classId}")
    List<Map<String, Object>> selectByClass(@Param("classId") Long classId);
}
