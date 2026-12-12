package com.devcity.domain.strategy;

import com.devcity.domain.model.CityDistrict;
import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;

import java.util.*;

/**
 * Strategy Pattern: Skill-Shaped Home Layout Strategy.
 * Each resident's apartment gets ONE room for EACH kind of work they have done
 * (e.g., ML -> Lab, Frontend -> Artistic Studio, Design -> Creative Room,
 * Database/Server -> Server Room, plus specialized rooms for all other CS fields).
 */
public class StackDrivenLayoutStrategy implements SkillShapedLayoutStrategy {

    @Override
    public List<RoomType> determineRoomBlueprint(Developer developer) {
        LinkedHashSet<RoomType> rooms = new LinkedHashSet<>();

        // Always start with the resident's primary neighborhood specialty room
        rooms.add(getDistrictPrimaryRoom(developer.getDistrict()));

        // Add one room for every distinct kind of project work they have done
        if (developer.getProjects() != null) {
            for (ProjectDossier project : developer.getProjects()) {
                if (project.getRoomCategory() != null) {
                    rooms.add(project.getRoomCategory());
                }
            }
        }

        // If the resident has visual works (posters/postcards), ensure they have a Creative Design Room
        if (developer.getVisualWorks() != null && !developer.getVisualWorks().isEmpty()) {
            rooms.add(RoomType.CREATIVE_ROOM);
        }

        return new ArrayList<>(rooms);
    }

    private RoomType getDistrictPrimaryRoom(CityDistrict district) {
        if (district == null) return RoomType.SERVER_ROOM;
        switch (district) {
            case AI_ML: return RoomType.LAB;
            case RESEARCH: return RoomType.RESEARCH_STUDY;
            case COMPETITIVE_PROGRAMMING: return RoomType.DOJO;
            case FRONTEND: return RoomType.STUDIO;
            case BACKEND:
            case DATA_DB: return RoomType.SERVER_ROOM;
            case DESIGN: return RoomType.CREATIVE_ROOM;
            case MOBILE: return RoomType.MOBILE_LOUNGE;
            case GAME_DEV: return RoomType.GAME_WORKSHOP;
            case DEVOPS_CLOUD: return RoomType.GARAGE;
            case CYBERSECURITY: return RoomType.VAULT;
            case EMBEDDED_IOT: return RoomType.HARDWARE_BENCH;
            case OPEN_SOURCE:
            default: return RoomType.COMMONS;
        }
    }
}
