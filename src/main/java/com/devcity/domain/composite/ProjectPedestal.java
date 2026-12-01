package com.devcity.domain.composite;

import com.devcity.domain.model.ProjectDossier;
import java.util.Map;

/**
 * Leaf component in the Composite pattern: An interactive project pedestal
 * displaying a developer's software repository and its full multimedia dossier.
 */
public class ProjectPedestal extends InteractiveObject {
    private final ProjectDossier projectDossier;

    public ProjectPedestal(String id, ProjectDossier projectDossier, int x, int y, String spriteKey) {
        super(id, projectDossier.getTitle(), projectDossier.getSummary(), x, y, spriteKey, "[E] Open Dossier: " + projectDossier.getTitle());
        this.projectDossier = projectDossier;
    }

    public ProjectDossier getProjectDossier() {
        return projectDossier;
    }

    @Override
    public String getComponentType() {
        return "PROJECT_PEDESTAL";
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("projectId", projectDossier.getId());
        meta.put("category", projectDossier.getRoomCategory().name());
        meta.put("status", projectDossier.getStatus().name());
        meta.put("isFeatured", projectDossier.isFeatured());
        meta.put("testCoverage", projectDossier.getTestCoveragePercent());
        meta.put("tools", projectDossier.getToolsAndTech());
        meta.put("patterns", projectDossier.getDesignPatternsUsed());
        meta.put("hasDemoVideo", projectDossier.getDemoVideoUrl() != null && !projectDossier.getDemoVideoUrl().isBlank());
        meta.put("hasLiveDemo", projectDossier.getDemoUrl() != null && !projectDossier.getDemoUrl().isBlank());
        return meta;
    }
}
