package com.devcity.domain.model;

public enum DeveloperLevel {
    STUDIO("Studio", 1, 1, "Starter workspace for initial commits"),
    APARTMENT("Apartment", 2, 2, "Multi-room home with dedicated Workshop & Studio"),
    TOWNHOUSE("Townhouse", 3, 4, "Advanced residence with Lab, Garage, and Featured Project"),
    HOUSE("House", 4, 5, "Grand architecture with private address, custom rooms & Trophy Hall");

    private final String title;
    private final int tier;
    private final int maxRooms;
    private final String perkSummary;

    DeveloperLevel(String title, int tier, int maxRooms, String perkSummary) {
        this.title = title;
        this.tier = tier;
        this.maxRooms = maxRooms;
        this.perkSummary = perkSummary;
    }

    public String getTitle() {
        return title;
    }

    public int getTier() {
        return tier;
    }

    public int getMaxRooms() {
        return maxRooms;
    }

    public String getPerkSummary() {
        return perkSummary;
    }
}
