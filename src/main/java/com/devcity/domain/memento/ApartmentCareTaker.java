package com.devcity.domain.memento;

import java.util.ArrayList;
import java.util.List;

/**
 * CareTaker in Memento Pattern: Manages history of apartment layout snapshots
 * enabling undo/redo or restoration of earlier layouts.
 */
public class ApartmentCareTaker {
    private final List<ApartmentMemento> history = new ArrayList<>();

    public void saveSnapshot(ApartmentMemento memento) {
        history.add(memento);
    }

    public ApartmentMemento getLatestSnapshot() {
        if (history.isEmpty()) return null;
        return history.get(history.size() - 1);
    }

    public List<ApartmentMemento> getHistory() {
        return new ArrayList<>(history);
    }
}
