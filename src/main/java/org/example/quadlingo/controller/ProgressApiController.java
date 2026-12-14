package org.example.quadlingo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.quadlingo.User;
import org.example.quadlingo.service.DailyStudyPlan;
import org.example.quadlingo.service.LearningService;
import org.example.quadlingo.service.ProgressSummary;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.web.csrf.CsrfToken;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@SecurityRequirement(name = "sessionCookie")
public class ProgressApiController {
    private final LearningService learning;
    private final UserService users;

    public ProgressApiController(LearningService learning, UserService users) {
        this.learning = learning;
        this.users = users;
    }

    @GetMapping
    public ProgressResponse progress(HttpServletRequest request) {
        User user = requireLearner();
        return response(user, csrfValue(request));
    }

    @PutMapping("/goal")
    @SecurityRequirement(name = "csrfToken")
    public ProgressResponse updateGoal(@RequestBody GoalRequest requestBody, HttpServletRequest request) {
        User user = requireLearner();
        if (requestBody == null || requestBody.dailyGoal() < 1 || requestBody.dailyGoal() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a daily goal between 1 and 100 words.");
        }
        learning.updateDailyGoal(user, requestBody.dailyGoal());
        return response(user, csrfValue(request));
    }

    private ProgressResponse response(User user, String csrfToken) {
        ProgressSummary progress = learning.getProgress(user);
        DailyStudyPlan plan = learning.getDailyStudyPlan(user);
        List<ProgressResponse.SuggestedWord> suggestions = plan.suggestedWords().stream()
                .map(word -> new ProgressResponse.SuggestedWord(word.getId(), word.getKazakh(), word.getEnglish()))
                .toList();
        return new ProgressResponse(user.getName(),
                new ProgressResponse.Summary(progress.testsTaken(), progress.lessonsCompleted(),
                        progress.correctAnswers(), progress.totalQuestions(), progress.accuracyPercent(),
                        progress.streakDays(), progress.wordsToday(), progress.dailyGoal(), progress.goalPercent(),
                        progress.weakTopic(), progress.recentAttempts()),
                new ProgressResponse.StudyPlan(plan.level(), plan.lessonTitle(), plan.lessonId(), plan.quizId(),
                        plan.reason(), plan.wordsRemaining(), suggestions),
                csrfToken);
    }

    private User requireLearner() {
        User user = users.getCurrentUser();
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (users.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    private String csrfValue(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return token == null ? "" : token.getToken();
    }

    public record GoalRequest(int dailyGoal) { }
}
