package com.university.sujet3spring.model;

public enum ProjectStatus {
    SUBMITTED("Submitted"),
    VALIDATED("Validated"),
    REJECTED("Rejected"),
    IN_PROGRESS("In Progress"),
    DEFENSE_SCHEDULED("Defense Scheduled"),
    DEFENDED("Defended"),
    COMPLETED("Completed");

    private final String displayName;

    ProjectStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}