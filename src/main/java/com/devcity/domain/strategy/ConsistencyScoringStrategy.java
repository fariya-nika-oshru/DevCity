package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import java.util.List;

/**
 * Strategy: Consistency calculation based on sustained weekly activity,
 * daily coding streaks, and consistent problem-solving cadence.
 */
public class ConsistencyScoringStrategy implements ScoringStrategy {

    @Override
    public String getDimensionName() {
        return "Consistency";
    }

    @Override
    public double calculate(Developer developer, List<ProjectDossier> projects) {
        if (projects == null || projects.isEmpty()) return 15.0;
        long activeCount = projects.stream().filter(p -> p.getStatus() != null && !p.getStatus().name().equals("ARCHIVED")).count();
        double projectBase = Math.min(activeCount * 16.0, 55.0);
        double streakBonus = Math.min(developer.getCurrentStreakDays() * 1.2, 30.0);
        double solvedBonus = Math.min(developer.getProblemsSolved() * 0.15, 15.0);
        return Math.min(100.0, Math.max(10.0, projectBase + streakBonus + solvedBonus));
    }

    @Override
    public String getExplanation(double score) {
        if (score >= 85) return "High daily & weekly cadence: Strong green streak lines with steady project and problem-solving milestones.";
        if (score >= 60) return "Moderate consistency: Sustained activity with slight periodic gaps between project sprints.";
        return "Emerging cadence: Activity primarily focused in bursts; building a daily streak recommended.";
    }
}
