package com.tracker.jobtracker.model;

public enum InterviewStatus {
    PENDING("Pending", "bg-secondary"),
    SCHEDULED("Scheduled", "bg-warning text-dark"),
    COMPLETED("Completed", "bg-info text-dark"),
    CLEARED("Cleared", "bg-success"),
    REJECTED("Rejected", "bg-danger");

    private final String label;
    private final String badgeClass;

    InterviewStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}