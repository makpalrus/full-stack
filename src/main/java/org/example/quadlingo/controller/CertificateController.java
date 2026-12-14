package org.example.quadlingo.controller;

import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class CertificateController {
    private final UserService userService;
    private final QuizAttemptRepository attempts;
    private final QuizRepository quizzes;

    public CertificateController(UserService userService, QuizAttemptRepository attempts, QuizRepository quizzes) {
        this.userService = userService;
        this.attempts = attempts;
        this.quizzes = quizzes;
    }

    @GetMapping("/certificate")
    public String certificate(Model model) {
        var user = userService.getCurrentUser();
        if (user == null) return "redirect:/login";
        return "forward:/react/certificate.html";
    }
}
