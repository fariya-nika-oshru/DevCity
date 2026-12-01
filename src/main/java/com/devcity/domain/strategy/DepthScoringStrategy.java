package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import java.util.List;

/**
 * Strategy: Depth calculation evaluating code quality, unit test coverage,
 * design patterns, and architectural thoroughness.
 */
public class DepthScoringStrategy implements ScoringStrategy {

    @Override
    public String getDimensionName() {
        return "Depth";
    }

    @Override
    public double calculate(Developer developer, List<ProjectDossier> projects) {
        if (projects == null || projects.isEmpty()) return 25.0;

        double totalCoverage = 0;
        int patternCount = 0;
        for (ProjectDossier p : projects) {
            totalCoverage += p.getTestCoveragePercent();
            if (p.getDesignPatternsUsed() != null) {
                patternCount += p.getDesignPatternsUsed().size();
            }
        }
        double avgCoverage = totalCoverage / projects.size();
        double coveragePoints = avgCoverage * 0.6; // up to 60 pts
        double patternPoints = Math.min(patternCount * 7.0, 40.0); // up to 40 pts

        return Math.min(100.0, Math.max(15.0, coveragePoints + patternPoints));
    }

    @Override
    public String getExplanation(double score) {
        if (score >= 85) return "Enterprise rigour: High test coverage (>80%), clean architectural layering, and robust design pattern usage.";
        if (score >= 60) return "Solid engineering: Documented architecture, core automated tests, and structured object models.";
        return "Foundational depth: Functional prototypes requiring further unit testing and architectural refinement.";
    }
}
