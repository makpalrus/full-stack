package org.example.quadlingo.controller;

import org.example.quadlingo.SentenceExercise;
import org.example.quadlingo.repository.SentenceExerciseRepository;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

@Controller
public class SentencePracticeController {
    private final SentenceExerciseRepository exercises;
    private final UserService users;

    public SentencePracticeController(SentenceExerciseRepository exercises, UserService users) {
        this.exercises = exercises;
        this.users = users;
    }

    @GetMapping("/sentence-practice")
    public String practice(@RequestParam(required = false) Long id,
                           @RequestParam(required = false) String level, Model model) {
        if (users.getCurrentUser() == null) return "redirect:/login";
        return "forward:/react/sentence-practice.html";
    }

    @PostMapping("/sentence-practice/check")
    public String check(@RequestParam Long exerciseId, @RequestParam String answer, Model model) {
        if (users.getCurrentUser() == null) return "redirect:/login";
        SentenceExercise exercise = exercises.findById(exerciseId).orElse(null);
        if (exercise == null) return "redirect:/sentence-practice";
        String normalizedAnswer = normalize(answer);
        String expected = normalize(exercise.getKazakhSentence());
        model.addAttribute("answer", answer);
        model.addAttribute("correct", expected.equals(normalizedAnswer));
        model.addAttribute("submitted", true);
        showExercise(model, exercise);
        return "sentence_practice";
    }

    private void showExercise(Model model, SentenceExercise exercise) {
        var tokens = new ArrayList<>(java.util.List.of(exercise.getKazakhSentence().trim().split("\\s+")));
        Collections.shuffle(tokens);
        model.addAttribute("exercise", exercise);
        model.addAttribute("tokens", tokens);
    }

    private String normalize(String sentence) {
        return sentence == null ? "" : sentence.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
