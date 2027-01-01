package com.tracker.jobtracker.service;

import com.tracker.jobtracker.model.ApplicationStatus;
import com.tracker.jobtracker.model.JobApplication;
import com.tracker.jobtracker.model.User;
import com.tracker.jobtracker.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JobApplicationService {

    private final JobApplicationRepository repository;

    public JobApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public List<JobApplication> searchApplicationsForUser(User user, String keyword, ApplicationStatus status, String type) {
        String cleanKeyword = (keyword != null) ? keyword.trim() : null;
        String cleanType = (type != null) ? type.trim() : null;
        return repository.searchApplicationsByUser(user.getId(), cleanKeyword, status, cleanType);
    }

    public JobApplication getByIdForUser(Long id, User user) {
        return repository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found with ID: " + id));
    }

    public JobApplication saveForUser(JobApplication formApp, User user) {
        if (formApp.getId() != null) {
            JobApplication existing = getByIdForUser(formApp.getId(), user);
            existing.setCompanyName(formApp.getCompanyName());
            existing.setRoleTitle(formApp.getRoleTitle());
            existing.setApplicationType(formApp.getApplicationType());
            existing.setLocation(formApp.getLocation());
            existing.setStatus(formApp.getStatus());
            existing.setAppliedDate(formApp.getAppliedDate());
            existing.setNextDeadline(formApp.getNextDeadline());
            existing.setJobUrl(formApp.getJobUrl());
            existing.setNotes(formApp.getNotes());
            return repository.save(existing);
        }

        formApp.setUser(user);
        return repository.save(formApp);
    }

    public void deleteByIdForUser(Long id, User user) {
        JobApplication existing = getByIdForUser(id, user);
        repository.delete(existing);
    }

    public Map<String, Long> getDashboardStatsForUser(User user) {
        Long userId = user.getId();
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", repository.countByUserId(userId));
        stats.put("applied", repository.countByUserIdAndStatus(userId, ApplicationStatus.APPLIED));
        stats.put("underReview", repository.countByUserIdAndStatus(userId, ApplicationStatus.UNDER_REVIEW));
        stats.put("interview", repository.countByUserIdAndStatus(userId, ApplicationStatus.INTERVIEW));
        stats.put("offer", repository.countByUserIdAndStatus(userId, ApplicationStatus.OFFER));
        stats.put("rejected", repository.countByUserIdAndStatus(userId, ApplicationStatus.REJECTED));
        return stats;
    }

    public String generateCsvForUser(User user) {
        List<JobApplication> applications = repository.searchApplicationsByUser(user.getId(), null, null, null);
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Company,Role,Type,Location,Status,Applied Date,Next Deadline,Job URL,Notes\n");

        for (JobApplication app : applications) {
            sb.append(app.getId()).append(",")
              .append(escapeCsv(app.getCompanyName())).append(",")
              .append(escapeCsv(app.getRoleTitle())).append(",")
              .append(escapeCsv(app.getApplicationType())).append(",")
              .append(escapeCsv(app.getLocation())).append(",")
              .append(app.getStatus() != null ? app.getStatus().getLabel() : "").append(",")
              .append(app.getAppliedDate() != null ? app.getAppliedDate() : "").append(",")
              .append(app.getNextDeadline() != null ? app.getNextDeadline() : "").append(",")
              .append(escapeCsv(app.getJobUrl())).append(",")
              .append(escapeCsv(app.getNotes())).append("\n");
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}