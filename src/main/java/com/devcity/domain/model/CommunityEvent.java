package com.devcity.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Community-vs-Community event (e.g., AI Street vs Web Street Hackathon or CTF).
 * Coins can unlock cosmetic team banners, extra test-runner slots, or spotlight badges.
 */
public class CommunityEvent {
    private String id;
    private String title;
    private String eventType; // "HACKATHON", "CTF", "CP_TEAM_BATTLE"
    private CityDistrict teamA;
    private CityDistrict teamB;
    private int scoreA;
    private int scoreB;
    private int rewardCoins;
    private int rewardReputation;
    private boolean boostUnlocked;
    private List<String> unlockedPerks = new ArrayList<>();
    private List<String> teamAMembers = new ArrayList<>();
    private List<String> teamBMembers = new ArrayList<>();
    private List<CompetitionTeam> teams = new ArrayList<>();
    private List<CompetitionProblem> problems = new ArrayList<>();
    private String themePrompt;
    private String status; // "LIVE", "UPCOMING"

    public CommunityEvent() {}

    public CommunityEvent(String id, String title, String eventType, CityDistrict teamA, CityDistrict teamB,
                          int scoreA, int scoreB, int rewardCoins, int rewardReputation, String status) {
        this.id = id;
        this.title = title;
        this.eventType = eventType;
        this.teamA = teamA;
        this.teamB = teamB;
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        this.rewardCoins = rewardCoins;
        this.rewardReputation = rewardReputation;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public CityDistrict getTeamA() { return teamA; }
    public void setTeamA(CityDistrict teamA) { this.teamA = teamA; }
    public String getTeamAName() { return teamA != null ? teamA.getDisplayName() : ""; }
    public CityDistrict getTeamB() { return teamB; }
    public void setTeamB(CityDistrict teamB) { this.teamB = teamB; }
    public String getTeamBName() { return teamB != null ? teamB.getDisplayName() : ""; }
    public int getScoreA() { return scoreA; }
    public void setScoreA(int scoreA) { this.scoreA = scoreA; }
    public int getScoreB() { return scoreB; }
    public void setScoreB(int scoreB) { this.scoreB = scoreB; }
    public int getRewardCoins() { return rewardCoins; }
    public void setRewardCoins(int rewardCoins) { this.rewardCoins = rewardCoins; }
    public int getRewardReputation() { return rewardReputation; }
    public void setRewardReputation(int rewardReputation) { this.rewardReputation = rewardReputation; }
    public boolean isBoostUnlocked() { return boostUnlocked; }
    public void setBoostUnlocked(boolean boostUnlocked) { this.boostUnlocked = boostUnlocked; }
    public List<String> getUnlockedPerks() { return unlockedPerks; }
    public void setUnlockedPerks(List<String> unlockedPerks) { this.unlockedPerks = unlockedPerks; }
    public List<String> getTeamAMembers() { return teamAMembers; }
    public void setTeamAMembers(List<String> teamAMembers) { this.teamAMembers = teamAMembers; }
    public List<String> getTeamBMembers() { return teamBMembers; }
    public void setTeamBMembers(List<String> teamBMembers) { this.teamBMembers = teamBMembers; }
    public List<CompetitionTeam> getTeams() { return teams; }
    public void setTeams(List<CompetitionTeam> teams) { this.teams = teams != null ? teams : new ArrayList<>(); }
    public List<CompetitionProblem> getProblems() { return problems; }
    public void setProblems(List<CompetitionProblem> problems) { this.problems = problems != null ? problems : new ArrayList<>(); }
    public String getThemePrompt() { return themePrompt; }
    public void setThemePrompt(String themePrompt) { this.themePrompt = themePrompt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
