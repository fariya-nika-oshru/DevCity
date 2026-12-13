package com.devcity.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Project held in one row of a room shelf.
 * Implements Serializable for binary ObjectOutputStream/ObjectInputStream persistence
 * and Comparable for natural featured/stars showcase ordering.
 */
public class ProjectDossier implements Serializable, Comparable<ProjectDossier> {
    private static final long serialVersionUID = 1L;

    public static final Comparator<ProjectDossier> BY_STARS_THEN_COVERAGE =
            Comparator.comparingInt(ProjectDossier::getStars).reversed()
                      .thenComparing(Comparator.comparingInt(ProjectDossier::getTestCoveragePercent).reversed())
                      .thenComparing(ProjectDossier::getTitle, String.CASE_INSENSITIVE_ORDER);
    private String id;
    private String title;
    private String summary;
    private String purpose;
    private String ownerContribution;
    private String architectureNotes;
    private String platform;
    private ProjectStatus status;
    private String developerRole;
    private List<String> toolsAndTech;
    private String repositoryUrl;
    private String demoUrl;        // Live website link (optional)
    private String demoVideoUrl;   // YouTube / Google Drive demo video (optional)
    private String ownerNotes;     // Slot 3 content
    private String noteSlotType;   // e.g., "OWNER_NOTES", "ARCHITECTURE_DECISIONS", "BENCHMARKS", "LESSONS_LEARNED"
    private String prototypeUrl;
    private String guidelinesUrl;
    private String setupGuidelines;
    private String paperUrl;
    private String readmeDetails;
    private String bannerTheme;
    private List<String> keyHighlights;
    private String sourceCodeSnippet;
    private RoomType roomCategory;
    private int stars;
    private int forks;
    private int testCoveragePercent;
    private boolean isFeatured;
    private List<String> designPatternsUsed;

    public ProjectDossier() {
        this.toolsAndTech = new ArrayList<>();
        this.designPatternsUsed = new ArrayList<>();
        this.keyHighlights = new ArrayList<>();
        this.noteSlotType = "OWNER_NOTES";
    }

    public ProjectDossier(String id, String title, String summary, String purpose, String ownerContribution,
                          String architectureNotes, String platform, ProjectStatus status, String developerRole,
                          List<String> toolsAndTech, String repositoryUrl, String demoUrl, String demoVideoUrl,
                          String ownerNotes, String noteSlotType, String prototypeUrl, String guidelinesUrl,
                          String sourceCodeSnippet, RoomType roomCategory, int stars, int forks,
                          int testCoveragePercent, boolean isFeatured, List<String> designPatternsUsed) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.purpose = purpose;
        this.ownerContribution = ownerContribution;
        this.architectureNotes = architectureNotes;
        this.platform = platform;
        this.status = status;
        this.developerRole = developerRole;
        this.toolsAndTech = toolsAndTech != null ? toolsAndTech : new ArrayList<>();
        this.repositoryUrl = repositoryUrl;
        this.demoUrl = demoUrl;
        this.demoVideoUrl = demoVideoUrl;
        this.ownerNotes = ownerNotes;
        this.noteSlotType = noteSlotType != null ? noteSlotType : "OWNER_NOTES";
        this.prototypeUrl = prototypeUrl;
        this.guidelinesUrl = guidelinesUrl;
        this.sourceCodeSnippet = sourceCodeSnippet;
        this.roomCategory = roomCategory;
        this.stars = stars;
        this.forks = forks;
        this.testCoveragePercent = testCoveragePercent;
        this.isFeatured = isFeatured;
        this.designPatternsUsed = designPatternsUsed != null ? designPatternsUsed : new ArrayList<>();
        this.keyHighlights = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getOwnerContribution() { return ownerContribution; }
    public void setOwnerContribution(String ownerContribution) { this.ownerContribution = ownerContribution; }

    public String getArchitectureNotes() { return architectureNotes; }
    public void setArchitectureNotes(String architectureNotes) { this.architectureNotes = architectureNotes; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public String getDeveloperRole() { return developerRole; }
    public void setDeveloperRole(String developerRole) { this.developerRole = developerRole; }

    public List<String> getToolsAndTech() { return toolsAndTech; }
    public void setToolsAndTech(List<String> toolsAndTech) { this.toolsAndTech = toolsAndTech; }

    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }

    public String getDemoUrl() { return demoUrl; }
    public void setDemoUrl(String demoUrl) { this.demoUrl = demoUrl; }

    public String getDemoVideoUrl() { return demoVideoUrl; }
    public void setDemoVideoUrl(String demoVideoUrl) { this.demoVideoUrl = demoVideoUrl; }

    public String getOwnerNotes() { return ownerNotes; }
    public void setOwnerNotes(String ownerNotes) { this.ownerNotes = ownerNotes; }

    public String getNoteSlotType() { return noteSlotType; }
    public void setNoteSlotType(String noteSlotType) { this.noteSlotType = noteSlotType; }

    public String getPrototypeUrl() { return prototypeUrl; }
    public void setPrototypeUrl(String prototypeUrl) { this.prototypeUrl = prototypeUrl; }

    public String getGuidelinesUrl() { return guidelinesUrl; }
    public void setGuidelinesUrl(String guidelinesUrl) { this.guidelinesUrl = guidelinesUrl; }

    public String getSetupGuidelines() { return setupGuidelines; }
    public void setSetupGuidelines(String setupGuidelines) { this.setupGuidelines = setupGuidelines; }

    public String getPaperUrl() { return paperUrl; }
    public void setPaperUrl(String paperUrl) { this.paperUrl = paperUrl; }

    public String getReadmeDetails() { return readmeDetails; }
    public void setReadmeDetails(String readmeDetails) { this.readmeDetails = readmeDetails; }

    public String getBannerTheme() { return bannerTheme; }
    public void setBannerTheme(String bannerTheme) { this.bannerTheme = bannerTheme; }

    public List<String> getKeyHighlights() { return keyHighlights; }
    public void setKeyHighlights(List<String> keyHighlights) { this.keyHighlights = keyHighlights != null ? keyHighlights : new ArrayList<>(); }

    public String getSourceCodeSnippet() { return sourceCodeSnippet; }
    public void setSourceCodeSnippet(String sourceCodeSnippet) { this.sourceCodeSnippet = sourceCodeSnippet; }

    public RoomType getRoomCategory() { return roomCategory; }
    public void setRoomCategory(RoomType roomCategory) { this.roomCategory = roomCategory; }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public int getForks() { return forks; }
    public void setForks(int forks) { this.forks = forks; }

    public int getTestCoveragePercent() { return testCoveragePercent; }
    public void setTestCoveragePercent(int testCoveragePercent) { this.testCoveragePercent = testCoveragePercent; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    public List<String> getDesignPatternsUsed() { return designPatternsUsed; }
    public void setDesignPatternsUsed(List<String> designPatternsUsed) { this.designPatternsUsed = designPatternsUsed; }

    @Override
    public int compareTo(ProjectDossier other) {
        if (other == null) return -1;
        int featuredCmp = Boolean.compare(other.isFeatured, this.isFeatured);
        if (featuredCmp != 0) return featuredCmp;
        return BY_STARS_THEN_COVERAGE.compare(this, other);
    }
}
