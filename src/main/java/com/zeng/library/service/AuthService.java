package com.zeng.library.service;

import com.zeng.library.model.User;
import com.zeng.library.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final String USERNAME_PATTERN = "[A-Za-z0-9_\\u4e00-\\u9fa5]{2,16}";

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public User register(String username, String password, String displayName) {
        String name = username == null ? "" : username.trim();
        if (!name.matches(USERNAME_PATTERN)) {
            throw new IllegalArgumentException("用户名需为 2-16 位字母、数字或中文");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码至少 6 位");
        }
        if (users.existsByUsername(name)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.setUsername(name);
        user.setPasswordHash(encoder.encode(password));
        String shown = displayName == null || displayName.isBlank() ? name : displayName.trim();
        user.setDisplayName(shown);
        user.setCreatedAt(LocalDateTime.now());
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public User login(String username, String password) {
        User user = users.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (password == null || !encoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }
}
