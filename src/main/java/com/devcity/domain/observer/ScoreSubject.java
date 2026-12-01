package com.devcity.domain.observer;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ScoreBreakdown;
import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern: Subject that maintains list of observers and broadcasts events.
 */
public class ScoreSubject {
    private final List<ScoreObserver> observers = new ArrayList<>();

    public void attach(ScoreObserver observer) {
        observers.add(observer);
    }

    public void detach(ScoreObserver observer) {
        observers.remove(observer);
    }

    public void notifyScoreChanged(Developer developer, ScoreBreakdown oldScore, ScoreBreakdown newScore) {
        for (ScoreObserver obs : observers) {
            obs.onScoreUpdated(developer, oldScore, newScore);
        }
    }

    public void notifyLevelUp(Developer developer, DeveloperLevel prev, DeveloperLevel curr) {
        for (ScoreObserver obs : observers) {
            obs.onLevelUp(developer, prev, curr);
        }
    }
}
