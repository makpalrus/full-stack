package org.example.quadlingo.controller;

import org.example.quadlingo.service.AttemptView;

import java.util.List;

public record ProgressResponse(String learnerName, Summary progress, StudyPlan studyPlan, String csrfToken) {
    public record Summary(int testsTaken, int lessonsCompleted, int correctAnswers, int totalQuestions,
                          int accuracyPercent, int streakDays, int wordsToday, int dailyGoal,
                          int goalPercent, String weakTopic, List<AttemptView> recentAttempts) { }

    public record StudyPlan(String level, String lessonTitle, Integer lessonId, Integer quizId,
                            String reason, int wordsRemaining, List<SuggestedWord> suggestedWords) { }

    public record SuggestedWord(Long id, String kazakh, String english) { }
}
