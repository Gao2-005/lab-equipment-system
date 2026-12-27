package com.graduation.lab.config;

import com.graduation.lab.entity.SysUser;
import com.graduation.lab.mapper.SysUserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        userMapper.insert(buildUser("admin", "admin123", "系统管理员", null, 1));
        userMapper.insert(buildUser("teacher", "123456", "教师演示", "T2024001", 2));
        userMapper.insert(buildUser("student", "123456", "学生演示", "20240001", 0));
    }

    private SysUser buildUser(String username, String rawPassword, String realName, String userNo, int role) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRealName(realName);
        user.setUserNo(userNo);
        user.setRole(role);
        user.setStatus(1);
        return user;
    }
}

