// File: InventoryItem.java
public class InventoryItem {
    private String id;
    private String name;
    private int currentQuantity;
    private int safeThreshold;

    // Constructor
    public InventoryItem(String id, String name, int currentQuantity, int safeThreshold) {
        this.id = id;
        this.name = name;
        this.currentQuantity = currentQuantity;
        this.safeThreshold = safeThreshold;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public int getCurrentQuantity() { return currentQuantity; }
    public int getSafeThreshold() { return safeThreshold; }

    // Setters with Defensive Programming (Preventing negative quantities)
    public void setCurrentQuantity(int currentQuantity) {
        if (currentQuantity < 0) {
            throw new IllegalArgumentException("Error: Quantity cannot be negative.");
        }
        this.currentQuantity = currentQuantity;
    }
    
    public void setSafeThreshold(int safeThreshold) {
        if (safeThreshold < 0) {
            throw new IllegalArgumentException("Error: Threshold cannot be negative.");
        }
        this.safeThreshold = safeThreshold;
    }

    // Business Logic Method: Check if item triggered the alarm
    public boolean isCritical() {
        return this.currentQuantity <= this.safeThreshold;
    }
}