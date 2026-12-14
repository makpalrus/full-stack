package org.example.quadlingo.service;

import java.time.LocalDateTime;
import java.util.List;

public record AttemptView(Long id, String quizTitle, String lessonTitle, int correctAnswers,
                          int totalQuestions, int accuracy, LocalDateTime completedAt,
                          List<AnswerView> answers) {
    public record AnswerView(String question, String selectedAnswer, String correctAnswer, boolean correct) { }
}
