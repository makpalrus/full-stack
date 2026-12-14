package org.example.quadlingo;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "daily_study_activity", uniqueConstraints =
        @UniqueConstraint(name = "ux_daily_activity_user_date", columnNames = {"user_id", "activity_date"}))
public class DailyStudyActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Column(name = "words_learned", nullable = false)
    private int wordsLearned;

    @Column(name = "quizzes_completed", nullable = false)
    private int quizzesCompleted;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }
    public int getWordsLearned() { return wordsLearned; }
    public void setWordsLearned(int wordsLearned) { this.wordsLearned = wordsLearned; }
    public int getQuizzesCompleted() { return quizzesCompleted; }
    public void setQuizzesCompleted(int quizzesCompleted) { this.quizzesCompleted = quizzesCompleted; }
}
