package com.devcity.domain.model;

/**
 * Single waypoint in a 60-second Ghost Visit / Guided Recruiter Tour.
 */
public class GuidedTourStep {
    private int stepNumber;
    private int durationSeconds;
    private String roomName;
    private String headline;
    private String narration;
    private int targetX;
    private int targetY;
    private String highlightObjectId;
    private String projectId;

    public GuidedTourStep() {}

    public GuidedTourStep(int stepNumber, int durationSeconds, String roomName, String headline,
                          String narration, int targetX, int targetY, String highlightObjectId, String projectId) {
        this.stepNumber = stepNumber;
        this.durationSeconds = durationSeconds;
        this.roomName = roomName;
        this.headline = headline;
        this.narration = narration;
        this.targetX = targetX;
        this.targetY = targetY;
        this.highlightObjectId = highlightObjectId;
        this.projectId = projectId;
    }

    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getNarration() { return narration; }
    public void setNarration(String narration) { this.narration = narration; }
    public int getTargetX() { return targetX; }
    public void setTargetX(int targetX) { this.targetX = targetX; }
    public int getTargetY() { return targetY; }
    public void setTargetY(int targetY) { this.targetY = targetY; }
    public String getHighlightObjectId() { return highlightObjectId; }
    public void setHighlightObjectId(String highlightObjectId) { this.highlightObjectId = highlightObjectId; }
    public String getProjectId() { return projectId; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
}
