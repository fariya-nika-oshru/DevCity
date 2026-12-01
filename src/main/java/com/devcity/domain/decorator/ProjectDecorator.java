package com.devcity.domain.decorator;

import com.devcity.domain.composite.ProjectPedestal;
import java.util.Map;

/**
 * Decorator Pattern: Base decorator to add dynamic presentation perks,
 * borders, or glow animations to project pedestals without altering the core object.
 */
public abstract class ProjectDecorator extends ProjectPedestal {
    protected final ProjectPedestal wrappedPedestal;

    public ProjectDecorator(ProjectPedestal wrappedPedestal) {
        super(wrappedPedestal.getId(), wrappedPedestal.getProjectDossier(), wrappedPedestal.getX(), wrappedPedestal.getY(), wrappedPedestal.getSpriteKey());
        this.wrappedPedestal = wrappedPedestal;
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        return wrappedPedestal.toVisualMetadata();
    }
}
