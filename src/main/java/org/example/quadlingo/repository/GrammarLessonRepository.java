package org.example.quadlingo.repository;

import org.example.quadlingo.GrammarLesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrammarLessonRepository extends JpaRepository<GrammarLesson, Long> {
    List<GrammarLesson> findAllByOrderByLessonOrderAsc();
}
