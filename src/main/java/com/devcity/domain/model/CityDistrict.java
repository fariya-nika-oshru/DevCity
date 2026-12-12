package com.devcity.domain.model;

/**
 * 13 CS & Engineering neighborhoods in DevCity.
 * Each neighborhood occupies a distinct 3D block sector (blockCol, blockRow) in the City View.
 */
public enum CityDistrict {
    AI_ML("AI / ML", "Neural networks, deep learning, LLMs & computer vision", 0x10b981, 0, 0, "🤖"),
    RESEARCH("Research", "Systems papers, formal methods & academic breakthroughs", 0x6366f1, 1, 0, "🔬"),
    COMPETITIVE_PROGRAMMING("Programming / Competitive Programming", "Algorithms, data structures & contest problem solving", 0x06b6d4, 2, 0, "⚡"),
    FRONTEND("Front-end Development", "Interactive web UIs, animations & browser rendering", 0xec4899, 3, 0, "🎨"),
    BACKEND("Back-end Development", "APIs, microservices, concurrency & distributed systems", 0x3b82f6, 4, 0, "⚙️"),

    DESIGN("UI/UX & Graphic Design", "Visual systems, typography, posters, postcards & Figma prototypes", 0xf43f5e, 0, 1, "✨"),
    MOBILE("Mobile App Development", "iOS, Android, Flutter & cross-platform mobile experiences", 0x8b5cf6, 1, 1, "📱"),
    GAME_DEV("Game Development", "3D engines, shaders, physics & interactive worlds", 0xa855f7, 2, 1, "🎮"),
    DATA_DB("Data & Databases", "Storage engines, query planners, analytics & data pipelines", 0x14b8a6, 3, 1, "🗄️"),
    DEVOPS_CLOUD("DevOps & Cloud", "Kubernetes, CI/CD automation, Terraform & observability", 0xf59e0b, 4, 1, "☁️"),

    CYBERSECURITY("Cybersecurity", "Application security, cryptography, CTF & threat defense", 0xef4444, 0, 2, "🛡️"),
    EMBEDDED_IOT("Embedded Systems, IoT & Robotics", "Firmware, microcontrollers, RTOS & autonomous robotics", 0x84cc16, 1, 2, "🦾"),
    OPEN_SOURCE("Open Source", "Community frameworks, developer tools & maintainer ecosystems", 0x22c55e, 2, 2, "🌐");

    private final String displayName;
    private final String themeDescription;
    private final int accentColor;
    private final int blockCol;
    private final int blockRow;
    private final String icon;

    CityDistrict(String displayName, String themeDescription, int accentColor, int blockCol, int blockRow, String icon) {
        this.displayName = displayName;
        this.themeDescription = themeDescription;
        this.accentColor = accentColor;
        this.blockCol = blockCol;
        this.blockRow = blockRow;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String getThemeDescription() { return themeDescription; }
    public int getAccentColor() { return accentColor; }
    public int getBlockCol() { return blockCol; }
    public int getBlockRow() { return blockRow; }
    public String getIcon() { return icon; }
}
