package com.devcity.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive portfolio artifact storing source code snippets, visual demos,
 * prototypes, guidelines, and live links.
 */
public class ProjectDossier {
    private String id;
    private String title;
    private String summary;
    private String purpose;
    private String architectureNotes;
    private String platform;
    private ProjectStatus status;
    private String developerRole;
    private List<String> toolsAndTech;
    private String repositoryUrl;
    private String demoUrl;
    private String demoVideoUrl;
    private String prototypeUrl;
    private String guidelinesUrl;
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
    }

    public ProjectDossier(String id, String title, String summary, String purpose, String architectureNotes,
                          String platform, ProjectStatus status, String developerRole, List<String> toolsAndTech,
                          String repositoryUrl, String demoUrl, String demoVideoUrl, String prototypeUrl,
                          String guidelinesUrl, String sourceCodeSnippet, RoomType roomCategory, int stars, int forks,
                          int testCoveragePercent, boolean isFeatured, List<String> designPatternsUsed) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.purpose = purpose;
        this.architectureNotes = architectureNotes;
        this.platform = platform;
        this.status = status;
        this.developerRole = developerRole;
        this.toolsAndTech = toolsAndTech != null ? toolsAndTech : new ArrayList<>();
        this.repositoryUrl = repositoryUrl;
        this.demoUrl = demoUrl;
        this.demoVideoUrl = demoVideoUrl;
        this.prototypeUrl = prototypeUrl;
        this.guidelinesUrl = guidelinesUrl;
        this.sourceCodeSnippet = sourceCodeSnippet;
        this.roomCategory = roomCategory;
        this.stars = stars;
        this.forks = forks;
        this.testCoveragePercent = testCoveragePercent;
        this.isFeatured = isFeatured;
        this.designPatternsUsed = designPatternsUsed != null ? designPatternsUsed : new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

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

    public String getPrototypeUrl() { return prototypeUrl; }
    public void setPrototypeUrl(String prototypeUrl) { this.prototypeUrl = prototypeUrl; }

    public String getGuidelinesUrl() { return guidelinesUrl; }
    public void setGuidelinesUrl(String guidelinesUrl) { this.guidelinesUrl = guidelinesUrl; }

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
}
