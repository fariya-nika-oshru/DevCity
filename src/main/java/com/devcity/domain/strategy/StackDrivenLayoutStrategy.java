package com.devcity.domain.strategy;

import com.devcity.domain.model.CityDistrict;
import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Ranks RoomTypes by the developer's actual project portfolio frequency and district specialty,
 * capped by the room allowance of their unlocked DeveloperLevel (Studio=1, Apartment=2, Townhouse=4, House=5+).
 */
public class StackDrivenLayoutStrategy implements SkillShapedLayoutStrategy {

    @Override
    public List<RoomType> determineRoomBlueprint(Developer developer) {
        Map<RoomType, Integer> weightMap = new EnumMap<>(RoomType.class);

        // Weight rooms by actual projects
        if (developer.getProjects() != null) {
            for (ProjectDossier project : developer.getProjects()) {
                RoomType cat = project.getRoomCategory();
                if (cat != null && cat != RoomType.TROPHY_HALL) {
                    weightMap.merge(cat, project.isFeatured() ? 3 : 2, Integer::sum);
                }
            }
        }

        // District affinity tie-breaker so neighborhood reflects core identity
        RoomType districtDefault = getDistrictPrimaryRoom(developer.getDistrict());
        weightMap.merge(districtDefault, 1, Integer::sum);

        // Sort room types descending by skill weight
        List<RoomType> rankedRooms = weightMap.entrySet().stream()
                .sorted(Map.Entry.<RoomType, Integer>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int maxRooms = developer.getLevel() != null ? developer.getLevel().getMaxRooms() : 1;
        List<RoomType> selected = new ArrayList<>();

        for (RoomType rt : rankedRooms) {
            if (selected.size() >= Math.max(1, maxRooms - (developer.getLevel() == DeveloperLevel.HOUSE ? 1 : 0))) {
                break;
            }
            selected.add(rt);
        }

        // House or Townhouse with medals gets the Trophy & Streak Hall
        if (developer.getLevel() == DeveloperLevel.HOUSE || (developer.getLevel() == DeveloperLevel.TOWNHOUSE && selected.size() < maxRooms)) {
            if (!selected.contains(RoomType.TROPHY_HALL)) {
                selected.add(RoomType.TROPHY_HALL);
            }
        }

        if (selected.isEmpty()) {
            selected.add(districtDefault);
        }
        return selected;
    }

    private RoomType getDistrictPrimaryRoom(CityDistrict district) {
        if (district == null) return RoomType.SERVER_ROOM;
        switch (district) {
            case AI_STREET: return RoomType.LAB;
            case CP_STREET: return RoomType.DOJO;
            case WEB_STREET: return RoomType.STUDIO;
            case SECURITY_ALLEY: return RoomType.VAULT;
            case SYSTEMS_AVE:
            default: return RoomType.SERVER_ROOM;
        }
    }
}
