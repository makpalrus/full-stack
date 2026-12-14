package org.example.quadlingo.repository;

import org.example.quadlingo.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {
    @Query("select distinct lesson from Lesson lesson left join fetch lesson.quizzes")
    List<Lesson> findAllWithQuizzes();

    Optional<Lesson> findFirstByTitleIgnoreCase(String title);
}
