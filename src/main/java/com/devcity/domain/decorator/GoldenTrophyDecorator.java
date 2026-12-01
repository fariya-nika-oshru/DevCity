package com.devcity.domain.decorator;

import com.devcity.domain.composite.ProjectPedestal;
import java.util.Map;

/**
 * Concrete Decorator: Adds a radiant golden border and trophy emblem
 * to a developer's featured flagship repository.
 */
public class GoldenTrophyDecorator extends ProjectDecorator {

    public GoldenTrophyDecorator(ProjectPedestal wrappedPedestal) {
        super(wrappedPedestal);
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("hasGoldenBorder", true);
        meta.put("perkBadge", "🏆 Flagship Project");
        meta.put("auraEffect", "GOLDEN_SHINE");
        return meta;
    }
}
