package org.example.quadlingo.controller;

import org.example.quadlingo.*;
import org.example.quadlingo.service.LessonService;
import org.example.quadlingo.service.GameService;
import org.example.quadlingo.service.QuestionService;
import org.example.quadlingo.service.QuizService;
import org.example.quadlingo.service.UserService;
import org.example.quadlingo.repository.GameStateRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/learn")
public class LessonController {

    private static final Logger log = LoggerFactory.getLogger(LessonController.class);

    @Autowired
    private LessonService lessonService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private UserService userService;

    @Autowired
    private GameService gameService;

    @Autowired
    private org.example.quadlingo.service.LearningService learningService;

    @Autowired
    private GameStateRepository gameStateRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizRepository quizRepository;

    @GetMapping
    public String learn(Model model) {
        log.info("Handling /learn request");
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                log.info("No authenticated user found, redirecting to login");
                return "redirect:/login";
            }
            log.info("Authenticated user: {}", currentUser.getEmail() != null ? currentUser.getEmail() : "email not available");
            boolean isAdmin = userService.isAdmin();
            model.addAttribute("isAdmin", isAdmin);

            if (!isAdmin) return "forward:/react/lessons.html";
            return "forward:/react/admin-learning.html";
        } catch (Exception e) {
            log.error("Error processing /learn request", e);
            model.addAttribute("error", "An unexpected error occurred: " + e.getMessage());
            return userService.isAdmin() ? "forward:/react/admin-learning.html" : "forward:/react/lessons.html";
        }
    }

    @GetMapping("/dashboard")
    public String learnerDashboard() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) return "redirect:/login";
        if (userService.isAdmin()) return "redirect:/admin/profile";
        return "forward:/react/index.html";
    }

    @PostMapping("/add")
    public String addLesson(@RequestParam String title, @RequestParam String description, @RequestParam String content, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            lessonService.addLesson(title, description, content);
        } catch (Exception e) {
            log.error("Error adding lesson", e);
            model.addAttribute("error", "Failed to add lesson: " + e.getMessage());
            model.addAttribute("lessons", lessonService.getAllLessons());
            return "learn";
        }
        return "redirect:/learn";
    }

    @GetMapping("/edit")
    public String editLesson(@RequestParam Integer id, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        return "forward:/react/admin-learning.html";
    }

    @PostMapping("/edit")
    public String updateLesson(@RequestParam Integer id, @RequestParam String title, @RequestParam String description, @RequestParam String content, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            lessonService.updateLesson(id, title, description, content);
        } catch (Exception e) {
            log.error("Error updating lesson", e);
            model.addAttribute("error", "Failed to update lesson: " + e.getMessage());
            model.addAttribute("editLesson", lessonService.getLessonById(id).orElse(null));
            model.addAttribute("lessons", lessonService.getAllLessons());
            return "learn";
        }
        return "redirect:/learn";
    }

    @PostMapping("/delete")
    public String deleteLesson(@RequestParam Integer id) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            lessonService.deleteLesson(id);
        } catch (Exception e) {
            log.error("Error deleting lesson", e);
        }
        return "redirect:/learn";
    }

    @GetMapping("/quiz/manage")
    public String manageQuiz(@RequestParam Integer lessonId, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        return "forward:/react/admin-learning.html";
    }

    @PostMapping("/quiz/add")
    public String addQuiz(@RequestParam Integer lessonId, @RequestParam String quizTitle,
                          @RequestParam Map<String, String> allParams, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            var lessonOptional = lessonService.getLessonById(lessonId);
            if (lessonOptional.isEmpty()) {
                model.addAttribute("error", "Lesson not found");
                model.addAttribute("lessons", lessonService.getAllLessons());
                model.addAttribute("isAdmin", userService.isAdmin());
                return "learn";
            }
            if (quizTitle == null || quizTitle.trim().isEmpty()) {
                model.addAttribute("error", "Quiz title cannot be empty");
                model.addAttribute("lesson", lessonOptional.get());
                model.addAttribute("isAdmin", userService.isAdmin());
                return "quiz_management";
            }
            Quiz quiz = new Quiz(quizTitle, lessonOptional.get());
            List<Question> questions = new ArrayList<>();
            int questionIndex = 0;
            while (allParams.containsKey("questions[" + questionIndex + "].text")) {
                String text = allParams.get("questions[" + questionIndex + "].text");
                String option1 = allParams.get("questions[" + questionIndex + "].option1");
                String option2 = allParams.get("questions[" + questionIndex + "].option2");
                String option3 = allParams.get("questions[" + questionIndex + "].option3");
                String option4 = allParams.get("questions[" + questionIndex + "].option4");
                String correctStr = allParams.get("questions[" + questionIndex + "].correct");

                if (text != null && option1 != null && option2 != null && option3 != null && option4 != null && correctStr != null) {
                    Integer correctOption = Integer.parseInt(correctStr);
                    if (correctOption >= 1 && correctOption <= 4) {
                        Question question = new Question(text, option1, option2, option3, option4, correctOption, quiz);
                        questions.add(question);
                    } else {
                        throw new IllegalArgumentException("Invalid correct option value for question " + (questionIndex + 1));
                    }
                } else {
                    throw new IllegalArgumentException("Missing required fields for question " + (questionIndex + 1));
                }
                questionIndex++;
            }
            quiz.setQuestions(questions);
            quizService.addQuiz(quiz);

            return "redirect:/learn/quiz/manage?lessonId=" + lessonId;
        } catch (Exception e) {
            model.addAttribute("error", "Failed to add quiz: " + e.getMessage());
            model.addAttribute("lesson", lessonService.getLessonById(lessonId).orElse(null));
            model.addAttribute("isAdmin", userService.isAdmin());
            return "quiz_management";
        }
    }

    @GetMapping("/quiz/edit")
    public String showEditQuizForm(@RequestParam Integer id, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        return "forward:/react/admin-learning.html";
    }

    @PostMapping("/quiz/edit")
    public String editQuiz(@RequestParam Integer id, @RequestParam String quizTitle,
                           @RequestParam Map<String, String> allParams, Model model) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            var quizOptional = quizService.getQuizById(id);
            if (quizOptional.isEmpty()) {
                model.addAttribute("error", "Quiz not found");
                model.addAttribute("editQuiz", quizService.getQuizById(id).orElse(null));
                model.addAttribute("lesson", quizService.getQuizById(id).get().getLesson());
                model.addAttribute("isAdmin", userService.isAdmin());
                return "quiz_management";
            }
            if (quizTitle == null || quizTitle.trim().isEmpty()) {
                model.addAttribute("error", "Quiz title cannot be empty");
                model.addAttribute("editQuiz", quizService.getQuizById(id).orElse(null));
                model.addAttribute("lesson", quizService.getQuizById(id).get().getLesson());
                model.addAttribute("isAdmin", userService.isAdmin());
                return "quiz_management";
            }
            quizService.updateQuiz(id, quizTitle);
            List<Map<String, String>> questions = new ArrayList<>();
            int questionIndex = 1;
            while (allParams.containsKey("questions[" + questionIndex + "].text")) {
                Map<String, String> question = new HashMap<>();
                question.put("id", allParams.get("questions[" + questionIndex + "].id"));
                question.put("text", allParams.get("questions[" + questionIndex + "].text"));
                question.put("option1", allParams.get("questions[" + questionIndex + "].option1"));
                question.put("option2", allParams.get("questions[" + questionIndex + "].option2"));
                question.put("option3", allParams.get("questions[" + questionIndex + "].option3"));
                question.put("option4", allParams.get("questions[" + questionIndex + "].option4"));
                question.put("correct", allParams.get("questions[" + questionIndex + "].correct"));
                questions.add(question);
                questionIndex++;
            }
            var existingQuestions = questionService.getQuestionsByQuiz(quizOptional.get());
            List<Integer> submittedQuestionIds = new ArrayList<>();
            for (Map<String, String> question : questions) {
                String text = question.get("text");
                String option1 = question.get("option1");
                String option2 = question.get("option2");
                String option3 = question.get("option3");
                String option4 = question.get("option4");
                Integer correct = Integer.parseInt(question.get("correct"));
                String idStr = question.get("id");

                if (idStr != null && !idStr.isEmpty()) {
                    Integer questionId = Integer.parseInt(idStr);
                    submittedQuestionIds.add(questionId);
                    questionService.updateQuestion(questionId, text, option1, option2, option3, option4, correct);
                } else {
                    questionService.addQuestion(text, option1, option2, option3, option4, correct, quizOptional.get());
                }
            }
            for (var existingQuestion : existingQuestions) {
                if (!submittedQuestionIds.contains(existingQuestion.getId())) {
                    questionService.deleteQuestion(existingQuestion.getId());
                }
            }

            return "redirect:/learn/quiz/manage?lessonId=" + quizOptional.get().getLesson().getId();
        } catch (Exception e) {
            model.addAttribute("error", "Failed to edit quiz: " + e.getMessage());
            model.addAttribute("editQuiz", quizService.getQuizById(id).orElse(null));
            model.addAttribute("lesson", quizService.getQuizById(id).get().getLesson());
            model.addAttribute("isAdmin", userService.isAdmin());
            return "quiz_management";
        }
    }

    @PostMapping("/quiz/delete")
    public String deleteQuiz(@RequestParam Integer id) {
        if (!userService.isAdmin()) {
            return "redirect:/learn";
        }
        try {
            quizService.deleteQuiz(id);
        } catch (Exception e) {
            log.error("Error deleting quiz", e);
        }
        return "redirect:/learn";
    }

    @GetMapping("/quiz/take")
    public String takeQuiz(@RequestParam Integer id, Model model) {
        if (userService.getCurrentUser() == null) return "redirect:/login";
        if (userService.isAdmin()) return "redirect:/learn";
        return "forward:/react/quiz.html";
    }

    @PostMapping("/quiz/next")
    public String nextQuestion(@RequestParam Integer quizId, @RequestParam Long attemptId,
                               @RequestParam Integer currentQuestionIndex, @RequestParam Map<String, String> allParams, Model model) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                log.info("No authenticated user found, redirecting to login");
                return "redirect:/login";
            }

            Quiz quiz = quizService.getQuizById(quizId).orElse(null);
            if (quiz == null) {
                log.warn("Quiz with id {} not found", quizId);
                model.addAttribute("error", "Quiz not found.");
                return "redirect:/learn";
            }

            List<Question> questions = questionService.getQuestionsByQuiz(quiz);
            if (questions == null || questions.isEmpty()) {
                log.warn("No questions found for quiz id {}", quizId);
                model.addAttribute("error", "No questions available for this quiz.");
                return "redirect:/learn";
            }

            if (currentQuestionIndex < 0 || currentQuestionIndex >= questions.size()) {
                log.warn("Invalid currentQuestionIndex: {}, redirecting to learn", currentQuestionIndex);
                model.addAttribute("error", "Invalid quiz state.");
                return "redirect:/learn";
            }

            Question currentQuestion = questions.get(currentQuestionIndex);
            String answerKey = "answer_" + currentQuestion.getId();
            String answer = allParams.get(answerKey);

            int selectedOption = 0;
            if (answer != null && !answer.isEmpty()) {
                try {
                    selectedOption = Integer.parseInt(answer);
                } catch (NumberFormatException e) {
                    log.warn("Invalid answer format for question id {}: {}", currentQuestion.getId(), answer);
                }
            } else {
                log.warn("No answer selected for question id {}", currentQuestion.getId());
            }

            boolean isCorrect = learningService.recordQuizAnswer(attemptId, currentUser, currentQuestionIndex,
                    currentQuestion, selectedOption);

            gameService.checkQuizAnswer(currentUser, isCorrect);
            GameState gameState = gameService.getGameState(currentUser);
            if (gameState == null) {
                log.error("Game state is null for user {}", currentUser.getEmail());
                model.addAttribute("error", "Failed to retrieve game state.");
                return "redirect:/learn";
            }

            if (!isCorrect && gameState.getLives() <= 0) {
                learningService.completeAttempt(attemptId, currentUser);
                log.info("User {} lost all lives during quiz, ending quiz", currentUser.getEmail());
                model.addAttribute("score", gameState.getScore());
                model.addAttribute("lives", 0);
                model.addAttribute("total", questions.size());
                model.addAttribute("currentQuestionIndex", null);
                model.addAttribute("error", "You have lost all lives. Please wait 5 minutes for one life to restore.");
                model.addAttribute("remainingSeconds", gameService.getRemainingSeconds(currentUser));
                model.addAttribute("quiz", quiz);
                return "quiz";
            }

            if (currentQuestionIndex + 1 < questions.size()) {
                log.debug("Moving to next question: {}/{}", currentQuestionIndex + 1, questions.size());
                model.addAttribute("quiz", quiz);
                model.addAttribute("questions", questions);
                model.addAttribute("currentQuestionIndex", currentQuestionIndex + 1);
                model.addAttribute("attemptId", attemptId);
                model.addAttribute("lives", gameState.getLives());
                model.addAttribute("score", gameState.getScore());
                model.addAttribute("total", questions.size());
                return "quiz";
            } else {
                learningService.completeAttempt(attemptId, currentUser);
                log.info("User {} completed quiz with score: {}, lives: {}", currentUser.getEmail(), gameState.getScore(), gameState.getLives());
                model.addAttribute("quiz", quiz);
                model.addAttribute("score", gameState.getScore());
                model.addAttribute("lives", gameState.getLives());
                model.addAttribute("total", questions.size());
                model.addAttribute("currentQuestionIndex", null);
                model.addAttribute("quizCompleted", true);
                gameService.incrementQuizzesCompleted(currentUser);

                return "quiz";
            }
        } catch (Exception e) {
            log.error("Error processing next question for quizId {}: {}", quizId, e.getMessage(), e);
            model.addAttribute("error", "An error occurred while processing the quiz: " + e.getMessage());
            return "quiz";
        }
    }
}
