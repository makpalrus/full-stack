package org.example.quadlingo.service;

import org.example.quadlingo.GrammarLesson;
import org.example.quadlingo.GrammarLessonProgress;
import org.example.quadlingo.GrammarQuizQuestion;
import org.example.quadlingo.User;
import org.example.quadlingo.repository.GrammarLessonProgressRepository;
import org.example.quadlingo.repository.GrammarQuizQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GrammarLearningService {
    private static final int PASSING_SCORE = 4;
    private final GrammarQuizQuestionRepository questions;
    private final GrammarLessonProgressRepository progress;

    public GrammarLearningService(GrammarQuizQuestionRepository questions, GrammarLessonProgressRepository progress) {
        this.questions = questions;
        this.progress = progress;
    }

    public List<GrammarQuizQuestion> getQuestions(GrammarLesson lesson) {
        return questions.findAllByLessonOrderByQuestionOrderAsc(lesson);
    }

    public Map<Long, GrammarLessonProgress> getProgressByLesson(User user) {
        Map<Long, GrammarLessonProgress> result = new LinkedHashMap<>();
        for (GrammarLessonProgress item : progress.findAllByUser(user)) {
            result.put(item.getLesson().getId(), item);
        }
        return result;
    }

    @Transactional
    public QuizResult submitQuiz(User user, GrammarLesson lesson, Map<String, String> formValues) {
        List<GrammarQuizQuestion> lessonQuestions = getQuestions(lesson);
        Map<Long, Integer> answers = new LinkedHashMap<>();
        int score = 0;
        for (GrammarQuizQuestion question : lessonQuestions) {
            String rawAnswer = formValues.get("answer_" + question.getId());
            int answer = 0;
            try {
                if (rawAnswer != null) answer = Integer.parseInt(rawAnswer);
            } catch (NumberFormatException ignored) {
            }
            answers.put(question.getId(), answer);
            if (answer == question.getCorrectOption()) score++;
        }

        GrammarLessonProgress item = progress.findByUserAndLessonId(user, lesson.getId())
                .orElseGet(() -> {
                    GrammarLessonProgress fresh = new GrammarLessonProgress();
                    fresh.setUser(user);
                    fresh.setLesson(lesson);
                    return fresh;
                });
        item.setAttemptCount(item.getAttemptCount() + 1);
        item.setBestScore(Math.max(item.getBestScore(), score));
        item.setCompleted(item.isCompleted() || score >= PASSING_SCORE);
        item.setLastAttemptAt(LocalDateTime.now());
        progress.save(item);
        return new QuizResult(score, lessonQuestions.size(), score >= PASSING_SCORE, answers);
    }

    public record QuizResult(int score, int total, boolean passed, Map<Long, Integer> answers) { }
}
