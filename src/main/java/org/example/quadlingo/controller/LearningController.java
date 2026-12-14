package org.example.quadlingo.controller;

import org.example.quadlingo.User;
import org.example.quadlingo.service.DialogueTurn;
import org.example.quadlingo.service.LearningService;
import org.example.quadlingo.service.TutorService;
import org.example.quadlingo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

@Controller
public class LearningController {
    private final LearningService learningService;
    private final TutorService tutorService;
    private final UserService userService;

    public LearningController(LearningService learningService, TutorService tutorService, UserService userService) {
        this.learningService = learningService;
        this.tutorService = tutorService;
        this.userService = userService;
    }

    @GetMapping("/progress")
    public String progress(Model model) {
        User user = userService.getCurrentUser();
        if (user == null) return "redirect:/login";
        if (userService.isAdmin()) return "redirect:/admin/profile";
        return "forward:/react/progress.html";
    }

    @PostMapping("/progress/goal")
    public String updateGoal(@RequestParam int dailyGoal) {
        User user = userService.getCurrentUser();
        if (user == null) return "redirect:/login";
        try {
            learningService.updateDailyGoal(user, dailyGoal);
        } catch (IllegalArgumentException e) {
            return "redirect:/progress?goalError=true";
        }
        return "redirect:/progress";
    }

    @GetMapping("/review")
    public String review(Model model) {
        User user = userService.getCurrentUser();
        if (user == null) return "redirect:/login";
        return "forward:/react/review.html";
    }

    @PostMapping("/review/answer")
    public String answerReview(@RequestParam Long reviewId, @RequestParam boolean remembered) {
        User user = userService.getCurrentUser();
        if (user == null) return "redirect:/login";
        try {
            learningService.answerReview(user, reviewId, remembered);
        } catch (IllegalArgumentException e) {
            return "redirect:/review?error=true";
        }
        return "redirect:/review";
    }

    @GetMapping("/assistant")
    public String assistant() {
        if (userService.getCurrentUser() == null) return "redirect:/login";
        return "forward:/react/assistant.html";
    }

    @PostMapping("/assistant/ask")
    public String askAssistant(@RequestParam String question, Model model) {
        if (userService.getCurrentUser() == null) return "redirect:/login";
        model.addAttribute("question", question);
        try {
            model.addAttribute("answer", tutorService.ask(question));
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "assistant";
    }

    @GetMapping("/conversation")
    public String conversation(Model model, HttpSession session) {
        if (userService.getCurrentUser() == null) return "redirect:/login";
        return "forward:/react/conversation.html";
    }

    @PostMapping("/conversation/reply")
    public String conversationReply(@RequestParam String scenario, @RequestParam String message,
                                    Model model, HttpSession session) {
        if (userService.getCurrentUser() == null) return "redirect:/login";
        List<DialogueTurn> turns = dialogueTurns(session);
        String previousScenario = (String) session.getAttribute("dialogueScenario");
        if (previousScenario != null && !previousScenario.equals(scenario)) turns.clear();
        session.setAttribute("dialogueScenario", scenario);
        session.setAttribute("dialogueTurns", turns);
        model.addAttribute("scenario", scenario);
        try {
            String answer = tutorService.practice(scenario, message, List.copyOf(turns));
            turns.add(new DialogueTurn("You", message.trim()));
            turns.add(new DialogueTurn("Tutor", answer));
            if (turns.size() > 12) turns.subList(0, turns.size() - 12).clear();
            session.setAttribute("dialogueTurns", turns);
            model.addAttribute("turns", turns);
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("turns", turns);
            model.addAttribute("error", e.getMessage());
        }
        return "conversation";
    }

    @PostMapping("/conversation/reset")
    public String resetConversation(HttpSession session) {
        session.removeAttribute("dialogueTurns");
        session.removeAttribute("dialogueScenario");
        return "redirect:/conversation";
    }

    @SuppressWarnings("unchecked")
    private List<DialogueTurn> dialogueTurns(HttpSession session) {
        Object turns = session.getAttribute("dialogueTurns");
        if (turns instanceof List<?>) return new ArrayList<>((List<DialogueTurn>) turns);
        return new ArrayList<>();
    }
}
