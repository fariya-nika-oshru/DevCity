package com.devcity.domain.factory;

import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.composite.RoomComposite;
import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.RoomType;
import com.devcity.domain.strategy.SkillShapedLayoutStrategy;
import com.devcity.domain.strategy.StackDrivenLayoutStrategy;
import java.util.List;

/**
 * Factory for instantiating Skill-Shaped Developer Apartments.
 * Creates one room for each kind of work the resident has done.
 */
public class WorldEntityFactory {

    private static final SkillShapedLayoutStrategy DEFAULT_LAYOUT_STRATEGY = new StackDrivenLayoutStrategy();

    public static HomeComposite createDeveloperHome(Developer developer) {
        return createDeveloperHome(developer, DEFAULT_LAYOUT_STRATEGY);
    }

    public static HomeComposite createDeveloperHome(Developer developer, SkillShapedLayoutStrategy layoutStrategy) {
        DeveloperLevel level = developer.getLevel();
        String facade = "building_" + level.name().toLowerCase();
        HomeComposite home = new HomeComposite(
                "home-" + developer.getId(),
                developer.getDisplayName() + "'s Apartment",
                developer,
                developer.getHomeAddress(),
                developer.getX(),
                developer.getY(),
                facade
        );

        List<RoomType> blueprint = layoutStrategy.determineRoomBlueprint(developer);

        for (int i = 0; i < blueprint.size(); i++) {
            RoomType rt = blueprint.get(i);
            RoomComposite room = RoomFactory.createRoom(
                    rt,
                    "room-" + developer.getId() + "-" + rt.name().toLowerCase(),
                    i,
                    developer.getProjects(),
                    developer.getVisualWorks()
            );
            home.addRoom(room);
        }

        return home;
    }
}
