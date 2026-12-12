package com.devcity.domain.model;

/**
 * Skill-shaped rooms: each resident's apartment has one room for each kind of work they have done.
 */
public enum RoomType {
    LAB("ML Lab", "Machine learning models, GPU training & neural experiments", 0x10b981, "🤖"),
    RESEARCH_STUDY("Research Study", "Papers, formal proofs, experimental benchmarks & notes", 0x6366f1, "🔬"),
    DOJO("Algorithm Dojo", "Competitive programming, data structures & contest solutions", 0x06b6d4, "⚡"),
    STUDIO("Artistic Studio", "Front-end architecture, interactive canvas & web experiences", 0xec4899, "🎨"),
    SERVER_ROOM("Server & Database Room", "Back-end services, APIs & database clusters", 0x3b82f6, "🖥️"),
    CREATIVE_ROOM("Creative Design Room", "UI/UX systems, posters, postcards & graphic design", 0xf43f5e, "🖼️"),
    MOBILE_LOUNGE("Mobile Device Lounge", "iOS, Android & cross-platform mobile builds", 0x8b5cf6, "📱"),
    GAME_WORKSHOP("Game Engine Workshop", "3D rendering, physics engines & game prototypes", 0xa855f7, "🎮"),
    GARAGE("DevOps & Cloud Garage", "Containers, CI/CD pipelines & cloud infrastructure", 0xf59e0b, "☁️"),
    VAULT("Security Vault", "Cryptography, threat analysis & cybersecurity defense", 0xef4444, "🛡️"),
    HARDWARE_BENCH("Hardware & Robotics Bench", "Embedded firmware, IoT telemetry & robotics rigs", 0x84cc16, "🦾"),
    COMMONS("Open Source Commons", "Maintained libraries, community PRs & SDKs", 0x22c55e, "🌐");

    private final String displayName;
    private final String description;
    private final int themeColor;
    private final String icon;

    RoomType(String displayName, String description, int themeColor, String icon) {
        this.displayName = displayName;
        this.description = description;
        this.themeColor = themeColor;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getThemeColor() { return themeColor; }
    public String getIcon() { return icon; }
}
