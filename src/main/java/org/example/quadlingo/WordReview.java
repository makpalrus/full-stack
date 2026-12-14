package org.example.quadlingo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "word_reviews", uniqueConstraints =
        @UniqueConstraint(name = "ux_word_review_user_word", columnNames = {"user_id", "word_id"}))
public class WordReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;

    @Column(name = "next_review_at", nullable = false)
    private LocalDateTime nextReviewAt = LocalDateTime.now();

    @Column(name = "interval_days", nullable = false)
    private int intervalDays;

    @Column(nullable = false)
    private int repetitions;

    @Column(name = "last_answer_correct", nullable = false)
    private boolean lastAnswerCorrect;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Word getWord() { return word; }
    public void setWord(Word word) { this.word = word; }
    public LocalDateTime getNextReviewAt() { return nextReviewAt; }
    public void setNextReviewAt(LocalDateTime nextReviewAt) { this.nextReviewAt = nextReviewAt; }
    public int getIntervalDays() { return intervalDays; }
    public void setIntervalDays(int intervalDays) { this.intervalDays = intervalDays; }
    public int getRepetitions() { return repetitions; }
    public void setRepetitions(int repetitions) { this.repetitions = repetitions; }
    public boolean isLastAnswerCorrect() { return lastAnswerCorrect; }
    public void setLastAnswerCorrect(boolean lastAnswerCorrect) { this.lastAnswerCorrect = lastAnswerCorrect; }
}
