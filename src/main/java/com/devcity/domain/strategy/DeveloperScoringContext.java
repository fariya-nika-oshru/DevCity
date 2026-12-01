package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.ScoreBreakdown;
import java.util.ArrayList;
import java.util.List;

/**
 * Strategy Context: Coordinates multiple ScoringStrategy instances
 * to compute an explainable score breakdown and calculate level tier.
 */
public class DeveloperScoringContext {
    private final List<ScoringStrategy> strategies = new ArrayList<>();

    public DeveloperScoringContext() {
        // Register default strategy dimensions
        strategies.add(new ConsistencyScoringStrategy());
        strategies.add(new BreadthScoringStrategy());
        strategies.add(new DepthScoringStrategy());
        strategies.add(new TeamworkScoringStrategy());
    }

    public void addStrategy(ScoringStrategy strategy) {
        strategies.add(strategy);
    }

    public ScoreBreakdown evaluate(Developer developer, List<ProjectDossier> projects, List<String> antiCheatLogs) {
        double consistency = 0;
        double breadth = 0;
        double depth = 0;
        double teamwork = 0;
        StringBuilder explanation = new StringBuilder();

        for (ScoringStrategy strategy : strategies) {
            double score = strategy.calculate(developer, projects);
            String dim = strategy.getDimensionName();
            if ("Consistency".equalsIgnoreCase(dim)) consistency = score;
            else if ("Breadth".equalsIgnoreCase(dim)) breadth = score;
            else if ("Depth".equalsIgnoreCase(dim)) depth = score;
            else if ("Teamwork".equalsIgnoreCase(dim)) teamwork = score;

            explanation.append("• ").append(dim).append(" (").append((int) score).append("/100): ")
                    .append(strategy.getExplanation(score)).append("\n");
        }

        // Weighted composite score: Consistency (25%), Breadth (25%), Depth (30%), Teamwork (20%)
        double composite = (consistency * 0.25) + (breadth * 0.25) + (depth * 0.30) + (teamwork * 0.20);

        DeveloperLevel level;
        if (composite >= 80.0) {
            level = DeveloperLevel.HOUSE;
        } else if (composite >= 65.0) {
            level = DeveloperLevel.TOWNHOUSE;
        } else if (composite >= 45.0) {
            level = DeveloperLevel.APARTMENT;
        } else {
            level = DeveloperLevel.STUDIO;
        }

        return new ScoreBreakdown(consistency, breadth, depth, teamwork, composite, level, explanation.toString(), antiCheatLogs);
    }
}
