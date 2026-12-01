package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.Arrays;
import java.util.List;

public class HouseLevelState implements LevelState {

    @Override
    public DeveloperLevel getLevel() {
        return DeveloperLevel.HOUSE;
    }

    @Override
    public int getMinScore() {
        return 80;
    }

    @Override
    public int getMaxRooms() {
        return 5;
    }

    @Override
    public List<String> getUnlockedPerks() {
        return Arrays.asList("Grand Trophy Hall & Medals Wall", "Private Plaza Entrance Address", "Cyberpunk Neon Aura", "Custom Memento History Layouts");
    }

    @Override
    public String getExteriorFacadeSprite() {
        return "building_house";
    }

    @Override
    public void onLevelAssigned(Developer developer) {
        developer.setLevel(DeveloperLevel.HOUSE);
    }
}
