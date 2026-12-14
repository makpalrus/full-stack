package org.example.quadlingo.service;

import org.example.quadlingo.*;
import org.example.quadlingo.repository.DailyStudyActivityRepository;
import org.example.quadlingo.repository.QuizAttemptRepository;
import org.example.quadlingo.repository.WordRepository;
import org.example.quadlingo.repository.WordReviewRepository;
import org.example.quadlingo.repository.UserRepository;
import org.example.quadlingo.repository.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class LearningService {
    private final QuizAttemptRepository attempts;
    private final WordReviewRepository reviews;
    private final DailyStudyActivityRepository activities;
    private final WordRepository words;
    private final UserRepository users;
    private final LessonRepository lessons;

    public LearningService(QuizAttemptRepository attempts, WordReviewRepository reviews,
                           DailyStudyActivityRepository activities, WordRepository words, UserRepository users,
                           LessonRepository lessons) {
        this.attempts = attempts;
        this.reviews = reviews;
        this.activities = activities;
        this.words = words;
        this.users = users;
        this.lessons = lessons;
    }

    @Transactional
    public QuizAttempt startAttempt(User user, Quiz quiz, int totalQuestions) {
        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setTotalQuestions(totalQuestions);
        return attempts.save(attempt);
    }

    @Transactional
    public boolean recordQuizAnswer(Long attemptId, User user, int questionOrder, Question question, int selectedOption) {
        QuizAttempt attempt = attempts.findOwnedAttempt(attemptId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Quiz attempt was not found."));
        if (attempt.getCompletedAt() != null || attempt.getAnswers().size() != questionOrder)
            throw new IllegalArgumentException("This quiz answer was already submitted or is out of order.");
        if (selectedOption < 0 || selectedOption > 4)
            throw new IllegalArgumentException("Invalid answer option.");

        boolean correct = selectedOption == question.getCorrectOption();
        QuizAttemptAnswer answer = new QuizAttemptAnswer();
        answer.setQuestionOrder(questionOrder);
        answer.setQuestionText(question.getText());
        answer.setSelectedAnswer(optionText(question, selectedOption));
        answer.setCorrectAnswer(optionText(question, question.getCorrectOption()));
        answer.setCorrect(correct);
        attempt.addAnswer(answer);
        if (correct) attempt.setCorrectAnswers(attempt.getCorrectAnswers() + 1);
        attempts.save(attempt);
        return correct;
    }

    @Transactional
    public void completeAttempt(Long attemptId, User user) {
        QuizAttempt attempt = attempts.findOwnedAttempt(attemptId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Quiz attempt was not found."));
        if (attempt.getCompletedAt() == null) {
            attempt.setTotalQuestions(Math.min(attempt.getTotalQuestions(), attempt.getAnswers().size()));
            attempt.setCompletedAt(LocalDateTime.now());
            attempts.save(attempt);
            DailyStudyActivity activity = activityFor(user);
            activity.setQuizzesCompleted(activity.getQuizzesCompleted() + 1);
            activities.save(activity);
        }
    }

    @Transactional
    public void recordWordAnswer(User user, Word word, boolean correct) {
        WordReview review = reviews.findByUser_IdAndWord_Id(user.getId(), word.getId()).orElseGet(() -> {
            WordReview created = new WordReview();
            created.setUser(user);
            created.setWord(word);
            return created;
        });
        review.setLastAnswerCorrect(correct);
        if (correct) {
            int repetitions = review.getRepetitions() + 1;
            int interval = review.getIntervalDays() == 0 ? 1 : Math.min(30, review.getIntervalDays() * 2);
            review.setRepetitions(repetitions);
            review.setIntervalDays(interval);
            review.setNextReviewAt(LocalDateTime.now().plusDays(interval));
            DailyStudyActivity activity = activityFor(user);
            activity.setWordsLearned(activity.getWordsLearned() + 1);
            activities.save(activity);
        } else {
            review.setRepetitions(0);
            review.setIntervalDays(0);
            review.setNextReviewAt(LocalDateTime.now().plusMinutes(10));
        }
        reviews.save(review);
    }

    @Transactional
    public List<WordReview> getDueReviews(User user) {
        List<WordReview> due = reviews.findDue(user.getId(), LocalDateTime.now());
        if (due.isEmpty()) {
            for (Word word : words.findAll()) {
                if (!reviews.existsByUser_IdAndWord_Id(user.getId(), word.getId())) {
                    WordReview first = new WordReview();
                    first.setUser(user);
                    first.setWord(word);
                    first.setNextReviewAt(LocalDateTime.now());
                    reviews.save(first);
                    break;
                }
            }
            due = reviews.findDue(user.getId(), LocalDateTime.now());
        }
        return due;
    }

    @Transactional
    public void answerReview(User user, Long reviewId, boolean remembered) {
        WordReview review = reviews.findById(reviewId)
                .filter(item -> item.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Review card was not found."));
        recordWordAnswer(user, review.getWord(), remembered);
    }

    @Transactional(readOnly = true)
    public ProgressSummary getProgress(User user) {
        List<QuizAttempt> history = attempts.findCompletedHistory(user.getId());
        int totalCorrect = history.stream().mapToInt(QuizAttempt::getCorrectAnswers).sum();
        int totalQuestions = history.stream().mapToInt(QuizAttempt::getTotalQuestions).sum();
        int accuracy = totalQuestions == 0 ? 0 : Math.round(totalCorrect * 100f / totalQuestions);

        Map<String, int[]> topicResults = new LinkedHashMap<>();
        for (QuizAttempt attempt : history) {
            String topic = attempt.getQuiz().getLesson().getTitle();
            int[] counts = topicResults.computeIfAbsent(topic, ignored -> new int[2]);
            counts[0] += attempt.getCorrectAnswers();
            counts[1] += attempt.getTotalQuestions();
        }
        String weakTopic = topicResults.entrySet().stream()
                .filter(entry -> entry.getValue()[1] > 0)
                .min(Comparator.comparingDouble(entry -> entry.getValue()[0] / (double) entry.getValue()[1]))
                .map(Map.Entry::getKey).orElse(null);

        List<AttemptView> views = history.stream().limit(10).map(attempt -> {
            List<AttemptView.AnswerView> answerViews = attempt.getAnswers().stream()
                    .map(answer -> new AttemptView.AnswerView(answer.getQuestionText(), answer.getSelectedAnswer(),
                            answer.getCorrectAnswer(), answer.isCorrect())).toList();
            int attemptAccuracy = attempt.getTotalQuestions() == 0 ? 0
                    : Math.round(attempt.getCorrectAnswers() * 100f / attempt.getTotalQuestions());
            return new AttemptView(attempt.getId(), attempt.getQuiz().getTitle(), attempt.getQuiz().getLesson().getTitle(),
                    attempt.getCorrectAnswers(), attempt.getTotalQuestions(), attemptAccuracy,
                    attempt.getCompletedAt(), answerViews);
        }).toList();

        LocalDate today = LocalDate.now();
        List<DailyStudyActivity> recentDays = activities.findTop60ByUser_IdOrderByActivityDateDesc(user.getId());
        int streak = calculateStreak(recentDays, today);
        int todayWords = recentDays.stream().filter(day -> today.equals(day.getActivityDate()))
                .mapToInt(DailyStudyActivity::getWordsLearned).findFirst().orElse(0);
        int completedLessons = (int) history.stream().map(attempt -> attempt.getQuiz().getLesson().getId()).distinct().count();
        return new ProgressSummary(history.size(), completedLessons, totalCorrect, totalQuestions, accuracy, streak,
                todayWords, user.getDailyWordGoal(), weakTopic, views);
    }

    @Transactional(readOnly = true)
    public DailyStudyPlan getDailyStudyPlan(User user) {
        ProgressSummary progress = getProgress(user);
        String level = user.getRecommendedLevel();
        if (level == null || !Set.of("A1", "A2", "B1", "B2", "C1").contains(level.toUpperCase())) level = "A1";
        level = level.toUpperCase();

        List<Lesson> allLessons = lessons.findAllWithQuizzes();
        Lesson chosen = null;
        if (progress.weakTopic() != null) {
            chosen = allLessons.stream().filter(lesson -> lesson.getTitle().equalsIgnoreCase(progress.weakTopic()))
                    .findFirst().orElse(null);
        }
        if (chosen == null) chosen = allLessons.stream().filter(lesson -> lesson.getQuizzes() != null && !lesson.getQuizzes().isEmpty())
                .findFirst().orElse(null);

        Quiz nextQuiz = chosen == null || chosen.getQuizzes() == null || chosen.getQuizzes().isEmpty()
                ? null : chosen.getQuizzes().get(0);
        List<Word> suggestedWords = words.findVocabulary(level, null).stream().limit(5).toList();
        String reason = progress.weakTopic() == null
                ? "Your current level is " + level + ". Start with this lesson and its vocabulary."
                : "Your quiz results show that " + progress.weakTopic() + " needs more practice.";
        return new DailyStudyPlan(level, chosen == null ? null : chosen.getTitle(),
                chosen == null ? null : chosen.getId(), nextQuiz == null ? null : nextQuiz.getId(),
                suggestedWords, reason, Math.max(0, progress.dailyGoal() - progress.wordsToday()));
    }

    @Transactional
    public void updateDailyGoal(User user, int goal) {
        if (goal < 1 || goal > 100) throw new IllegalArgumentException("Daily goal must be between 1 and 100 words.");
        User savedUser = users.findById(user.getId()).orElseThrow();
        savedUser.setDailyWordGoal(goal);
    }

    private DailyStudyActivity activityFor(User user) {
        return activities.findByUser_IdAndActivityDate(user.getId(), LocalDate.now()).orElseGet(() -> {
            DailyStudyActivity activity = new DailyStudyActivity();
            activity.setUser(user);
            activity.setActivityDate(LocalDate.now());
            return activity;
        });
    }

    private int calculateStreak(List<DailyStudyActivity> days, LocalDate today) {
        Set<LocalDate> activeDates = new HashSet<>();
        for (DailyStudyActivity day : days) {
            if (day.getWordsLearned() > 0 || day.getQuizzesCompleted() > 0) activeDates.add(day.getActivityDate());
        }
        LocalDate cursor = activeDates.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (activeDates.contains(cursor)) { streak++; cursor = cursor.minusDays(1); }
        return streak;
    }

    private String optionText(Question question, int option) {
        return switch (option) {
            case 1 -> question.getOption1();
            case 2 -> question.getOption2();
            case 3 -> question.getOption3();
            case 4 -> question.getOption4();
            default -> "No answer";
        };
    }
}
