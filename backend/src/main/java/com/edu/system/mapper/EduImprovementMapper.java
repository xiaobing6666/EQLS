package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.EduImprovement;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface EduImprovementMapper extends BaseMapper<EduImprovement> {

    @Select("<script>" +
            "SELECT i.*, " +
            "  IFNULL(cu.real_name, '未知') as creator_name, " +
            "  IFNULL(i.creator_role, '') as creator_role, " +
            "  CASE i.target_type " +
            "    WHEN 'student' THEN IFNULL((SELECT real_name FROM sys_user WHERE id = i.target_id), '') " +
            "    WHEN 'teacher' THEN IFNULL((SELECT real_name FROM sys_user WHERE id = i.target_id), '') " +
            "    WHEN 'course'  THEN IFNULL((SELECT course_name FROM edu_course WHERE id = i.target_id), '') " +
            "    ELSE '' END as target_name " +
            "FROM edu_improvement i " +
            "LEFT JOIN sys_user cu ON cu.id = i.creator_id " +
            "<where>" +
            "  <if test='targetType != null'>AND i.target_type = #{targetType}</if>" +
            "  <if test='status != null'>AND i.status = #{status}</if>" +
            "  <if test='creatorId != null'>AND i.creator_id = #{creatorId}</if>" +
            "  <if test='targetId != null'>AND i.target_id = #{targetId}</if>" +
            "</where>" +
            "ORDER BY i.create_time DESC" +
            "</script>")
    List<Map<String, Object>> selectWithInfo(
            @Param("targetType") String targetType,
            @Param("status") Integer status,
            @Param("creatorId") Long creatorId,
            @Param("targetId") Long targetId);
}
