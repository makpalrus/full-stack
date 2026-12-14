package org.example.quadlingo.repository;

import org.example.quadlingo.GrammarLesson;
import org.example.quadlingo.GrammarQuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrammarQuizQuestionRepository extends JpaRepository<GrammarQuizQuestion, Long> {
    List<GrammarQuizQuestion> findAllByLessonOrderByQuestionOrderAsc(GrammarLesson lesson);
}
