package com.devcity.domain.observer;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ScoreBreakdown;

/**
 * Observer Pattern: Listener interface for score updates, level promotions,
 * and unlocked skill medals.
 */
public interface ScoreObserver {
    void onScoreUpdated(Developer developer, ScoreBreakdown oldScore, ScoreBreakdown newScore);
    void onLevelUp(Developer developer, DeveloperLevel previousLevel, DeveloperLevel newLevel);
}
