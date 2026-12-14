package org.example.quadlingo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grammar_lesson_progress", uniqueConstraints =
        @UniqueConstraint(name = "ux_grammar_progress_user_lesson", columnNames = {"user_id", "lesson_id"}))
public class GrammarLessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private GrammarLesson lesson;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "best_score", nullable = false)
    private int bestScore;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "last_attempt_at", nullable = false)
    private LocalDateTime lastAttemptAt;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public GrammarLesson getLesson() { return lesson; }
    public void setLesson(GrammarLesson lesson) { this.lesson = lesson; }
    public int getAttemptCount() { return attemptCount; }
    public void setAttemptCount(int attemptCount) { this.attemptCount = attemptCount; }
    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public LocalDateTime getLastAttemptAt() { return lastAttemptAt; }
    public void setLastAttemptAt(LocalDateTime lastAttemptAt) { this.lastAttemptAt = lastAttemptAt; }
}
