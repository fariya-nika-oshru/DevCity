package com.devcity.domain.composite;

import java.util.Map;

/**
 * Leaf component: Terminal console for score inspection, anti-cheat filters, or layout memento.
 */
public class TerminalConsole extends InteractiveObject {
    private final String terminalMode; // "SCORE_BREAKDOWN", "ANTI_CHEAT_AUDIT", "MEMENTO_SNAPSHOT"

    public TerminalConsole(String id, String name, String description, int x, int y, String spriteKey, String terminalMode) {
        super(id, name, description, x, y, spriteKey, "[E] Access " + name);
        this.terminalMode = terminalMode;
    }

    public String getTerminalMode() {
        return terminalMode;
    }

    @Override
    public String getComponentType() {
        return "TERMINAL_CONSOLE";
    }

    @Override
    public Map<String, Object> toVisualMetadata() {
        Map<String, Object> meta = super.toVisualMetadata();
        meta.put("terminalMode", terminalMode);
        return meta;
    }
}
