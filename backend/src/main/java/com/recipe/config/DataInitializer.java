package com.recipe.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recipe.entity.User;
import com.recipe.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    @Override
    public void run(String... args) {
        // 检查并初始化管理员账号
        User admin = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, "admin")
        );
        
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(BCrypt.hashpw("123456"));
            admin.setNickname("管理员");
            admin.setRole(1);
            admin.setStatus(1);
            userMapper.insert(admin);
            log.info("初始化管理员账号成功");
        } else if (!admin.getPassword().startsWith("$2a$")) {
            // 如果密码不是BCrypt格式，重新加密
            admin.setPassword(BCrypt.hashpw("123456"));
            userMapper.updateById(admin);
            log.info("更新管理员密码成功");
        }
        
        // 检查并初始化测试用户
        User testUser = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, "testuser")
        );
        
        if (testUser == null) {
            testUser = new User();
            testUser.setUsername("testuser");
            testUser.setPassword(BCrypt.hashpw("123456"));
            testUser.setNickname("测试用户");
            testUser.setRole(0);
            testUser.setStatus(1);
            userMapper.insert(testUser);
            log.info("初始化测试用户成功");
        } else if (!testUser.getPassword().startsWith("$2a$")) {
            testUser.setPassword(BCrypt.hashpw("123456"));
            userMapper.updateById(testUser);
            log.info("更新测试用户密码成功");
        }
    }
}
