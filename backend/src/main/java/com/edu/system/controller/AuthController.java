package com.edu.system.controller;

import com.edu.system.entity.SysUser;
import com.edu.system.mapper.SysUserMapper;
import com.edu.system.utils.JwtUtil;
import com.edu.system.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            return R.fail(401, "用户不存在");
        }
        if (user.getStatus() == 0) {
            return R.fail(403, "账号已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return R.fail(401, "密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        return R.ok(result);
    }

    @GetMapping("/info")
    public R<?> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getUserId(token);
        SysUser user = userMapper.selectById(userId);
        if (user == null) return R.fail("用户不存在");
        user.setPassword(null);
        return R.ok(user);
    }

    @PostMapping("/register")
    public R<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String realName = body.get("realName");
        String role = body.getOrDefault("role", "student");
        String phone = body.get("phone");
        String email = body.get("email");

        if (username == null || username.length() < 3) return R.fail("用户名至少3位");
        if (password == null || password.length() < 6) return R.fail("密码至少6位");
        if (!"student".equals(role) && !"teacher".equals(role)) return R.fail("仅支持学生/教师注册");

        if (userMapper.selectByUsername(username) != null) return R.fail("用户名已存在");

        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setRealName(realName);
        u.setRole(role);
        u.setPhone(phone);
        u.setEmail(email);
        u.setStatus(1);
        userMapper.insert(u);
        return R.ok("注册成功");
    }
}
