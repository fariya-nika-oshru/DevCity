package com.devcity.domain.composite;

import java.util.HashMap;
import java.util.Map;

/**
 * Base abstract class for interactive leaf objects in the pixel world.
 */
public abstract class InteractiveObject implements WorldComponent {
    protected String id;
    protected String name;
    protected String description;
    protected int x;
    protected int y;
    protected String spriteKey;
    protected String interactionPrompt; // e.g. "[E] Inspect Project Dossier"

    public InteractiveObject(String id, String name, String description, int x, int y, String spriteKey, String interactionPrompt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.x = x;
        this.y = y;
        this.spriteKey = spriteKey;
        this.interactionPrompt = interactionPrompt;
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    @Override
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public String getDescription() { return description; }
    public String getSpriteKey() { return spriteKey; }
    public String getInteractionPrompt() { return interactionPrompt; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = new HashMap<>();
        meta.put("id", id);
        meta.put("name", name);
        meta.put("description", description);
        meta.put("type", getComponentType());
        meta.put("x", x);
        meta.put("y", y);
        meta.put("spriteKey", spriteKey);
        meta.put("interactionPrompt", interactionPrompt);
        return meta;
    }
}
