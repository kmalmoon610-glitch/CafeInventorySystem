
// File: InventoryDatabase.java
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDatabase {

    public InventoryDatabase() {
        createTableIfNotExists();
    }

    // Create table if it doesn't exist
    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS inventory_items (" +
                "id TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "current_quantity INTEGER NOT NULL," +
                "safe_threshold INTEGER NOT NULL" +
                ")";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("✅ Inventory table ready");
        } catch (SQLException e) {
            System.out.println("❌ Error creating table: " + e.getMessage());
        }
    }

    // Method to add a new item
    public void addItem(InventoryItem item) {
        if (item == null)
            return;

        String sql = "INSERT OR REPLACE INTO inventory_items (id, name, current_quantity, safe_threshold) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getId());
            pstmt.setString(2, item.getName());
            pstmt.setInt(3, item.getCurrentQuantity());
            pstmt.setInt(4, item.getSafeThreshold());
            pstmt.executeUpdate();
            System.out.println("✅ Item added: " + item.getName());
        } catch (SQLException e) {
            System.out.println("❌ Error adding item: " + e.getMessage());
        }
    }

    // Method to get ALL items
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        String sql = "SELECT * FROM inventory_items ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InventoryItem item = new InventoryItem(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getInt("current_quantity"),
                        rs.getInt("safe_threshold"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting items: " + e.getMessage());
        }
        return items;
    }

    // Method to get ONLY critical items
    public List<InventoryItem> getCriticalItems() {
        List<InventoryItem> items = new ArrayList<>();
        String sql = "SELECT * FROM inventory_items WHERE current_quantity <= safe_threshold ORDER BY current_quantity";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InventoryItem item = new InventoryItem(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getInt("current_quantity"),
                        rs.getInt("safe_threshold"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting critical items: " + e.getMessage());
        }
        return items;
    }

    // Method to find item by ID
    public InventoryItem findById(String id) {
        String sql = "SELECT * FROM inventory_items WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new InventoryItem(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getInt("current_quantity"),
                        rs.getInt("safe_threshold"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error finding item: " + e.getMessage());
        }
        return null;
    }

    // Method to update quantity - المعدلة والمحسنة
    public boolean updateQuantity(String id, int newQuantity) {
        // التحقق من أن newQuantity ليس سالباً
        if (newQuantity < 0) {
            System.out.println("⚠️ Cannot update to negative quantity: " + newQuantity);
            return false;
        }

        String sql = "UPDATE inventory_items SET current_quantity = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQuantity);
            pstmt.setString(2, id);
            int affectedRows = pstmt.executeUpdate();

            System.out.println("📝 Update quantity - ID: " + id + ", New Qty: " + newQuantity + ", Rows affected: "
                    + affectedRows);
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Error updating quantity: " + e.getMessage());
            return false;
        }
    }

    // Method to update threshold
    public boolean updateThreshold(String id, int newThreshold) {
        if (newThreshold < 0) {
            return false;
        }

        String sql = "UPDATE inventory_items SET safe_threshold = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newThreshold);
            pstmt.setString(2, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Error updating threshold: " + e.getMessage());
            return false;
        }
    }

    // Method to delete item
    public boolean deleteItem(String id) {
        String sql = "DELETE FROM inventory_items WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("❌ Error deleting item: " + e.getMessage());
            return false;
        }
    }

    // Method to check if table is empty and load mock data
    public boolean isEmpty() {
        String sql = "SELECT COUNT(*) FROM inventory_items";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1) == 0;
        } catch (SQLException e) {
            System.out.println("❌ Error checking if empty: " + e.getMessage());
            return true;
        }
    }
}