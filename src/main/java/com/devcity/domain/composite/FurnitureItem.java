package com.devcity.domain.composite;

import java.util.Map;

/**
 * Leaf component representing furniture and decorative items in the apartment rooms
 * (e.g., server racks, workbenches, design easels, hologram pods, couches).
 */
public class FurnitureItem extends InteractiveObject {
    private final boolean solidCollision;

    public FurnitureItem(String id, String name, String description, int x, int y, String spriteKey, boolean solidCollision) {
        super(id, name, description, x, y, spriteKey, "[E] " + name);
        this.solidCollision = solidCollision;
    }

    public boolean isSolidCollision() {
        return solidCollision;
    }

    @Override
    public String getComponentType() {
        return "FURNITURE";
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("solidCollision", solidCollision);
        return meta;
    }
}
