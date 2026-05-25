package com.edu.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.system.entity.EduStudent;
import com.edu.system.entity.EduTeacher;
import com.edu.system.entity.SysUser;
import com.edu.system.mapper.EduStudentMapper;
import com.edu.system.mapper.EduTeacherMapper;
import com.edu.system.mapper.SysUserMapper;
import com.edu.system.service.EvaluationCompute;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private SysUserMapper userMapper;
    @Autowired private EduStudentMapper studentMapper;
    @Autowired private EduTeacherMapper teacherMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EvaluationCompute evaluationCompute;

    @GetMapping("/students")
    public R<?> students() {
        return R.ok(studentMapper.selectStudentList());
    }

    @GetMapping("/teachers")
    public R<?> teachers() {
        return R.ok(teacherMapper.selectTeacherList());
    }

    @GetMapping("/list")
    public R<?> list(@RequestParam(required = false) String role) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (role != null) qw.eq(SysUser::getRole, role);
        qw.orderByAsc(SysUser::getId);
        List<SysUser> list = userMapper.selectList(qw);
        list.forEach(u -> u.setPassword(null));
        return R.ok(list);
    }

    @PutMapping("/{id}/status")
    public R<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(body.get("status"));
        userMapper.updateById(user);
        return R.ok();
    }

    @PutMapping("/{id}/password")
    public R<?> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newPwd = body.getOrDefault("password", "123456");
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public R<?> delete(@PathVariable Long id) {
        SysUser u = userMapper.selectById(id);
        if (u == null) return R.fail("用户不存在");
        if ("student".equals(u.getRole())) {
            LambdaQueryWrapper<EduStudent> qw = new LambdaQueryWrapper<>();
            qw.eq(EduStudent::getUserId, id);
            studentMapper.delete(qw);
        } else if ("teacher".equals(u.getRole())) {
            LambdaQueryWrapper<EduTeacher> qw = new LambdaQueryWrapper<>();
            qw.eq(EduTeacher::getUserId, id);
            teacherMapper.delete(qw);
        }
        userMapper.deleteById(id);
        return R.ok();
    }

    @PostMapping("/student")
    @Transactional
    public R<?> addStudent(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        if (userMapper.selectByUsername(username) != null) return R.fail("用户名已存在");

        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode((String) body.getOrDefault("password", "123456")));
        u.setRealName((String) body.get("realName"));
        u.setRole("student");
        u.setPhone((String) body.get("phone"));
        u.setEmail((String) body.get("email"));
        u.setStatus(1);
        userMapper.insert(u);

        EduStudent s = new EduStudent();
        s.setUserId(u.getId());
        s.setStudentNo((String) body.get("studentNo"));
        Object cid = body.get("classId");
        if (cid != null) s.setClassId(Long.valueOf(cid.toString()));
        s.setMajor((String) body.get("major"));
        s.setGrade((String) body.get("grade"));
        studentMapper.insert(s);
        try { evaluationCompute.computeStudent(u.getId()); } catch (Exception ignored) {}
        return R.ok(u.getId());
    }

    @PutMapping("/student/{userId}")
    @Transactional
    public R<?> updateStudent(@PathVariable Long userId, @RequestBody Map<String, Object> body) {
        SysUser u = new SysUser();
        u.setId(userId);
        u.setRealName((String) body.get("realName"));
        u.setPhone((String) body.get("phone"));
        u.setEmail((String) body.get("email"));
        userMapper.updateById(u);

        LambdaQueryWrapper<EduStudent> qw = new LambdaQueryWrapper<>();
        qw.eq(EduStudent::getUserId, userId);
        EduStudent s = studentMapper.selectOne(qw);
        Object cid = body.get("classId");
        if (s == null) {
            s = new EduStudent();
            s.setUserId(userId);
            s.setStudentNo((String) body.get("studentNo"));
            if (cid != null) s.setClassId(Long.valueOf(cid.toString()));
            s.setMajor((String) body.get("major"));
            s.setGrade((String) body.get("grade"));
            studentMapper.insert(s);
        } else {
            s.setStudentNo((String) body.get("studentNo"));
            if (cid != null) s.setClassId(Long.valueOf(cid.toString()));
            s.setMajor((String) body.get("major"));
            s.setGrade((String) body.get("grade"));
            studentMapper.updateById(s);
        }
        return R.ok();
    }

    @PostMapping("/teacher")
    @Transactional
    public R<?> addTeacher(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        if (userMapper.selectByUsername(username) != null) return R.fail("用户名已存在");

        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode((String) body.getOrDefault("password", "123456")));
        u.setRealName((String) body.get("realName"));
        u.setRole("teacher");
        u.setPhone((String) body.get("phone"));
        u.setEmail((String) body.get("email"));
        u.setStatus(1);
        userMapper.insert(u);

        EduTeacher t = new EduTeacher();
        t.setUserId(u.getId());
        t.setTeacherNo((String) body.get("teacherNo"));
        t.setDepartment((String) body.get("department"));
        t.setTitle((String) body.get("title"));
        teacherMapper.insert(t);
        try { evaluationCompute.computeTeacher(u.getId()); } catch (Exception ignored) {}
        return R.ok(u.getId());
    }

    @PutMapping("/teacher/{userId}")
    @Transactional
    public R<?> updateTeacher(@PathVariable Long userId, @RequestBody Map<String, Object> body) {
        SysUser u = new SysUser();
        u.setId(userId);
        u.setRealName((String) body.get("realName"));
        u.setPhone((String) body.get("phone"));
        u.setEmail((String) body.get("email"));
        userMapper.updateById(u);

        LambdaQueryWrapper<EduTeacher> qw = new LambdaQueryWrapper<>();
        qw.eq(EduTeacher::getUserId, userId);
        EduTeacher t = teacherMapper.selectOne(qw);
        if (t == null) {
            t = new EduTeacher();
            t.setUserId(userId);
            t.setTeacherNo((String) body.get("teacherNo"));
            t.setDepartment((String) body.get("department"));
            t.setTitle((String) body.get("title"));
            teacherMapper.insert(t);
        } else {
            t.setTeacherNo((String) body.get("teacherNo"));
            t.setDepartment((String) body.get("department"));
            t.setTitle((String) body.get("title"));
            teacherMapper.updateById(t);
        }
        return R.ok();
    }
}
