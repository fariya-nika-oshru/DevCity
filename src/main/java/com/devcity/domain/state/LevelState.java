package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.List;

/**
 * State Pattern: Defines level-dependent behaviors, room limits, and unlocked perks.
 */
public interface LevelState {
    DeveloperLevel getLevel();
    int getMinScore();
    int getMaxRooms();
    List<String> getUnlockedPerks();
    String getExteriorFacadeSprite();
    void onLevelAssigned(Developer developer);
}
