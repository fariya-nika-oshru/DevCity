package com.devcity.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core Resident entity in DevCity.
 * Implements Serializable for binary ObjectInputStream/ObjectOutputStream persistence
 * and Comparable for natural leaderboard ranking by composite score, reputation, and name.
 */
public class Developer implements Serializable, Comparable<Developer> {
    private static final long serialVersionUID = 1L;

    public static final Comparator<Developer> BY_REPUTATION_DESC =
            Comparator.comparingInt(Developer::getReputation).reversed()
                      .thenComparing(Developer::getDisplayName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<Developer> BY_PROJECT_COUNT_DESC =
            Comparator.<Developer>comparingInt(d -> d.getProjects() != null ? d.getProjects().size() : 0).reversed()
                      .thenComparing(Developer::getDisplayName, String.CASE_INSENSITIVE_ORDER);
    private String id;
    private String username;
    private String displayName;
    private String bio;
    private String avatarSprite;
    private String primaryRole;
    private DeveloperLevel level;
    private CityDistrict district;
    private ApartmentPrivacy privacy;
    private ScoreBreakdown scoreBreakdown;
    private List<SkillMedal> medals;
    private List<ProjectDossier> projects;
    private List<VisualWorkItem> visualWorks; // Posters & postcards for Creative Design rooms
    private List<String> ownedCosmetics;
    private List<Integer> streakGrid;
    private int currentStreakDays;
    private int longestStreakDays;
    private int problemsSolved;
    private int coins;
    private int reputation;
    private String homeAddress;
    private int x; // Building grid coordinate inside neighborhood
    private int y;
    private String statusMessage;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;
    private String cvSummary;
    private List<String> awards;
    private List<String> skills;

    public Developer() {
        this.medals = new ArrayList<>();
        this.projects = new ArrayList<>();
        this.visualWorks = new ArrayList<>();
        this.ownedCosmetics = new ArrayList<>();
        this.streakGrid = new ArrayList<>();
        this.awards = new ArrayList<>();
        this.skills = new ArrayList<>();
        this.level = DeveloperLevel.STUDIO;
        this.district = CityDistrict.FRONTEND;
        this.privacy = ApartmentPrivacy.PUBLIC;
    }

    public Developer(String id, String username, String displayName, String bio, String avatarSprite,
                     String primaryRole, DeveloperLevel level, CityDistrict district, ApartmentPrivacy privacy,
                     String homeAddress, int x, int y, String statusMessage,
                     int coins, int reputation, int currentStreakDays, int problemsSolved) {
        this();
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.bio = bio;
        this.avatarSprite = avatarSprite;
        this.primaryRole = primaryRole;
        this.level = level;
        this.district = district;
        this.privacy = privacy;
        this.homeAddress = homeAddress;
        this.x = x;
        this.y = y;
        this.statusMessage = statusMessage;
        this.coins = coins;
        this.reputation = reputation;
        this.currentStreakDays = currentStreakDays;
        this.longestStreakDays = Math.max(currentStreakDays, currentStreakDays + 5);
        this.problemsSolved = problemsSolved;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarSprite() { return avatarSprite; }
    public void setAvatarSprite(String avatarSprite) { this.avatarSprite = avatarSprite; }

    public String getPrimaryRole() { return primaryRole; }
    public void setPrimaryRole(String primaryRole) { this.primaryRole = primaryRole; }

    public DeveloperLevel getLevel() { return level; }
    public void setLevel(DeveloperLevel level) { this.level = level; }

    public CityDistrict getDistrict() { return district; }
    public void setDistrict(CityDistrict district) { this.district = district; }

    public ApartmentPrivacy getPrivacy() { return privacy; }
    public void setPrivacy(ApartmentPrivacy privacy) { this.privacy = privacy; }

    public ScoreBreakdown getScoreBreakdown() { return scoreBreakdown; }
    public void setScoreBreakdown(ScoreBreakdown scoreBreakdown) { this.scoreBreakdown = scoreBreakdown; }

    public List<SkillMedal> getMedals() { return medals; }
    public void setMedals(List<SkillMedal> medals) { this.medals = medals; }

    public List<ProjectDossier> getProjects() { return projects; }
    public void setProjects(List<ProjectDossier> projects) { this.projects = projects; }

    public List<VisualWorkItem> getVisualWorks() { return visualWorks; }
    public void setVisualWorks(List<VisualWorkItem> visualWorks) { this.visualWorks = visualWorks; }

    public List<String> getOwnedCosmetics() { return ownedCosmetics; }
    public void setOwnedCosmetics(List<String> ownedCosmetics) { this.ownedCosmetics = ownedCosmetics; }

    public List<Integer> getStreakGrid() { return streakGrid; }
    public void setStreakGrid(List<Integer> streakGrid) { this.streakGrid = streakGrid; }

    public int getCurrentStreakDays() { return currentStreakDays; }
    public void setCurrentStreakDays(int currentStreakDays) { this.currentStreakDays = currentStreakDays; }

    public int getLongestStreakDays() { return longestStreakDays; }
    public void setLongestStreakDays(int longestStreakDays) { this.longestStreakDays = longestStreakDays; }

    public int getProblemsSolved() { return problemsSolved; }
    public void setProblemsSolved(int problemsSolved) { this.problemsSolved = problemsSolved; }

    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }

    public int getReputation() { return reputation; }
    public void setReputation(int reputation) { this.reputation = reputation; }

    public String getHomeAddress() { return homeAddress; }
    public void setHomeAddress(String homeAddress) { this.homeAddress = homeAddress; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }

    public String getPortfolioUrl() { return portfolioUrl; }
    public void setPortfolioUrl(String portfolioUrl) { this.portfolioUrl = portfolioUrl; }

    public String getCvSummary() { return cvSummary; }
    public void setCvSummary(String cvSummary) { this.cvSummary = cvSummary; }

    public List<String> getAwards() { return awards; }
    public void setAwards(List<String> awards) { this.awards = awards != null ? awards : new ArrayList<>(); }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills != null ? skills : new ArrayList<>(); }

    @Override
    public int compareTo(Developer other) {
        if (other == null) return -1;
        double myScore = this.scoreBreakdown != null ? this.scoreBreakdown.getCompositeScore() : 0.0;
        double otherScore = other.scoreBreakdown != null ? other.scoreBreakdown.getCompositeScore() : 0.0;
        int cmp = Double.compare(otherScore, myScore); // Descending score
        if (cmp != 0) return cmp;
        cmp = Integer.compare(other.reputation, this.reputation);
        if (cmp != 0) return cmp;
        String myName = this.displayName != null ? this.displayName : "";
        String otherName = other.displayName != null ? other.displayName : "";
        return myName.compareToIgnoreCase(otherName);
    }
}
