package org.example.quadlingo.controller;

import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final UserService userService;
    public LoginController(UserService userService) { this.userService = userService; }

    @GetMapping("/login")
    public String getLogin(Model model) {
        return "forward:/react/auth.html";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String email,
                           @RequestParam String password, Model model) {
        try {
            if (name.isBlank() || email.isBlank()) throw new IllegalArgumentException("Name and email are required.");
            userService.addUser(name, email, password);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("loggedIn", false);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("showRegister", true);
            return "login";
        }
    }
}
