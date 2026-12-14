package org.example.quadlingo.controller;

import org.example.quadlingo.GrammarLesson;
import org.example.quadlingo.GrammarLessonProgress;
import org.example.quadlingo.User;
import org.example.quadlingo.repository.GrammarLessonRepository;
import org.example.quadlingo.service.GrammarLearningService;
import org.example.quadlingo.service.GrammarLearningService.QuizResult;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class GrammarController {
    private final GrammarLessonRepository lessons;
    private final UserService users;
    private final GrammarLearningService grammarLearning;

    public GrammarController(GrammarLessonRepository lessons, UserService users,
                             GrammarLearningService grammarLearning) {
        this.lessons = lessons;
        this.users = users;
        this.grammarLearning = grammarLearning;
    }

    @GetMapping("/grammar")
    public String grammar(Model model) {
        User user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        return "forward:/react/grammar.html";
    }

    @GetMapping("/grammar/{id}")
    public String lesson(@PathVariable Long id, Model model) {
        User user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        return "forward:/react/grammar-lesson.html";
    }

    @PostMapping("/grammar/{id}/quiz")
    public String submitQuiz(@PathVariable Long id, @RequestParam Map<String, String> formValues, Model model) {
        User user = users.getCurrentUser();
        if (user == null) return "redirect:/login";
        GrammarLesson lesson = findLesson(id);
        QuizResult result = grammarLearning.submitQuiz(user, lesson, formValues);
        populateLesson(model, user, lesson, result);
        return "grammar_lesson";
    }

    private GrammarLesson findLesson(Long id) {
        return lessons.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grammar lecture not found"));
    }

    private void populateLesson(Model model, User user, GrammarLesson lesson, QuizResult result) {
        List<GrammarLesson> allLessons = lessons.findAllByOrderByLessonOrderAsc();
        int lessonIndex = -1;
        for (int i = 0; i < allLessons.size(); i++) {
            if (allLessons.get(i).getId().equals(lesson.getId())) {
                lessonIndex = i;
                break;
            }
        }
        if (lessonIndex < 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Grammar lecture not found");

        Map<Long, GrammarLessonProgress> progressByLessonId = grammarLearning.getProgressByLesson(user);
        model.addAttribute("lesson", lesson);
        model.addAttribute("lessonNumber", lessonIndex + 1);
        model.addAttribute("lessonCount", allLessons.size());
        model.addAttribute("previousLesson", lessonIndex > 0 ? allLessons.get(lessonIndex - 1) : null);
        model.addAttribute("nextLesson", lessonIndex + 1 < allLessons.size() ? allLessons.get(lessonIndex + 1) : null);
        model.addAttribute("questions", grammarLearning.getQuestions(lesson));
        model.addAttribute("progress", progressByLessonId.get(lesson.getId()));
        model.addAttribute("quizResult", result);
        model.addAttribute("selectedAnswers", result == null ? new HashMap<Long, Integer>() : result.answers());
    }
}
