package org.example.quadlingo.controller;

import java.util.List;

public record DashboardResponse(String learnerName, int score, int lives, Progress progress,
                                StudyPlan studyPlan, long completedQuizzes, long totalQuizzes,
                                int courseProgress, String csrfToken, List<LeaderboardEntry> topPlayers) {
    public record Progress(int testsTaken, int lessonsCompleted, int accuracyPercent,
                           int streakDays, int wordsToday, int dailyGoal, int goalPercent) { }

    public record StudyPlan(String level, String lessonTitle, Integer lessonId, Integer quizId,
                            String reason, int wordsRemaining) { }

    public record LeaderboardEntry(String name, int score) { }
}
