package com.devcity.domain.model;

import java.io.Serializable;

public class SkillMedal implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String category;
    private String rarity; // COMMON, RARE, EPIC, LEGENDARY
    private String icon;
    private String description;
    private String criteria;
    private boolean unlocked;
    private String unlockedAt;

    public SkillMedal() {}

    public SkillMedal(String id, String title, String category, String rarity, String icon, String description, String criteria, boolean unlocked, String unlockedAt) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.rarity = rarity;
        this.icon = icon;
        this.description = description;
        this.criteria = criteria;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCriteria() { return criteria; }
    public void setCriteria(String criteria) { this.criteria = criteria; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public String getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(String unlockedAt) { this.unlockedAt = unlockedAt; }
}
