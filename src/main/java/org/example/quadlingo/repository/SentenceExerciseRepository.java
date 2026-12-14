package org.example.quadlingo.repository;

import org.example.quadlingo.SentenceExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SentenceExerciseRepository extends JpaRepository<SentenceExercise, Long> {
    List<SentenceExercise> findByLevel(String level);
}
