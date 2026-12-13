package com.devcity.domain.memento;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Memento Pattern: Preserves an immutable snapshot of a developer's
 * apartment layout, room configurations, and item coordinates.
 */
public class ApartmentMemento implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String snapshotId;
    private final String timestamp;
    private final String homeId;
    private final Map<String, int[]> objectPositions;

    public ApartmentMemento(String snapshotId, String timestamp, String homeId, Map<String, int[]> objectPositions) {
        this.snapshotId = snapshotId;
        this.timestamp = timestamp;
        this.homeId = homeId;
        this.objectPositions = new HashMap<>(objectPositions);
    }

    public String getSnapshotId() { return snapshotId; }
    public String getTimestamp() { return timestamp; }
    public String getHomeId() { return homeId; }
    public Map<String, int[]> getObjectPositions() { return new HashMap<>(objectPositions); }
}
