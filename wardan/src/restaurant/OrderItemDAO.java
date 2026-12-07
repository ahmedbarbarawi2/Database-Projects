package restaurant;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class OrderItemDAO {

    /** Fetches all order items with item name (JOIN) */
    public ObservableList<OrderItem> getAll() throws SQLException {
        ObservableList<OrderItem> list = FXCollections.observableArrayList();
        String sql = "SELECT oi.*, m.Item_Name FROM OrderItem oi " +
                "JOIN MenuItem m ON oi.Item_ID = m.Item_ID ORDER BY oi.Order_ID, oi.Item_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                OrderItem oi = new OrderItem(
                        rs.getInt("Order_ID"),
                        rs.getInt("Item_ID"),
                        rs.getInt("Quantity"),
                        rs.getDouble("Unit_Price"),
                        rs.getDouble("Subtotal")
                );
                oi.setItemName(rs.getString("Item_Name"));
                list.add(oi);
            }
        }
        return list;
    }

    /** Fetches items for a specific order only */
    public ObservableList<OrderItem> getByOrderId(int orderId) throws SQLException {
        ObservableList<OrderItem> list = FXCollections.observableArrayList();
        String sql = "SELECT oi.*, m.Item_Name FROM OrderItem oi " +
                "JOIN MenuItem m ON oi.Item_ID = m.Item_ID WHERE oi.Order_ID=? ORDER BY oi.Item_ID";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem oi = new OrderItem(
                            rs.getInt("Order_ID"),
                            rs.getInt("Item_ID"),
                            rs.getInt("Quantity"),
                            rs.getDouble("Unit_Price"),
                            rs.getDouble("Subtotal")
                    );
                    oi.setItemName(rs.getString("Item_Name"));
                    list.add(oi);
                }
            }
        }
        return list;
    }

    public void insert(OrderItem oi) throws SQLException {
        String sql = "INSERT INTO OrderItem (Order_ID, Item_ID, Quantity, Unit_Price, Subtotal) VALUES (?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, oi.getOrderId());
            ps.setInt(2, oi.getItemId());
            ps.setInt(3, oi.getQuantity());
            ps.setDouble(4, oi.getUnitPrice());
            ps.setDouble(5, oi.getSubtotal());
            ps.executeUpdate();
        }
    }

    public void update(OrderItem oi) throws SQLException {
        String sql = "UPDATE OrderItem SET Quantity=?, Unit_Price=?, Subtotal=? WHERE Order_ID=? AND Item_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, oi.getQuantity());
            ps.setDouble(2, oi.getUnitPrice());
            ps.setDouble(3, oi.getSubtotal());
            ps.setInt(4, oi.getOrderId());
            ps.setInt(5, oi.getItemId());
            ps.executeUpdate();
        }
    }

    /**
     * Updates a row, allowing the menu item itself to be changed.
     * Order_ID + Item_ID is the primary key, so if the item is being switched
     * to a different menu item, a plain UPDATE can't move the row to a new key -
     * this deletes the old row and inserts the new one inside one transaction.
     * If the item didn't change, it just falls back to a normal UPDATE.
     */
    public void update(int oldItemId, OrderItem oi) throws SQLException {
        if (oldItemId == oi.getItemId()) {
            update(oi);
            return;
        }
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement delPs = con.prepareStatement(
                        "DELETE FROM OrderItem WHERE Order_ID=? AND Item_ID=?");
                 PreparedStatement insPs = con.prepareStatement(
                        "INSERT INTO OrderItem (Order_ID, Item_ID, Quantity, Unit_Price, Subtotal) VALUES (?,?,?,?,?)")) {

                delPs.setInt(1, oi.getOrderId());
                delPs.setInt(2, oldItemId);
                delPs.executeUpdate();

                insPs.setInt(1, oi.getOrderId());
                insPs.setInt(2, oi.getItemId());
                insPs.setInt(3, oi.getQuantity());
                insPs.setDouble(4, oi.getUnitPrice());
                insPs.setDouble(5, oi.getSubtotal());
                insPs.executeUpdate();

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void delete(int orderId, int itemId) throws SQLException {
        String sql = "DELETE FROM OrderItem WHERE Order_ID=? AND Item_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }
}
