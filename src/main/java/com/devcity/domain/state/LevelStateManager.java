package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.HashMap;
import java.util.Map;

/**
 * State Manager: Maps DeveloperLevel enum to active LevelState behavioral object.
 */
public class LevelStateManager {
    private final Map<DeveloperLevel, LevelState> stateMap = new HashMap<>();

    public LevelStateManager() {
        stateMap.put(DeveloperLevel.STUDIO, new StudioLevelState());
        stateMap.put(DeveloperLevel.APARTMENT, new ApartmentLevelState());
        stateMap.put(DeveloperLevel.TOWNHOUSE, new TownhouseLevelState());
        stateMap.put(DeveloperLevel.HOUSE, new HouseLevelState());
    }

    public LevelState getState(DeveloperLevel level) {
        return stateMap.getOrDefault(level, stateMap.get(DeveloperLevel.STUDIO));
    }

    public LevelState getStateForScore(double score) {
        if (score >= 80.0) return stateMap.get(DeveloperLevel.HOUSE);
        if (score >= 65.0) return stateMap.get(DeveloperLevel.TOWNHOUSE);
        if (score >= 45.0) return stateMap.get(DeveloperLevel.APARTMENT);
        return stateMap.get(DeveloperLevel.STUDIO);
    }

    public void applyState(Developer developer, DeveloperLevel level) {
        LevelState state = getState(level);
        state.onLevelAssigned(developer);
    }
}
