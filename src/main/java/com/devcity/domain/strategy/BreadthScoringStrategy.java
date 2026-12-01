package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Strategy: Breadth calculation measuring diversity of technologies,
 * programming languages, and room domains (Frontend, Backend, AI, DevOps).
 */
public class BreadthScoringStrategy implements ScoringStrategy {

    @Override
    public String getDimensionName() {
        return "Breadth";
    }

    @Override
    public double calculate(Developer developer, List<ProjectDossier> projects) {
        if (projects == null || projects.isEmpty()) return 20.0;
        Set<String> uniqueTools = new HashSet<>();
        Set<RoomType> coveredRooms = new HashSet<>();

        for (ProjectDossier p : projects) {
            if (p.getToolsAndTech() != null) {
                uniqueTools.addAll(p.getToolsAndTech());
            }
            if (p.getRoomCategory() != null) {
                coveredRooms.add(p.getRoomCategory());
            }
        }

        double roomScore = coveredRooms.size() * 18.0; // up to 72 for 4 rooms
        double toolsScore = Math.min(uniqueTools.size() * 4.0, 28.0);
        return Math.min(100.0, Math.max(10.0, roomScore + toolsScore));
    }

    @Override
    public String getExplanation(double score) {
        if (score >= 85) return "Polyglot versatility: Spans Frontend, Backend, AI/Data, and Cloud DevOps with multiple languages.";
        if (score >= 60) return "Multi-disciplinary: Competent across at least two major stack layers with diverse tooling.";
        return "Specialized focus: Primarily concentrated in a single technological domain.";
    }
}
