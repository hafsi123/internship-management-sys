package com.university.sujet3spring.model;

public enum DeliverableType {
    REPORT("Final Report"),
    FOLLOW_UP("Follow-up Sheet"),
    CERTIFICATE("Internship Certificate"),
    PRESENTATION("Defense Presentation");

    private final String displayName;

    DeliverableType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
