package com.devcity.domain.composite;

import java.util.Map;

/**
 * Composite Pattern: Component interface representing any element in the DevCity world,
 * whether it's a full home, a room, or an interactive pixel object inside a room.
 */
public interface WorldComponent {
    String getId();
    String getName();
    String getComponentType(); // HOME, ROOM, INTERACTIVE_OBJECT, DECORATION
    int getX();
    int getY();
    Map<String, Object> toVisualMetadata();
}
