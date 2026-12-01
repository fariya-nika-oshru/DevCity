package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import java.util.List;

/**
 * Strategy Pattern: Interface for pluggable scoring algorithms.
 * Allows independent calculation and tuning of each portfolio dimension.
 */
public interface ScoringStrategy {
    String getDimensionName();
    double calculate(Developer developer, List<ProjectDossier> projects);
    String getExplanation(double score);
}
