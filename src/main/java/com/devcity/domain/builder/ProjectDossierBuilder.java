package com.devcity.domain.builder;

import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.ProjectStatus;
import com.devcity.domain.model.RoomType;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder Pattern: Assembles a structured ProjectDossier step-by-step
 * including source code snippets, demo videos, prototypes, and guidelines.
 */
public class ProjectDossierBuilder {
    private String id;
    private String title;
    private String summary;
    private String purpose;
    private String architectureNotes;
    private String platform = "Web & Cloud";
    private ProjectStatus status = ProjectStatus.ACTIVE;
    private String developerRole = "Solo Architect & Lead Developer";
    private final List<String> toolsAndTech = new ArrayList<>();
    private String repositoryUrl = "https://github.com";
    private String demoUrl = "";
    private String demoVideoUrl = "";
    private String prototypeUrl = "";
    private String guidelinesUrl = "";
    private String sourceCodeSnippet = "// Clean modular implementation";
    private RoomType roomCategory = RoomType.SERVER_ROOM;
    private int stars = 0;
    private int forks = 0;
    private int testCoveragePercent = 80;
    private boolean isFeatured = false;
    private final List<String> designPatternsUsed = new ArrayList<>();

    public ProjectDossierBuilder id(String id) { this.id = id; return this; }
    public ProjectDossierBuilder title(String title) { this.title = title; return this; }
    public ProjectDossierBuilder summary(String summary) { this.summary = summary; return this; }
    public ProjectDossierBuilder purpose(String purpose) { this.purpose = purpose; return this; }
    public ProjectDossierBuilder architectureNotes(String notes) { this.architectureNotes = notes; return this; }
    public ProjectDossierBuilder platform(String platform) { this.platform = platform; return this; }
    public ProjectDossierBuilder status(ProjectStatus status) { this.status = status; return this; }
    public ProjectDossierBuilder role(String role) { this.developerRole = role; return this; }

    public ProjectDossierBuilder addTool(String tool) {
        if (tool != null && !tool.isBlank() && !this.toolsAndTech.contains(tool)) {
            this.toolsAndTech.add(tool);
        }
        return this;
    }

    public ProjectDossierBuilder tools(List<String> tools) {
        if (tools != null) {
            this.toolsAndTech.addAll(tools);
        }
        return this;
    }

    public ProjectDossierBuilder repositoryUrl(String url) { this.repositoryUrl = url; return this; }
    public ProjectDossierBuilder demoUrl(String url) { this.demoUrl = url; return this; }
    public ProjectDossierBuilder demoVideoUrl(String url) { this.demoVideoUrl = url; return this; }
    public ProjectDossierBuilder prototypeUrl(String url) { this.prototypeUrl = url; return this; }
    public ProjectDossierBuilder guidelinesUrl(String url) { this.guidelinesUrl = url; return this; }
    public ProjectDossierBuilder sourceCodeSnippet(String snippet) { this.sourceCodeSnippet = snippet; return this; }
    public ProjectDossierBuilder category(RoomType category) { this.roomCategory = category; return this; }

    public ProjectDossierBuilder metrics(int stars, int forks, int coverage) {
        this.stars = stars;
        this.forks = forks;
        this.testCoveragePercent = coverage;
        return this;
    }

    public ProjectDossierBuilder featured(boolean featured) { this.isFeatured = featured; return this; }

    public ProjectDossierBuilder addPattern(String pattern) {
        if (pattern != null && !this.designPatternsUsed.contains(pattern)) {
            this.designPatternsUsed.add(pattern);
        }
        return this;
    }

    public ProjectDossier build() {
        if (title == null || title.isBlank()) {
            throw new IllegalStateException("Project dossier must have a non-empty title");
        }
        return new ProjectDossier(
                id != null ? id : "proj-" + System.currentTimeMillis(),
                title,
                summary != null ? summary : "A modular software system.",
                purpose != null ? purpose : "Designed to solve developer workflow challenges.",
                architectureNotes != null ? architectureNotes : "Layered architecture with loose coupling.",
                platform,
                status,
                developerRole,
                toolsAndTech,
                repositoryUrl,
                demoUrl,
                demoVideoUrl,
                prototypeUrl,
                guidelinesUrl,
                sourceCodeSnippet,
                roomCategory,
                stars,
                forks,
                testCoveragePercent,
                isFeatured,
                designPatternsUsed
        );
    }
}
