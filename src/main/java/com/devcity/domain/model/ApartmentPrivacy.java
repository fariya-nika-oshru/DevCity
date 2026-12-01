package com.devcity.domain.model;

/**
 * Controls apartment visibility for visiting citizens and recruiters.
 * Addresses the privacy corner case:
 * - PUBLIC: Open-door discovery & serendipitous community learning.
 * - NEIGHBORS_ONLY: Only developers in the same street/district or verified mentors can enter freely.
 * - PRIVATE_WITH_GHOST_TOUR: Interior locked for casual visitors; recruiters get a curated 60s Ghost Tour.
 */
public enum ApartmentPrivacy {
    PUBLIC("Public Open Door", "Anyone walking by in DevCity can step inside and inspect your rooms."),
    NEIGHBORS_ONLY("Neighborhood Only", "Only neighbors in your street district or accepted mentees can walk in."),
    PRIVATE_WITH_GHOST_TOUR("Private (Ghost Tour Only)", "Free-roam locked for privacy; recruiters/visitors experience a curated 60-second guided tour.");

    private final String label;
    private final String description;

    ApartmentPrivacy(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getDescription() { return description; }
}
