package restaurant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class MenuItemDAO {

    public ObservableList<MenuItem> getAll() throws SQLException {
        ObservableList<MenuItem> list = FXCollections.observableArrayList();
        String sql = "SELECT m.*, c.Category_Name FROM MenuItem m " +
                "JOIN Category c ON m.CategoryID = c.Category_ID ORDER BY m.Item_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                MenuItem item = new MenuItem(
                        rs.getInt("Item_ID"),
                        rs.getString("Item_Name"),
                        rs.getDouble("Item_Price"),
                        rs.getString("Item_Description"),
                        rs.getString("Availability_Status"),
                        rs.getInt("CategoryID")
                );
                item.setCategoryName(rs.getString("Category_Name"));
                list.add(item);
            }
        }
        return list;
    }

    public void insert(MenuItem m) throws SQLException {
        String sql = "INSERT INTO MenuItem (Item_ID, Item_Name, Item_Price, Item_Description, " +
                "Availability_Status, CategoryID) VALUES (?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getItemId());
            ps.setString(2, m.getItemName());
            ps.setDouble(3, m.getItemPrice());
            ps.setString(4, m.getItemDescription());
            ps.setString(5, m.getAvailabilityStatus());
            ps.setInt(6, m.getCategoryId());
            ps.executeUpdate();
        }
    }

    public void update(MenuItem m) throws SQLException {
        String sql = "UPDATE MenuItem SET Item_Name=?, Item_Price=?, Item_Description=?, " +
                "Availability_Status=?, CategoryID=? WHERE Item_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getItemName());
            ps.setDouble(2, m.getItemPrice());
            ps.setString(3, m.getItemDescription());
            ps.setString(4, m.getAvailabilityStatus());
            ps.setInt(5, m.getCategoryId());
            ps.setInt(6, m.getItemId());
            ps.executeUpdate();
        }
    }

    public void delete(int itemId) throws SQLException {
        String sql = "DELETE FROM MenuItem WHERE Item_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Item_ID),0)+1 AS nextId FROM MenuItem";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
