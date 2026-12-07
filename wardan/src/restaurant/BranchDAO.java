package restaurant;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class BranchDAO {

    public ObservableList<Branch> getAll() throws SQLException {
        ObservableList<Branch> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM Branch ORDER BY Branch_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Branch(
                        rs.getInt("Branch_ID"),
                        rs.getString("Branch_Name"),
                        rs.getString("Branch_Location"),
                        rs.getString("Branch_Phone")
                ));
            }
        }
        return list;
    }

    public void insert(Branch b) throws SQLException {
        String sql = "INSERT INTO Branch (Branch_ID, Branch_Name, Branch_Location, Branch_Phone) VALUES (?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, b.getBranchId());
            ps.setString(2, b.getBranchName());
            ps.setString(3, b.getBranchLocation());
            ps.setString(4, b.getBranchPhone());
            ps.executeUpdate();
        }
    }

    public void update(Branch b) throws SQLException {
        String sql = "UPDATE Branch SET Branch_Name=?, Branch_Location=?, Branch_Phone=? WHERE Branch_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getBranchName());
            ps.setString(2, b.getBranchLocation());
            ps.setString(3, b.getBranchPhone());
            ps.setInt(4, b.getBranchId());
            ps.executeUpdate();
        }
    }

    public void delete(int branchId) throws SQLException {
        String sql = "DELETE FROM Branch WHERE Branch_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Branch_ID),0)+1 AS nextId FROM Branch";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
