package org.example.quadlingo.repository;

import org.example.quadlingo.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

public interface WordRepository extends JpaRepository<Word, Long> {
    List<Word> findByDifficulty(String difficulty);

    @Query("select w from Word w where (:level is null or w.cefrLevel = :level) " +
            "and (:topic is null or w.topic = :topic) order by w.cefrLevel, w.topic, w.kazakh")
    List<Word> findVocabulary(@Param("level") String level, @Param("topic") String topic);
}
