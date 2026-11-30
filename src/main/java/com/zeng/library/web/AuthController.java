package com.zeng.library.web;

import com.zeng.library.dto.AuthRequest;
import com.zeng.library.dto.UserView;
import com.zeng.library.model.User;
import com.zeng.library.repository.UserRepository;
import com.zeng.library.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final UserRepository users;

    public AuthController(AuthService auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    @PostMapping("/register")
    public UserView register(@RequestBody AuthRequest request, HttpSession session) {
        User user = auth.register(request.username(), request.password(), request.displayName());
        store(session, user);
        return UserView.from(user);
    }

    @PostMapping("/login")
    public UserView login(@RequestBody AuthRequest request, HttpSession session) {
        User user = auth.login(request.username(), request.password());
        store(session, user);
        return UserView.from(user);
    }

    @PostMapping("/logout")
    public Map<String, Boolean> logout(HttpSession session) {
        session.invalidate();
        return Map.of("ok", true);
    }

    @GetMapping("/me")
    public UserView me(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalArgumentException("请先登录");
        }
        User user = users.findById((Long) userId).orElseThrow(() -> new IllegalArgumentException("请先登录"));
        return UserView.from(user);
    }

    private void store(HttpSession session, User user) {
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
    }
}
