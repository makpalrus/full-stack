package org.example.quadlingo.repository;

import org.example.quadlingo.WordReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WordReviewRepository extends JpaRepository<WordReview, Long> {
    @Query("select r from WordReview r join fetch r.word where r.user.id = :userId and r.nextReviewAt <= :now order by r.nextReviewAt")
    List<WordReview> findDue(@Param("userId") Integer userId, @Param("now") LocalDateTime now);
    Optional<WordReview> findByUser_IdAndWord_Id(Integer userId, Long wordId);
    boolean existsByUser_IdAndWord_Id(Integer userId, Long wordId);
}
