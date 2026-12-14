package org.example.quadlingo.repository;

import org.example.quadlingo.Quiz;
import org.example.quadlingo.service.UnfinishedQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {
    @Query("select new org.example.quadlingo.service.UnfinishedQuiz(q.id, q.title, q.lesson.title) " +
            "from Quiz q where not exists (select a.id from QuizAttempt a " +
            "where a.quiz = q and a.user.id = :userId and a.completedAt is not null) " +
            "order by q.lesson.title, q.title")
    List<UnfinishedQuiz> findUnfinishedQuizzesForUser(@Param("userId") Integer userId);
}
