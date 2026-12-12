package com.devcity.domain.composite;

import com.devcity.domain.model.ProjectDossier;
import java.util.*;

/**
 * Composite Pattern: One row inside a Project Shelf.
 * Holds exactly one project represented by 3 clickable objects:
 * 1) Project Box (description, contribution, GitHub & live URLs)
 * 2) Demo Box (explanatory video, if available)
 * 3) Owner's Notes (customizable / repurposable explanation slot)
 */
public class ShelfRowComposite implements WorldComponent {
    private final String id;
    private final int rowIndex; // 1, 2, or 3
    private final ProjectDossier project;
    private final int x;
    private final int y;

    public ShelfRowComposite(String id, int rowIndex, ProjectDossier project, int x, int y) {
        this.id = id;
        this.rowIndex = rowIndex;
        this.project = project;
        this.x = x;
        this.y = y;
    }

    public ProjectDossier getProject() { return project; }
    public int getRowIndex() { return rowIndex; }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return project.getTitle(); }

    @Override
    public String getComponentType() { return "SHELF_ROW"; }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() { return y; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("rowIndex", rowIndex);
        row.put("projectId", project.getId());
        row.put("projectTitle", project.getTitle());
        row.put("status", project.getStatus() != null ? project.getStatus().name() : "ACTIVE");
        row.put("isFeatured", project.isFeatured());

        // 3 Clickable Objects per row
        List<Map<String, Object>> objects = new ArrayList<>();

        Map<String, Object> projectBox = new LinkedHashMap<>();
        projectBox.put("objectType", "PROJECT_BOX");
        projectBox.put("label", "Project Box");
        projectBox.put("projectId", project.getId());
        projectBox.put("title", project.getTitle());
        projectBox.put("bannerTheme", project.getBannerTheme());
        projectBox.put("roomCategory", project.getRoomCategory() != null ? project.getRoomCategory().name() : "SERVER_ROOM");
        projectBox.put("roomCategoryLabel", project.getRoomCategory() != null ? project.getRoomCategory().getDisplayName() : "Project");
        projectBox.put("status", project.getStatus() != null ? project.getStatus().name() : "ACTIVE");
        projectBox.put("developerRole", project.getDeveloperRole());
        projectBox.put("platform", project.getPlatform());
        projectBox.put("summary", project.getSummary());
        projectBox.put("readmeDetails", project.getReadmeDetails());
        projectBox.put("purpose", project.getPurpose());
        projectBox.put("ownerContribution", project.getOwnerContribution());
        projectBox.put("architectureNotes", project.getArchitectureNotes());
        projectBox.put("keyHighlights", project.getKeyHighlights());
        projectBox.put("githubUrl", project.getRepositoryUrl());
        projectBox.put("liveUrl", project.getDemoUrl());
        projectBox.put("paperUrl", project.getPaperUrl());
        projectBox.put("demoVideoUrl", project.getDemoVideoUrl());
        projectBox.put("setupGuidelines", project.getSetupGuidelines());
        projectBox.put("tools", project.getToolsAndTech());
        projectBox.put("stars", project.getStars());
        projectBox.put("forks", project.getForks());
        projectBox.put("coverage", project.getTestCoveragePercent());
        objects.add(projectBox);

        Map<String, Object> demoBox = new LinkedHashMap<>();
        demoBox.put("objectType", "DEMO_BOX");
        demoBox.put("label", "Demo Box");
        demoBox.put("projectId", project.getId());
        demoBox.put("title", project.getTitle());
        demoBox.put("hasVideo", project.getDemoVideoUrl() != null && !project.getDemoVideoUrl().isBlank());
        demoBox.put("demoVideoUrl", project.getDemoVideoUrl());
        demoBox.put("setupGuidelines", project.getSetupGuidelines());
        demoBox.put("liveUrl", project.getDemoUrl());
        demoBox.put("paperUrl", project.getPaperUrl());
        objects.add(demoBox);

        Map<String, Object> notesBox = new LinkedHashMap<>();
        notesBox.put("objectType", "OWNER_NOTES");
        notesBox.put("label", formatSlotLabel(project.getNoteSlotType()));
        notesBox.put("projectId", project.getId());
        notesBox.put("title", project.getTitle());
        notesBox.put("slotType", project.getNoteSlotType());
        notesBox.put("notes", project.getOwnerNotes());
        objects.add(notesBox);

        row.put("objects", objects);
        return row;
    }

    private String formatSlotLabel(String slotType) {
        if ("ARCHITECTURE_DECISIONS".equals(slotType)) return "Architecture Notes";
        if ("BENCHMARKS".equals(slotType)) return "Benchmarks & Metrics";
        if ("LESSONS_LEARNED".equals(slotType)) return "Lessons Learned";
        return "Owner's Notes";
    }
}
