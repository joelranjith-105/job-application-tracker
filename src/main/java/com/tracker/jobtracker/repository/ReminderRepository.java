package com.tracker.jobtracker.repository;

import com.tracker.jobtracker.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    @Query("SELECT r FROM Reminder r JOIN FETCH r.application a WHERE a.user.id = :userId ORDER BY r.completed ASC, r.reminderDate ASC")
    List<Reminder> findAllByUserIdOrdered(@Param("userId") Long userId);

    long countByApplicationUserIdAndCompletedFalseAndReminderDateLessThanEqual(Long userId, LocalDate date);

    Optional<Reminder> findByIdAndApplicationUserId(Long id, Long userId);
}