package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduTeacher;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduTeacherMapper extends BaseMapper<EduTeacher> {

    @Select("SELECT u.id, u.username, u.real_name, u.phone, u.email, u.status, " +
            "t.teacher_no, t.department, t.title " +
            "FROM sys_user u " +
            "LEFT JOIN edu_teacher t ON t.user_id = u.id " +
            "WHERE u.role = 'teacher' ORDER BY u.id")
    List<Map<String, Object>> selectTeacherList();
}
