package com.devcity.domain.state;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import java.util.Arrays;
import java.util.List;

public class ApartmentLevelState implements LevelState {

    @Override
    public DeveloperLevel getLevel() {
        return DeveloperLevel.APARTMENT;
    }

    @Override
    public int getMinScore() {
        return 45;
    }

    @Override
    public int getMaxRooms() {
        return 2;
    }

    @Override
    public List<String> getUnlockedPerks() {
        return Arrays.asList("Workshop (Backend Room)", "Studio (Frontend Room)", "Dual Pedestal Display", "Decorations Package");
    }

    @Override
    public String getExteriorFacadeSprite() {
        return "building_apartment";
    }

    @Override
    public void onLevelAssigned(Developer developer) {
        developer.setLevel(DeveloperLevel.APARTMENT);
    }
}
