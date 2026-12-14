package org.example.quadlingo.repository;

import org.example.quadlingo.DailyStudyActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyStudyActivityRepository extends JpaRepository<DailyStudyActivity, Long> {
    Optional<DailyStudyActivity> findByUser_IdAndActivityDate(Integer userId, LocalDate activityDate);
    List<DailyStudyActivity> findTop60ByUser_IdOrderByActivityDateDesc(Integer userId);
}
