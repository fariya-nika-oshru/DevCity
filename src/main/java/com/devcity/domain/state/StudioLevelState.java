package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.Arrays;
import java.util.List;

public class StudioLevelState implements LevelState {

    @Override
    public DeveloperLevel getLevel() {
        return DeveloperLevel.STUDIO;
    }

    @Override
    public int getMinScore() {
        return 0;
    }

    @Override
    public int getMaxRooms() {
        return 1;
    }

    @Override
    public List<String> getUnlockedPerks() {
        return Arrays.asList("Single Studio Room", "Basic Project Pedestals", "Open World Plaza Citizen");
    }

    @Override
    public String getExteriorFacadeSprite() {
        return "building_studio";
    }

    @Override
    public void onLevelAssigned(Developer developer) {
        developer.setLevel(DeveloperLevel.STUDIO);
    }
}
