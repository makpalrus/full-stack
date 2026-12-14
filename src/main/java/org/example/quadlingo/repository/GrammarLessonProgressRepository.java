package org.example.quadlingo.repository;

import org.example.quadlingo.GrammarLessonProgress;
import org.example.quadlingo.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GrammarLessonProgressRepository extends JpaRepository<GrammarLessonProgress, Long> {
    Optional<GrammarLessonProgress> findByUserAndLessonId(User user, Long lessonId);
    List<GrammarLessonProgress> findAllByUser(User user);
}
