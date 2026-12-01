package com.devcity.domain.decorator;

import com.devcity.domain.composite.ProjectPedestal;
import java.util.Map;

/**
 * Concrete Decorator: Adds a cyberpunk animated neon glow aura.
 */
public class NeonGlowDecorator extends ProjectDecorator {
    private final String neonHexColor;

    public NeonGlowDecorator(ProjectPedestal wrappedPedestal, String neonHexColor) {
        super(wrappedPedestal);
        this.neonHexColor = neonHexColor;
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("hasNeonGlow", true);
        meta.put("glowColor", neonHexColor);
        return meta;
    }
}
