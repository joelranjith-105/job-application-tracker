package com.tracker.jobtracker.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "reminder_date", nullable = false)
    private LocalDate reminderDate;

    @Column(nullable = false, length = 300)
    private String message;

    @Column(nullable = false)
    private boolean completed = false;

    public Reminder() {
    }

    @Transient
    public String getStatusLabel() {
        if (completed) {
            return "Completed";
        }
        LocalDate today = LocalDate.now();
        if (reminderDate == null) {
            return "Upcoming";
        }
        if (reminderDate.isBefore(today)) {
            return "Overdue";
        }
        if (reminderDate.isEqual(today)) {
            return "Due Today";
        }
        return "Upcoming";
    }

    @Transient
    public String getBadgeClass() {
        if (completed) {
            return "bg-success";
        }
        LocalDate today = LocalDate.now();
        if (reminderDate != null && reminderDate.isBefore(today)) {
            return "bg-danger";
        }
        if (reminderDate != null && reminderDate.isEqual(today)) {
            return "bg-warning text-dark";
        }
        return "bg-info text-dark";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public JobApplication getApplication() {
        return application;
    }

    public void setApplication(JobApplication application) {
        this.application = application;
    }

    public LocalDate getReminderDate() {
        return reminderDate;
    }

    public void setReminderDate(LocalDate reminderDate) {
        this.reminderDate = reminderDate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}