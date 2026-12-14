package org.example.quadlingo.controller;

import org.example.quadlingo.service.PlacementTestService;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
public class PlacementController {
    private final PlacementTestService placementTest;
    private final UserService users;
    private final org.example.quadlingo.repository.PlacementQuestionRepository questions;

    public PlacementController(PlacementTestService placementTest, UserService users,
                               org.example.quadlingo.repository.PlacementQuestionRepository questions) {
        this.placementTest = placementTest;
        this.users = users;
        this.questions = questions;
    }

    @GetMapping("/placement")
    public String placement(Model model) {
        var user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        return "forward:/react/placement.html";
    }

    @PostMapping("/placement/submit")
    public String submit(@RequestParam Map<String, String> answers, Model model) {
        var user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        var result = placementTest.submit(user.getId(), answers);
        model.addAttribute("result", result);
        return "placement_result";
    }
}
