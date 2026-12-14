package org.example.quadlingo.repository;

import org.example.quadlingo.SavedWord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavedWordRepository extends JpaRepository<SavedWord, Long> {
    @Query("select s from SavedWord s join fetch s.word where s.user.id = :userId order by s.word.kazakh")
    List<SavedWord> findByUserId(@Param("userId") Integer userId);
    Optional<SavedWord> findByUser_IdAndWord_Id(Integer userId, Long wordId);
}
