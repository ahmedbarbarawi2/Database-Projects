package restaurant;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class PaymentDAO {

    public ObservableList<Payment> getAll() throws SQLException {
        ObservableList<Payment> list = FXCollections.observableArrayList();
        String sql = "SELECT p.*, e.Employee_FullName FROM Payment p " +
                "JOIN Employee e ON p.EmployeeID = e.Employee_ID ORDER BY p.Payment_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Payment p = new Payment(
                        rs.getInt("Payment_ID"),
                        rs.getDate("Payment_Date").toLocalDate(),
                        rs.getDouble("Payment_Amount"),
                        rs.getString("Payment_Method"),
                        rs.getInt("OrderID"),
                        rs.getInt("EmployeeID")
                );
                p.setEmployeeName(rs.getString("Employee_FullName"));
                list.add(p);
            }
        }
        return list;
    }

    public void insert(Payment p) throws SQLException {
        String sql = "INSERT INTO Payment (Payment_ID, Payment_Date, Payment_Amount, " +
                "Payment_Method, OrderID, EmployeeID) VALUES (?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getPaymentId());
            ps.setDate(2, Date.valueOf(p.getPaymentDate()));
            ps.setDouble(3, p.getPaymentAmount());
            ps.setString(4, p.getPaymentMethod());
            ps.setInt(5, p.getOrderId());
            ps.setInt(6, p.getEmployeeId());
            ps.executeUpdate();
        }
    }

    public void update(Payment p) throws SQLException {
        String sql = "UPDATE Payment SET Payment_Date=?, Payment_Amount=?, Payment_Method=?, " +
                "OrderID=?, EmployeeID=? WHERE Payment_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(p.getPaymentDate()));
            ps.setDouble(2, p.getPaymentAmount());
            ps.setString(3, p.getPaymentMethod());
            ps.setInt(4, p.getOrderId());
            ps.setInt(5, p.getEmployeeId());
            ps.setInt(6, p.getPaymentId());
            ps.executeUpdate();
        }
    }

    public void delete(int paymentId) throws SQLException {
        String sql = "DELETE FROM Payment WHERE Payment_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Payment_ID),0)+1 AS nextId FROM Payment";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
