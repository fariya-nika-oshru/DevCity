package com.devcity.domain.model;

/**
 * Skill-shaped room types: an apartment's rooms reflect the developer's actual stack.
 */
public enum RoomType {
    SERVER_ROOM("Backend Server Room", "APIs, Microservices & Distributed Databases", 0x3b82f6),
    STUDIO("Frontend & UX Studio", "Interactive UI, Design Systems & Web Graphics", 0xec4899),
    LAB("AI & ML Lab", "Neural Models, Data Pipelines & Experiments", 0x10b981),
    VAULT("Security & CTF Vault", "Cryptography, Penetration Testing & Capture The Flag", 0xef4444),
    DOJO("CP & Algorithm Dojo", "Competitive Programming, Problem Solving & 1v1 Duels", 0x06b6d4),
    GARAGE("Systems & DevOps Garage", "Containers, CI/CD & Cloud Infrastructure", 0xf59e0b),
    TROPHY_HALL("Trophy & Streak Hall", "Medals, Green Streak Grid & Achievements", 0x8b5cf6);

    private final String displayName;
    private final String description;
    private final int themeColor;

    RoomType(String displayName, String description, int themeColor) {
        this.displayName = displayName;
        this.description = description;
        this.themeColor = themeColor;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getThemeColor() { return themeColor; }
}
