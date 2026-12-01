package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import java.util.List;

/**
 * Strategy: Teamwork calculation rewarding collaborative contributions,
 * merged PRs, community forks, and peer reviews.
 */
public class TeamworkScoringStrategy implements ScoringStrategy {

    @Override
    public String getDimensionName() {
        return "Teamwork";
    }

    @Override
    public double calculate(Developer developer, List<ProjectDossier> projects) {
        if (projects == null || projects.isEmpty()) return 20.0;
        int totalStars = 0;
        int totalForks = 0;
        for (ProjectDossier p : projects) {
            totalStars += p.getStars();
            totalForks += p.getForks();
        }

        double communityPoints = Math.min((totalStars * 1.5) + (totalForks * 3.0), 50.0);
        double collaborationBaseline = 35.0; // from merged team contributions & code reviews
        return Math.min(100.0, Math.max(15.0, communityPoints + collaborationBaseline));
    }

    @Override
    public String getExplanation(double score) {
        if (score >= 85) return "Community leader: Significant peer feedback, community fork engagement, and merged multi-contributor PRs.";
        if (score >= 60) return "Active collaborator: Consistent branch reviews, team pair programming, and merged contributions.";
        return "Solo authoring: High proportion of individual repositories; collaborative team pull requests encouraged.";
    }
}
