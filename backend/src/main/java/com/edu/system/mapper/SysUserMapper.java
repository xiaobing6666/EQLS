package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.SysUser;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT id, username, password, real_name, role, avatar, phone, email, status, create_time, update_time FROM sys_user WHERE username = #{username} LIMIT 1")
    SysUser selectByUsername(String username);
}
