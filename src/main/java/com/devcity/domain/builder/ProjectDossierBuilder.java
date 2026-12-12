package com.devcity.domain.builder;

import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.ProjectStatus;
import com.devcity.domain.model.RoomType;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder Pattern: Assembles a ProjectDossier for a shelf row,
 * including platform-generated description (editable), owner contribution,
 * GitHub/live URLs, optional demo video, and customizable Owner's Notes slot.
 */
public class ProjectDossierBuilder {
    private String id;
    private String title;
    private String summary;
    private String purpose;
    private String ownerContribution;
    private String architectureNotes;
    private String platform = "Web & Cloud";
    private ProjectStatus status = ProjectStatus.ACTIVE;
    private String developerRole = "Lead Developer";
    private final List<String> toolsAndTech = new ArrayList<>();
    private String repositoryUrl = "https://github.com";
    private String demoUrl = "";
    private String demoVideoUrl = "";
    private String ownerNotes = "";
    private String noteSlotType = "OWNER_NOTES";
    private String prototypeUrl = "";
    private String guidelinesUrl = "";
    private String setupGuidelines = "";
    private String paperUrl = "";
    private String readmeDetails = "";
    private String bannerTheme = "";
    private final List<String> keyHighlights = new ArrayList<>();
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
    public ProjectDossierBuilder ownerContribution(String ownerContribution) { this.ownerContribution = ownerContribution; return this; }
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
        if (tools != null) this.toolsAndTech.addAll(tools);
        return this;
    }

    public ProjectDossierBuilder repositoryUrl(String url) { this.repositoryUrl = url; return this; }
    public ProjectDossierBuilder demoUrl(String url) { this.demoUrl = url; return this; }
    public ProjectDossierBuilder demoVideoUrl(String url) { this.demoVideoUrl = url; return this; }
    public ProjectDossierBuilder ownerNotes(String notes) { this.ownerNotes = notes; return this; }
    public ProjectDossierBuilder noteSlotType(String slotType) { this.noteSlotType = slotType; return this; }
    public ProjectDossierBuilder prototypeUrl(String url) { this.prototypeUrl = url; return this; }
    public ProjectDossierBuilder guidelinesUrl(String url) { this.guidelinesUrl = url; return this; }
    public ProjectDossierBuilder setupGuidelines(String g) { this.setupGuidelines = g; return this; }
    public ProjectDossierBuilder paperUrl(String url) { this.paperUrl = url; return this; }
    public ProjectDossierBuilder readmeDetails(String readme) { this.readmeDetails = readme; return this; }
    public ProjectDossierBuilder bannerTheme(String theme) { this.bannerTheme = theme; return this; }
    public ProjectDossierBuilder highlights(List<String> items) {
        if (items != null) this.keyHighlights.addAll(items);
        return this;
    }
    public ProjectDossierBuilder addHighlight(String item) {
        if (item != null && !item.isBlank()) this.keyHighlights.add(item);
        return this;
    }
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
        String resolvedSummary = summary != null ? summary : "A modular software project.";
        String resolvedContribution = ownerContribution != null && !ownerContribution.isBlank()
                ? ownerContribution
                : "Designed architecture, implemented core modules, and wrote automated tests.";
        String resolvedNotes = ownerNotes != null && !ownerNotes.isBlank()
                ? ownerNotes
                : "Built to solve a real workflow bottleneck with clean maintainability in mind.";

        ProjectDossier dossier = new ProjectDossier(
                id != null ? id : "proj-" + System.currentTimeMillis(),
                title,
                resolvedSummary,
                purpose != null ? purpose : "Designed to solve real-world engineering & research workflows.",
                resolvedContribution,
                architectureNotes != null ? architectureNotes : "Layered architecture with clear module boundaries.",
                platform,
                status,
                developerRole,
                toolsAndTech,
                repositoryUrl,
                demoUrl,
                demoVideoUrl,
                resolvedNotes,
                noteSlotType,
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
        dossier.setSetupGuidelines(setupGuidelines != null && !setupGuidelines.isBlank()
                ? setupGuidelines
                : "1. Clone repository from GitHub.\n2. Install project dependencies.\n3. Follow README instructions to run locally or inspect modules.");
        dossier.setPaperUrl(paperUrl != null ? paperUrl : "");
        dossier.setReadmeDetails(readmeDetails != null && !readmeDetails.isBlank() ? readmeDetails : resolvedSummary);
        dossier.setBannerTheme(bannerTheme != null && !bannerTheme.isBlank() ? bannerTheme : roomCategory.name().toLowerCase());
        dossier.setKeyHighlights(new ArrayList<>(keyHighlights));
        return dossier;
    }
}
