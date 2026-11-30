package com.zeng.library.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(HttpSession session) {
        return session.getAttribute("userId") == null ? "redirect:/login" : "redirect:/books";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/books")
    public String books() {
        return "books";
    }

    @GetMapping("/borrows")
    public String borrows() {
        return "borrows";
    }
}
