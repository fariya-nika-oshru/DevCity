package com.devcity.domain.observer;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ScoreBreakdown;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Observer: Records notifications and alerts when developer scores or levels change.
 */
public class LevelUpNotifier implements ScoreObserver {
    private final List<String> notifications = new ArrayList<>();

    @Override
    public void onScoreUpdated(Developer developer, ScoreBreakdown oldScore, ScoreBreakdown newScore) {
        String msg = "Score updated for " + developer.getDisplayName() + ": " +
                String.format("%.1f", newScore.getCompositeScore()) + "/100 (" + newScore.getCalculatedLevel().getTitle() + ")";
        notifications.add(msg);
    }

    @Override
    public void onLevelUp(Developer developer, DeveloperLevel previousLevel, DeveloperLevel newLevel) {
        String msg = "CONGRATULATIONS! " + developer.getDisplayName() + " advanced from " +
                previousLevel.getTitle() + " to " + newLevel.getTitle() + "! New rooms & perks unlocked.";
        notifications.add(msg);
        developer.setStatusMessage("Recently leveled up to " + newLevel.getTitle() + "!");
    }

    public List<String> getNotifications() {
        return new ArrayList<>(notifications);
    }
}
