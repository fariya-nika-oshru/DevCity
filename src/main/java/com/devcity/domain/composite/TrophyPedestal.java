package com.devcity.domain.composite;

import com.devcity.domain.model.SkillMedal;
import java.util.Map;

/**
 * Leaf component in the Composite pattern: An interactive trophy stand
 * displaying a developer's achievements and verified skill medals.
 */
public class TrophyPedestal extends InteractiveObject {
    private final SkillMedal medal;

    public TrophyPedestal(String id, SkillMedal medal, int x, int y, String spriteKey) {
        super(id, medal.getTitle(), medal.getDescription(), x, y, spriteKey, "[E] View Medal: " + medal.getTitle());
        this.medal = medal;
    }

    public SkillMedal getMedal() {
        return medal;
    }

    @Override
    public String getComponentType() {
        return "TROPHY_PEDESTAL";
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("medalId", medal.getId());
        meta.put("category", medal.getCategory());
        meta.put("rarity", medal.getRarity());
        meta.put("icon", medal.getIcon());
        meta.put("criteria", medal.getCriteria());
        meta.put("unlocked", medal.isUnlocked());
        return meta;
    }
}
