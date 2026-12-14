package org.example.quadlingo.controller;

import org.example.quadlingo.Word;
import org.example.quadlingo.repository.LessonRepository;
import org.example.quadlingo.repository.UserRepository;
import org.example.quadlingo.repository.WordRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.springframework.data.domain.PageRequest;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {
    private final UserService userService;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final WordRepository wordRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public AdminController(UserService userService, UserRepository userRepository,
                           LessonRepository lessonRepository, WordRepository wordRepository,
                           QuizRepository quizRepository, QuizAttemptRepository quizAttemptRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
        this.wordRepository = wordRepository;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @GetMapping("/admin")
    public String adminHome() { return "redirect:/admin/profile"; }

    @GetMapping("/admin/profile")
    public String adminDashboard(Model model) {
        return "forward:/react/admin.html";
    }

    @PostMapping("/admin/words/add")
    public String addWord(@RequestParam String kazakh, @RequestParam String english, @RequestParam String difficulty,
                          @RequestParam(defaultValue = "A1") String cefrLevel,
                          @RequestParam(defaultValue = "Everyday life") String topic,
                          @RequestParam(defaultValue = "") String exampleKazakh,
                          @RequestParam(defaultValue = "") String exampleEnglish) {
        String level = difficulty.trim().toUpperCase();
        String proficiency = cefrLevel.trim().toUpperCase();
        if (kazakh.isBlank() || english.isBlank() || topic.isBlank()
                || !java.util.Set.of("EASY", "MEDIUM", "HARD").contains(level)
                || !java.util.Set.of("A1", "A2", "B1", "B2", "C1").contains(proficiency))
            return "redirect:/admin/profile?wordError=true";
        Word word = new Word();
        word.setKazakh(kazakh.trim());
        word.setEnglish(english.trim());
        word.setDifficulty(level);
        word.setCefrLevel(proficiency);
        word.setTopic(topic.trim());
        word.setExampleKazakh(exampleKazakh.trim());
        word.setExampleEnglish(exampleEnglish.trim());
        wordRepository.save(word);
        return "redirect:/admin/profile?wordAdded=true";
    }

    @PostMapping("/admin/words/delete")
    public String deleteWord(@RequestParam Long id) {
        if (wordRepository.existsById(id)) wordRepository.deleteById(id);
        return "redirect:/admin/profile";
    }
}
