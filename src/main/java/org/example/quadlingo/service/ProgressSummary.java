package org.example.quadlingo.service;

import java.util.List;

public record ProgressSummary(int testsTaken, int lessonsCompleted, int correctAnswers, int totalQuestions,
                              int accuracyPercent, int streakDays, int wordsToday,
                              int dailyGoal, String weakTopic, List<AttemptView> recentAttempts) {
    public int goalPercent() {
        return dailyGoal < 1 ? 0 : Math.min(100, wordsToday * 100 / dailyGoal);
    }
}
