package com.university.sujet3spring.model;

import jakarta.persistence.Entity;

@Entity
public class Report extends Deliverable {
    // No specific fields for now, relies on Deliverable
    // Could add specific report fields like "summary", "grade", etc.
}
