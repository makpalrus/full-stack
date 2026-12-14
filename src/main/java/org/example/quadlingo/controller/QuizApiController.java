package org.example.quadlingo.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.example.quadlingo.*;
import org.example.quadlingo.repository.QuestionRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.service.GameService;
import org.example.quadlingo.service.LearningService;
import org.example.quadlingo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/learn/quizzes")
@SecurityRequirement(name = "sessionCookie")
public class QuizApiController {
    private final UserService users;
    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final QuizAttemptRepository attempts;
    private final LearningService learning;
    private final GameService games;

    public QuizApiController(UserService users, QuizRepository quizzes, QuestionRepository questions,
            QuizAttemptRepository attempts, LearningService learning, GameService games) {
        this.users = users; this.quizzes = quizzes; this.questions = questions; this.attempts = attempts;
        this.learning = learning; this.games = games;
    }

    @GetMapping("/{quizId}/start")
    public Object start(@PathVariable Integer quizId, HttpServletRequest request) {
        User user = requireLearner();
        Quiz quiz = quizzes.findById(quizId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found."));
        List<Question> quizQuestions = questions.findByQuizOrderByIdAsc(quiz);
        GameState state = games.getGameState(user);
        if (quizQuestions.isEmpty()) return Map.of("canStart", false, "message", "This quiz has no questions yet.", "lives", state.getLives(), "csrfToken", csrf(request));
        if (state.getLives() <= 0) return Map.of("canStart", false, "message", "You have no lives. Wait for a life to restore or play the Coin Challenge.", "lives", state.getLives(), "coinChallenge", true, "csrfToken", csrf(request));
        QuizAttempt attempt = learning.startAttempt(user, quiz, quizQuestions.size());
        return view(quiz, attempt, quizQuestions, state, request, quizQuestions.get(0), false, false);
    }

    @PostMapping("/{quizId}/answer")
    @SecurityRequirement(name = "csrfToken")
    public Object answer(@PathVariable Integer quizId, @RequestBody AnswerRequest body, HttpServletRequest request) {
        User user = requireLearner();
        if (body == null || body.attemptId() == null || body.questionIndex() == null || body.selectedOption() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an answer before continuing.");
        QuizAttempt attempt = attempts.findOwnedAttempt(body.attemptId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz attempt not found."));
        if (!attempt.getQuiz().getId().equals(quizId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This attempt does not belong to the selected quiz.");
        Quiz quiz = attempt.getQuiz();
        List<Question> quizQuestions = questions.findByQuizOrderByIdAsc(quiz);
        int index = body.questionIndex();
        if (index < 0 || index >= quizQuestions.size() || attempt.getAnswers().size() != index)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This quiz answer is out of order or was already submitted.");
        if (body.selectedOption() < 1 || body.selectedOption() > 4)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select one of the four answer choices.");
        if (games.getGameState(user).getLives() <= 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "You have no lives remaining.");

        Question question = quizQuestions.get(index);
        boolean correct;
        try {
            correct = learning.recordQuizAnswer(attempt.getId(), user, index, question, body.selectedOption());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        games.checkQuizAnswer(user, correct);
        GameState state = games.getGameState(user);
        boolean lostAllLives = state.getLives() <= 0;
        boolean reachedEnd = index + 1 >= quizQuestions.size();
        boolean finished = lostAllLives || reachedEnd;
        if (finished) {
            learning.completeAttempt(attempt.getId(), user);
            if (reachedEnd && !lostAllLives) games.incrementQuizzesCompleted(user);
        }
        QuizAttempt updatedAttempt = attempts.findOwnedAttempt(attempt.getId(), user.getId()).orElseThrow();
        Question next = finished ? null : quizQuestions.get(index + 1);
        return view(quiz, updatedAttempt, quizQuestions, state, request, next, finished, lostAllLives,
                correct, option(question, body.selectedOption()), option(question, question.getCorrectOption()),
                finished ? index : index + 1);
    }

    private Map<String, Object> view(Quiz quiz, QuizAttempt attempt, List<Question> questions, GameState state,
            HttpServletRequest request, Question current, boolean finished, boolean lostAllLives) {
        return view(quiz, attempt, questions, state, request, current, finished, lostAllLives, null, null, null,
                attempt.getAnswers().size());
    }

    private Map<String, Object> view(Quiz quiz, QuizAttempt attempt, List<Question> questions, GameState state,
            HttpServletRequest request, Question current, boolean finished, boolean lostAllLives,
            Boolean lastCorrect, String selectedAnswer, String correctAnswer, int questionIndex) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("quizId", quiz.getId()); result.put("title", quiz.getTitle()); result.put("lessonTitle", quiz.getLesson().getTitle());
        result.put("canStart", true);
        result.put("attemptId", attempt.getId()); result.put("questionIndex", questionIndex); result.put("total", questions.size());
        result.put("correctAnswers", attempt.getCorrectAnswers()); result.put("score", state.getScore()); result.put("lives", state.getLives());
        result.put("finished", finished); result.put("lostAllLives", lostAllLives); result.put("lastCorrect", lastCorrect);
        result.put("selectedAnswer", selectedAnswer); result.put("correctAnswer", correctAnswer);
        result.put("question", questionView(current));
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        result.put("csrfToken", token == null ? "" : token.getToken());
        return result;
    }

    private Object questionView(Question question) {
        if (question == null) return Map.of();
        return Map.of("id", question.getId(), "text", question.getText(), "options", List.of(
                question.getOption1(), question.getOption2(), question.getOption3(), question.getOption4()));
    }

    private String option(Question question, int number) {
        return switch (number) {
            case 1 -> question.getOption1();
            case 2 -> question.getOption2();
            case 3 -> question.getOption3();
            case 4 -> question.getOption4();
            default -> "";
        };
    }

    private User requireLearner() {
        User user = users.getCurrentUser();
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (users.isAdmin()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    private String csrf(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return token == null ? "" : token.getToken();
    }

    public record AnswerRequest(Long attemptId, Integer questionIndex, Integer selectedOption) { }
}
