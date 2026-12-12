package com.devcity.domain.composite;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Composite Pattern: A physical Project Shelf inside a Room.
 * Each shelf contains up to 3 rows (one project per row).
 * Rooms with more than 3 projects automatically instantiate additional shelves.
 */
public class ShelfComposite implements WorldComponent {
    private final String id;
    private final String name;
    private final int shelfIndex;
    private final int x;
    private final int y;
    private final List<ShelfRowComposite> rows = new ArrayList<>();

    public ShelfComposite(String id, int shelfIndex, int x, int y) {
        this.id = id;
        this.shelfIndex = shelfIndex;
        this.name = "Project Shelf #" + shelfIndex;
        this.x = x;
        this.y = y;
    }

    public void addRow(ShelfRowComposite row) {
        if (rows.size() >= 3) {
            throw new IllegalStateException("A shelf holds at most 3 rows.");
        }
        rows.add(row);
    }

    public List<ShelfRowComposite> getRows() { return rows; }
    public int getShelfIndex() { return shelfIndex; }

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    @Override
    public String getComponentType() { return "PROJECT_SHELF"; }

    @Override
    public int getX() { return x; }

    @Override
    public int getY() { return y; }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("id", id);
        meta.put("name", name);
        meta.put("shelfIndex", shelfIndex);
        meta.put("type", getComponentType());
        meta.put("x", x);
        meta.put("y", y);
        meta.put("maxRows", 3);
        meta.put("rows", rows.stream().map(ShelfRowComposite::toVisualMetadata).collect(Collectors.toList()));
        return meta;
    }
}
