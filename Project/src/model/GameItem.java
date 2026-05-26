package model;

/**
 * Model item yang bisa dibeli dalam game
 */
public class GameItem {
    private String itemId;
    private String itemName;
    private String description;
    private double price;
    private String category; // Diamond, Gold, Skin, Bundle, etc.

    public GameItem(String itemId, String itemName, String description, double price, String category) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    // Getters
    public String getItemId()      { return itemId; }
    public String getItemName()    { return itemName; }
    public String getDescription() { return description; }
    public double getPrice()       { return price; }
    public String getCategory()    { return category; }

    @Override
    public String toString() {
        return String.format("[%s] %-25s | %-10s | Rp %,.0f", itemId, itemName, category, price);
    }
}
