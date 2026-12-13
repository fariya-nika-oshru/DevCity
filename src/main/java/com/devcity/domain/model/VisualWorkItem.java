package com.devcity.domain.model;

import java.io.Serializable;
import java.util.List;

/**
 * Visual work displayed inside Creative / Design rooms (e.g., posters, postcards).
 */
public class VisualWorkItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String medium; // "POSTER" or "POSTCARD"
    private String toolUsed; // e.g., "Figma", "Photoshop", "Illustrator"
    private String description;
    private List<String> paletteColors;
    private String motif; // "TYPOGRAPHY", "GEOMETRIC", "RETRO_WAVE", "GRID_SYSTEM"

    public VisualWorkItem() {}

    public VisualWorkItem(String id, String title, String medium, String toolUsed,
                          String description, List<String> paletteColors, String motif) {
        this.id = id;
        this.title = title;
        this.medium = medium;
        this.toolUsed = toolUsed;
        this.description = description;
        this.paletteColors = paletteColors;
        this.motif = motif;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMedium() { return medium; }
    public void setMedium(String medium) { this.medium = medium; }
    public String getToolUsed() { return toolUsed; }
    public void setToolUsed(String toolUsed) { this.toolUsed = toolUsed; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getPaletteColors() { return paletteColors; }
    public void setPaletteColors(List<String> paletteColors) { this.paletteColors = paletteColors; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
}
