package com.devcity.domain.model;

/**
 * Purely cosmetic apartment decorations purchased with Coins (never power/pay-to-win).
 */
public class CosmeticItem {
    private String id;
    private String name;
    private String description;
    private String spriteKey;
    private int costCoins;
    private String category; // "FURNITURE", "AURA", "BANNER"

    public CosmeticItem() {}

    public CosmeticItem(String id, String name, String description, String spriteKey, int costCoins, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.spriteKey = spriteKey;
        this.costCoins = costCoins;
        this.category = category;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSpriteKey() { return spriteKey; }
    public void setSpriteKey(String spriteKey) { this.spriteKey = spriteKey; }
    public int getCostCoins() { return costCoins; }
    public void setCostCoins(int costCoins) { this.costCoins = costCoins; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
