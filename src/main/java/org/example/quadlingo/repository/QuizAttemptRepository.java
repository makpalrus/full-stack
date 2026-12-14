package org.example.quadlingo.repository;

import org.example.quadlingo.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    @Query("select distinct a from QuizAttempt a join fetch a.quiz q join fetch q.lesson left join fetch a.answers where a.user.id = :userId and a.completedAt is not null order by a.completedAt desc")
    List<QuizAttempt> findCompletedHistory(@Param("userId") Integer userId);

    @Query("select distinct a from QuizAttempt a join fetch a.quiz q join fetch q.lesson left join fetch a.answers where a.id = :attemptId and a.user.id = :userId")
    Optional<QuizAttempt> findOwnedAttempt(@Param("attemptId") Long attemptId, @Param("userId") Integer userId);

    long countByCompletedAtIsNotNull();

    @Query("select count(distinct a.quiz.id) from QuizAttempt a where a.user.id = :userId and a.completedAt is not null")
    long countCompletedQuizzesByUserId(@Param("userId") Integer userId);

    @Query("select coalesce(avg(a.correctAnswers * 100.0 / a.totalQuestions), 0) from QuizAttempt a where a.completedAt is not null and a.totalQuestions > 0")
    Double averageCompletedAccuracy();

    @Query("select a.quiz.lesson.title, count(a) from QuizAttempt a where a.completedAt is not null group by a.quiz.lesson.title order by count(a) desc")
    List<Object[]> findPopularLessons(Pageable pageable);
}
