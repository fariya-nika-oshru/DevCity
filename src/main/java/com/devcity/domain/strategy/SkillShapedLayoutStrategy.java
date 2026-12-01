package com.devcity.domain.strategy;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.DeveloperLevel;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.domain.model.RoomType;

import java.util.*;

/**
 * Strategy Pattern: Skill-Shaped Home Layout Strategy.
 * Analyzes a developer's actual project stack & skills so the apartment's rooms
 * physically reflect what they build (e.g., ML -> AI Lab, Security/CTF -> Vault,
 * Backend -> Server Room, CP -> Algorithm Dojo, Frontend -> Studio).
 */
public interface SkillShapedLayoutStrategy {
    List<RoomType> determineRoomBlueprint(Developer developer);
}
