package org.example.quadlingo.controller;

import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.quadlingo.GameState;
import org.example.quadlingo.PlacementQuestion;
import org.example.quadlingo.SentenceExercise;
import org.example.quadlingo.User;
import org.example.quadlingo.repository.GameStateRepository;
import org.example.quadlingo.repository.PlacementQuestionRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.repository.SentenceExerciseRepository;
import org.example.quadlingo.service.PlacementResult;
import org.example.quadlingo.service.PlacementTestService;
import org.example.quadlingo.service.TutorService;
import org.example.quadlingo.service.UnfinishedQuiz;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@RestController
@SecurityRequirement(name = "sessionCookie")
public class AdditionalPagesApiController {
    private final UserService users;
    private final SentenceExerciseRepository exercises;
    private final PlacementQuestionRepository placementQuestions;
    private final PlacementTestService placement;
    private final TutorService tutor;
    private final GameStateRepository gameStates;
    private final QuizAttemptRepository attempts;
    private final QuizRepository quizzes;

    public AdditionalPagesApiController(UserService users, SentenceExerciseRepository exercises,
            PlacementQuestionRepository placementQuestions, PlacementTestService placement, TutorService tutor,
            GameStateRepository gameStates, QuizAttemptRepository attempts, QuizRepository quizzes) {
        this.users = users; this.exercises = exercises; this.placementQuestions = placementQuestions;
        this.placement = placement; this.tutor = tutor; this.gameStates = gameStates;
        this.attempts = attempts; this.quizzes = quizzes;
    }

    @GetMapping("/api/sentence-practice")
    public Object sentenceExercise(@RequestParam(required = false) Long id,
            @RequestParam(required = false) String level, HttpServletRequest request) {
        requireUser();
        List<SentenceExercise> available = level == null || level.isBlank() ? exercises.findAll() : exercises.findByLevel(level.toUpperCase(Locale.ROOT));
        if (available.isEmpty()) available = exercises.findAll();
        if (available.isEmpty()) return Map.of("available", false, "csrfToken", csrf(request));
        SentenceExercise exercise = available.get(new Random().nextInt(available.size()));
        if (id != null) exercise = exercises.findById(id).filter(item -> level == null || item.getLevel().equalsIgnoreCase(level)).orElse(exercise);
        List<String> tokens = new ArrayList<>(List.of(exercise.getKazakhSentence().trim().split("\\s+")));
        Collections.shuffle(tokens);
        return Map.of("available", true, "exercise", sentenceView(exercise), "tokens", tokens, "csrfToken", csrf(request));
    }

    @PostMapping("/api/sentence-practice/check")
    @SecurityRequirement(name = "csrfToken")
    public Object checkSentence(@RequestBody SentenceAnswer body, HttpServletRequest request) {
        requireUser();
        if (body == null || body.exerciseId() == null || body.answer() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select words to build a sentence first.");
        SentenceExercise exercise = exercises.findById(body.exerciseId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean correct = normalize(exercise.getKazakhSentence()).equals(normalize(body.answer()));
        return Map.of("correct", correct, "answer", body.answer(), "expected", exercise.getKazakhSentence(),
                "exercise", sentenceView(exercise), "csrfToken", csrf(request));
    }

    @GetMapping("/api/assistant")
    public Object assistant(HttpServletRequest request) { requireUser(); return Map.of("csrfToken", csrf(request)); }

    @PostMapping("/api/assistant/ask")
    @SecurityRequirement(name = "csrfToken")
    public Object askTutor(@RequestBody TutorQuestion body, HttpServletRequest request) {
        requireUser();
        try {
            String answer = tutor.ask(body == null ? null : body.question());
            return Map.of("question", body.question(), "answer", answer, "csrfToken", csrf(request));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }

    @GetMapping("/api/placement")
    public Object placement(HttpServletRequest request) {
        User user = requireUser();
        return Map.of("recommendedLevel", Objects.toString(user.getRecommendedLevel(), ""),
                "placementScore", user.getPlacementScore() == null ? -1 : user.getPlacementScore(),
                "questions", placementQuestions.findAllByOrderByQuestionOrderAsc().stream().map(this::placementView).toList(),
                "csrfToken", csrf(request));
    }

    @PostMapping("/api/placement/submit")
    @SecurityRequirement(name = "csrfToken")
    public Object submitPlacement(@RequestBody PlacementSubmission body, HttpServletRequest request) {
        User user = requireUser();
        Map<String, String> answers = body == null || body.answers() == null ? Map.of() : body.answers();
        PlacementResult result = placement.submit(user.getId(), answers);
        return Map.of("score", result.score(), "total", result.total(), "level", result.level(), "csrfToken", csrf(request));
    }

    @GetMapping("/api/leaderboard")
    public Object leaderboard(HttpServletRequest request) {
        User current = requireUser();
        List<Map<String, Object>> players = new ArrayList<>();
        int rank = 0;
        for (GameState state : gameStates.findTop10ByOrderByScoreDesc()) {
            if (state.getUser() == null) continue;
            rank++;
            players.add(Map.of("rank", rank, "name", state.getUser().getName(), "score", state.getScore(),
                    "level", Objects.toString(state.getUser().getRecommendedLevel(), "A1"),
                    "you", state.getUser().getId().equals(current.getId())));
        }
        return Map.of("players", players, "csrfToken", csrf(request));
    }

    @GetMapping("/api/certificate")
    public Object certificate(HttpServletRequest request) {
        User user = requireUser();
        long total = quizzes.count();
        long completed = attempts.countCompletedQuizzesByUserId(user.getId());
        List<UnfinishedQuiz> unfinished = quizzes.findUnfinishedQuizzesForUser(user.getId());
        return Map.of("name", user.getName(), "completedQuizzes", completed, "totalQuizzes", total,
                "eligible", total > 0 && completed >= total, "issuedOn", LocalDate.now().toString(),
                "unfinishedQuizzes", unfinished.stream().map(q -> Map.of("id", q.id(), "title", q.title(), "lessonTitle", q.lessonTitle())).toList(),
                "csrfToken", csrf(request));
    }

    private Map<String, Object> sentenceView(SentenceExercise exercise) {
        return Map.of("id", exercise.getId(), "level", exercise.getLevel(), "topic", exercise.getTopic(),
                "englishPrompt", exercise.getEnglishPrompt(), "kazakhSentence", exercise.getKazakhSentence());
    }

    private Map<String, Object> placementView(PlacementQuestion question) {
        return Map.of("id", question.getId(), "order", question.getQuestionOrder(), "prompt", question.getPrompt(),
                "options", List.of(question.getOption1(), question.getOption2(), question.getOption3(), question.getOption4()));
    }

    private String normalize(String value) { return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT); }
    private String csrf(HttpServletRequest request) { CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName()); return token == null ? "" : token.getToken(); }
    private User requireUser() { User user = users.getCurrentUser(); if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED); return user; }

    public record SentenceAnswer(Long exerciseId, String answer) { }
    public record TutorQuestion(String question) { }
    public record PlacementSubmission(Map<String, String> answers) { }
}
