package com.recipe.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recipe.entity.User;
import com.recipe.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    @Value("${app.admin-password:123456}")
    private String adminPassword;

    @Value("${app.test-password:123456}")
    private String testPassword;

    @Override
    public void run(String... args) {
        initUser("admin", adminPassword, "管理员", 1);
        initUser("testuser", testPassword, "测试用户", 0);
    }

    private void initUser(String username, String password, String nickname, int role) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            user = new User();
            user.setUsername(username);
            user.setPassword(BCrypt.hashpw(password));
            user.setNickname(nickname);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("初始化账号成功: {}", username);
        } else if (!user.getPassword().startsWith("$2a$")) {
            user.setPassword(BCrypt.hashpw(password));
            userMapper.updateById(user);
            log.info("更新账号密码: {}", username);
        }
    }
}
