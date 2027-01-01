package com.tracker.jobtracker.repository;

import com.tracker.jobtracker.model.ApplicationStatus;
import com.tracker.jobtracker.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Query("""
        SELECT j FROM JobApplication j
        WHERE j.user.id = :userId
          AND (:keyword IS NULL OR :keyword = '' OR
               LOWER(j.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(j.roleTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(COALESCE(j.location, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:status IS NULL OR j.status = :status)
          AND (:type IS NULL OR :type = '' OR j.applicationType = :type)
        ORDER BY j.appliedDate DESC, j.id DESC
        """)
    List<JobApplication> searchApplicationsByUser(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("status") ApplicationStatus status,
            @Param("type") String type
    );

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, ApplicationStatus status);

    List<JobApplication> findByUserIsNull();
}