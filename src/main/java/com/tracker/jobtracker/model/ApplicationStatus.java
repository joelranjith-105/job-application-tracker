package com.tracker.jobtracker.model;

public enum ApplicationStatus {
    APPLIED("Applied", "bg-primary"),
    UNDER_REVIEW("Under Review", "bg-info text-dark"),
    INTERVIEW("Interview", "bg-warning text-dark"),
    OFFER("Offer", "bg-success"),
    REJECTED("Rejected", "bg-danger");

    private final String label;
    private final String badgeClass;

    ApplicationStatus(String label, String badgeClass) {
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