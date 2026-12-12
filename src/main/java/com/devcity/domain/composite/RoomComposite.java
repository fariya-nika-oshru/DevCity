package com.devcity.domain.composite;

import com.devcity.domain.model.RoomType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Composite pattern: Represents a skill-shaped room inside a resident's apartment.
 * Contains field-appropriate furniture, 3-row project shelves, and (for Design rooms) visual works.
 */
public class RoomComposite implements WorldComponent {
    private String id;
    private String name;
    private RoomType roomType;
    private int x;
    private int y;
    private int width;
    private int height;
    private String floorTexture;
    private String wallTexture;
    private final List<WorldComponent> children = new ArrayList<>();
    private final List<ShelfComposite> shelves = new ArrayList<>();
    private final List<VisualWorkObject> visualWorks = new ArrayList<>();

    public RoomComposite(String id, String name, RoomType roomType, int x, int y, int width, int height, String floorTexture, String wallTexture) {
        this.id = id;
        this.name = name;
        this.roomType = roomType;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.floorTexture = floorTexture;
        this.wallTexture = wallTexture;
    }

    public void addComponent(WorldComponent component) { this.children.add(component); }
    public void addShelf(ShelfComposite shelf) { this.shelves.add(shelf); }
    public void addVisualWork(VisualWorkObject visualWork) { this.visualWorks.add(visualWork); }

    public List<WorldComponent> getChildren() { return children; }
    public List<ShelfComposite> getShelves() { return shelves; }
    public List<VisualWorkObject> getVisualWorks() { return visualWorks; }
    public RoomType getRoomType() { return roomType; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getFloorTexture() { return floorTexture; }
    public String getWallTexture() { return wallTexture; }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getComponentType() { return "ROOM"; }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() { return y; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = new HashMap<>();
        meta.put("id", id);
        meta.put("name", name);
        meta.put("roomType", roomType.name());
        meta.put("roomDescription", roomType.getDescription());
        meta.put("roomIcon", roomType.getIcon());
        meta.put("type", getComponentType());
        meta.put("x", x);
        meta.put("y", y);
        meta.put("width", width);
        meta.put("height", height);
        meta.put("floorTexture", floorTexture);
        meta.put("wallTexture", wallTexture);
        meta.put("themeColor", String.format("#%06X", roomType.getThemeColor()));
        meta.put("children", children.stream().map(WorldComponent::toVisualMetadata).collect(Collectors.toList()));
        meta.put("shelves", shelves.stream().map(ShelfComposite::toVisualMetadata).collect(Collectors.toList()));
        meta.put("visualWorks", visualWorks.stream().map(VisualWorkObject::toVisualMetadata).collect(Collectors.toList()));
        return meta;
    }
}
