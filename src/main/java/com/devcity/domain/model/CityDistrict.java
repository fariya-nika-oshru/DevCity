package com.devcity.domain.model;

/**
 * Neighborhood clusters in DevCity organized by developer domain interest
 * so the open world has real community structure rather than a flat list.
 */
public enum CityDistrict {
    AI_STREET("AI Street", "Machine Learning, Neural Nets & Data Science", 0x10b981, 10, 12),
    CP_STREET("CP Street", "Competitive Programming, Algorithms & Problem Solving", 0x3b82f6, 46, 12),
    WEB_STREET("Web Street", "Frontend, Full-Stack & Design Systems", 0xec4899, 28, 12),
    SECURITY_ALLEY("Security & CTF Alley", "Cybersecurity, Cryptography & Ethical Hacking", 0xef4444, 10, 32),
    SYSTEMS_AVE("Systems & Cloud Ave", "Backend Infrastructure, Distributed Systems & DevOps", 0xf59e0b, 46, 32);

    private final String displayName;
    private final String themeDescription;
    private final int accentColor;
    private final int anchorX;
    private final int anchorY;

    CityDistrict(String displayName, String themeDescription, int accentColor, int anchorX, int anchorY) {
        this.displayName = displayName;
        this.themeDescription = themeDescription;
        this.accentColor = accentColor;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
    }

    public String getDisplayName() { return displayName; }
    public String getThemeDescription() { return themeDescription; }
    public int getAccentColor() { return accentColor; }
    public int getAnchorX() { return anchorX; }
    public int getAnchorY() { return anchorY; }
}
