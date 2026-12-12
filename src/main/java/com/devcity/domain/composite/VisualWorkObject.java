package com.devcity.domain.composite;

import com.devcity.domain.model.VisualWorkItem;
import java.util.Map;

/**
 * Leaf component in Composite pattern: Poster or Postcard displayed on the wall
 * inside a Creative Design Room.
 */
public class VisualWorkObject extends InteractiveObject {
    private final VisualWorkItem visualWork;

    public VisualWorkObject(String id, VisualWorkItem visualWork, int x, int y) {
        super(id, visualWork.getTitle(), visualWork.getDescription(), x, y,
                "POSTER".equalsIgnoreCase(visualWork.getMedium()) ? "visual_poster" : "visual_postcard",
                "Inspect " + visualWork.getMedium() + ": " + visualWork.getTitle());
        this.visualWork = visualWork;
    }

    public VisualWorkItem getVisualWork() { return visualWork; }

    @Override
    public String getComponentType() { return "VISUAL_WORK"; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("visualId", visualWork.getId());
        meta.put("medium", visualWork.getMedium());
        meta.put("toolUsed", visualWork.getToolUsed());
        meta.put("paletteColors", visualWork.getPaletteColors());
        meta.put("motif", visualWork.getMotif());
        return meta;
    }
}
