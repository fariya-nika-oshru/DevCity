package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.Arrays;
import java.util.List;

public class TownhouseLevelState implements LevelState {

    @Override
    public DeveloperLevel getLevel() {
        return DeveloperLevel.TOWNHOUSE;
    }

    @Override
    public int getMinScore() {
        return 65;
    }

    @Override
    public int getMaxRooms() {
        return 4;
    }

    @Override
    public List<String> getUnlockedPerks() {
        return Arrays.asList("Lab (Data & AI)", "Garage (Cloud & DevOps)", "Featured Project Golden Showcase", "Sound Synthesis System");
    }

    @Override
    public String getExteriorFacadeSprite() {
        return "building_townhouse";
    }

    @Override
    public void onLevelAssigned(Developer developer) {
        developer.setLevel(DeveloperLevel.TOWNHOUSE);
    }
}
