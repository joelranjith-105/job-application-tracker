package com.tracker.jobtracker.repository;

import com.tracker.jobtracker.model.InterviewRound;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {

    List<InterviewRound> findByApplicationIdAndApplicationUserIdOrderByInterviewDateAscIdAsc(Long applicationId, Long userId);

    Optional<InterviewRound> findByIdAndApplicationUserId(Long id, Long userId);
}