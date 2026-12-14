package org.example.quadlingo.controller;

import org.example.quadlingo.GameState;
import org.example.quadlingo.User;
import org.example.quadlingo.repository.GameStateRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.service.DailyStudyPlan;
import org.example.quadlingo.service.LearningService;
import org.example.quadlingo.service.ProgressSummary;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.web.csrf.CsrfToken;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "sessionCookie")
public class DashboardApiController {
    private final LearningService learningService;
    private final UserService userService;
    private final GameStateRepository gameStates;
    private final QuizAttemptRepository quizAttempts;
    private final QuizRepository quizzes;

    public DashboardApiController(LearningService learningService, UserService userService,
                                  GameStateRepository gameStates, QuizAttemptRepository quizAttempts,
                                  QuizRepository quizzes) {
        this.learningService = learningService;
        this.userService = userService;
        this.gameStates = gameStates;
        this.quizAttempts = quizAttempts;
        this.quizzes = quizzes;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(HttpServletRequest request) {
        User user = userService.getCurrentUser();
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (userService.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());

        ProgressSummary progress = learningService.getProgress(user);
        DailyStudyPlan plan = learningService.getDailyStudyPlan(user);
        GameState game = gameStates.findByUser(user);
        long totalQuizzes = quizzes.count();
        long completedQuizzes = quizAttempts.countCompletedQuizzesByUserId(user.getId());
        int courseProgress = totalQuizzes == 0 ? 0 : Math.min(100, (int) (completedQuizzes * 100 / totalQuizzes));

        List<DashboardResponse.LeaderboardEntry> leaders = gameStates.findTop10ByOrderByScoreDesc().stream()
                .filter(item -> item.getUser() != null)
                .limit(5)
                .map(item -> new DashboardResponse.LeaderboardEntry(item.getUser().getName(), item.getScore()))
                .toList();

        return new DashboardResponse(
                user.getName(),
                game == null ? 0 : game.getScore(),
                game == null ? 0 : game.getLives(),
                new DashboardResponse.Progress(progress.testsTaken(), progress.lessonsCompleted(),
                        progress.accuracyPercent(), progress.streakDays(), progress.wordsToday(),
                        progress.dailyGoal(), progress.goalPercent()),
                new DashboardResponse.StudyPlan(plan.level(), plan.lessonTitle(), plan.lessonId(),
                        plan.quizId(), plan.reason(), plan.wordsRemaining()),
                completedQuizzes,
                totalQuizzes,
                courseProgress,
                csrfToken == null ? "" : csrfToken.getToken(),
                leaders);
    }
}
