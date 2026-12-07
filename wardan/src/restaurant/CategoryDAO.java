package restaurant;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class CategoryDAO {

    public ObservableList<Category> getAll() throws SQLException {
        ObservableList<Category> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Category ORDER BY Category_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Category(rs.getInt("Category_ID"), rs.getString("Category_Name")));
            }
        }
        return list;
    }

    public void insert(Category c) throws SQLException {
        String sql = "INSERT INTO Category (Category_ID, Category_Name) VALUES (?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getCategoryId());
            ps.setString(2, c.getCategoryName());
            ps.executeUpdate();
        }
    }

    public void update(Category c) throws SQLException {
        String sql = "UPDATE Category SET Category_Name=? WHERE Category_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCategoryName());
            ps.setInt(2, c.getCategoryId());
            ps.executeUpdate();
        }
    }

    public void delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM Category WHERE Category_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Category_ID),0)+1 AS nextId FROM Category";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
