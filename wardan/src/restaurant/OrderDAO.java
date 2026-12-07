package restaurant;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class OrderDAO {

    public ObservableList<Order> getAll() throws SQLException {
        ObservableList<Order> list = FXCollections.observableArrayList();
        String sql = "SELECT o.*, c.Customer_FullName, b.Branch_Name FROM `Order` o " +
                "JOIN Customer c ON o.CustomerID = c.Customer_ID " +
                "JOIN Branch b ON o.BranchID = b.Branch_ID " +
                "ORDER BY o.Order_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order(
                        rs.getInt("Order_ID"),
                        rs.getDate("Order_Date").toLocalDate(),
                        rs.getTime("Order_Time").toLocalTime(),
                        rs.getDouble("Total_Amount"),
                        rs.getString("Order_Status"),
                        rs.getInt("CustomerID"),
                        rs.getInt("BranchID")
                );
                o.setCustomerName(rs.getString("Customer_FullName"));
                o.setBranchName(rs.getString("Branch_Name"));
                list.add(o);
            }
        }
        return list;
    }

    public void insert(Order o) throws SQLException {
        String sql = "INSERT INTO `Order` (Order_ID, Order_Date, Order_Time, Total_Amount, " +
                "Order_Status, CustomerID, BranchID) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, o.getOrderId());
            ps.setDate(2, Date.valueOf(o.getOrderDate()));
            ps.setTime(3, Time.valueOf(o.getOrderTime()));
            ps.setDouble(4, o.getTotalAmount());
            ps.setString(5, o.getOrderStatus());
            ps.setInt(6, o.getCustomerId());
            ps.setInt(7, o.getBranchId());
            ps.executeUpdate();
        }
    }

    public void update(Order o) throws SQLException {
        String sql = "UPDATE `Order` SET Order_Date=?, Order_Time=?, Total_Amount=?, " +
                "Order_Status=?, CustomerID=?, BranchID=? WHERE Order_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(o.getOrderDate()));
            ps.setTime(2, Time.valueOf(o.getOrderTime()));
            ps.setDouble(3, o.getTotalAmount());
            ps.setString(4, o.getOrderStatus());
            ps.setInt(5, o.getCustomerId());
            ps.setInt(6, o.getBranchId());
            ps.setInt(7, o.getOrderId());
            ps.executeUpdate();
        }
    }

    public void delete(int orderId) throws SQLException {
        String sql = "DELETE FROM `Order` WHERE Order_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Order_ID),0)+1 AS nextId FROM `Order`";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
