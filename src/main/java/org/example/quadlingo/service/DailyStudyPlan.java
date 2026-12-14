package org.example.quadlingo.service;

import org.example.quadlingo.Word;

import java.util.List;

public record DailyStudyPlan(String level, String lessonTitle, Integer lessonId, Integer quizId,
                             List<Word> suggestedWords, String reason, int wordsRemaining) {
}
