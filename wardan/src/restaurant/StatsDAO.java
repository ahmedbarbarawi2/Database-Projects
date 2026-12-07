package restaurant;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class StatsDAO {

    /** Query 1: Avg / Max / Min employee salary per branch */
    public ObservableList<StatRow> getSalaryStatsByBranch() throws SQLException {
        String sql = "SELECT b.Branch_Name, AVG(e.Employee_Salary) AS Avg_Salary, " +
                "MAX(e.Employee_Salary) AS Max_Salary, MIN(e.Employee_Salary) AS Min_Salary " +
                "FROM Employee e JOIN Branch b ON b.Branch_ID = e.BranchID " +
                "GROUP BY b.Branch_Name ORDER BY b.Branch_Name";
        return runStatsQuery(sql, "Branch_Name", "Avg_Salary", "Max_Salary", "Min_Salary");
    }

    /** Query 2: Avg / Max / Min payment amount per payment method */
    public ObservableList<StatRow> getPaymentStatsByMethod() throws SQLException {
        String sql = "SELECT Payment_Method, AVG(Payment_Amount) AS Avg_Payment, " +
                "MAX(Payment_Amount) AS Max_Payment, MIN(Payment_Amount) AS Min_Payment " +
                "FROM Payment GROUP BY Payment_Method ORDER BY Payment_Method";
        return runStatsQuery(sql, "Payment_Method", "Avg_Payment", "Max_Payment", "Min_Payment");
    }

    /** Query 6: Avg / Max / Min order total amount per branch */
    public ObservableList<StatRow> getOrderTotalStatsByBranch() throws SQLException {
        String sql = "SELECT b.Branch_Name, AVG(o.Total_Amount) AS Avg_Order_Amount, " +
                "MAX(o.Total_Amount) AS Max_Order_Amount, MIN(o.Total_Amount) AS Min_Order_Amount " +
                "FROM `Order` o JOIN Branch b ON b.Branch_ID = o.BranchID " +
                "GROUP BY b.Branch_Name ORDER BY b.Branch_Name";
        return runStatsQuery(sql, "Branch_Name", "Avg_Order_Amount", "Max_Order_Amount", "Min_Order_Amount");
    }

    private ObservableList<StatRow> runStatsQuery(String sql, String labelCol,
                                                    String avgCol, String maxCol, String minCol) throws SQLException {
        ObservableList<StatRow> list = FXCollections.observableArrayList();
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new StatRow(
                        rs.getString(labelCol),
                        rs.getDouble(avgCol),
                        rs.getDouble(maxCol),
                        rs.getDouble(minCol)
                ));
            }
        }
        return list;
    }

    // ---------------------------------------------------------------
    // KPI summary cards (top-of-dashboard numbers)
    // ---------------------------------------------------------------

    /** Returns the dashboard's top KPI numbers in one round trip. */
    public KpiSummary getKpiSummary() throws SQLException {
        String sql =
                "SELECT " +
                "(SELECT COUNT(*) FROM `Order`) AS Total_Orders, " +
                "(SELECT COALESCE(SUM(Total_Amount),0) FROM `Order`) AS Total_Revenue, " +
                "(SELECT COUNT(*) FROM Customer) AS Total_Customers, " +
                "(SELECT COUNT(*) FROM Employee) AS Total_Employees, " +
                "(SELECT COUNT(*) FROM Branch) AS Total_Branches, " +
                "(SELECT COALESCE(AVG(Total_Amount),0) FROM `Order`) AS Avg_Order_Value";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new KpiSummary(
                        rs.getInt("Total_Orders"),
                        rs.getDouble("Total_Revenue"),
                        rs.getInt("Total_Customers"),
                        rs.getInt("Total_Employees"),
                        rs.getInt("Total_Branches"),
                        rs.getDouble("Avg_Order_Value")
                );
            }
        }
        return new KpiSummary(0, 0, 0, 0, 0, 0);
    }

    // ---------------------------------------------------------------
    // Query 10 (adapted): total quantity sold per category -> Pie Chart
    // ---------------------------------------------------------------

    /** Total quantity sold grouped by menu category, used for the category pie chart. */
    public ObservableList<NameValueRow> getQuantitySoldByCategory() throws SQLException {
        String sql =
                "SELECT c.Category_Name, SUM(oi.Quantity) AS Total_Qty " +
                "FROM OrderItem oi " +
                "JOIN MenuItem m ON oi.Item_ID = m.Item_ID " +
                "JOIN Category c ON m.CategoryID = c.Category_ID " +
                "GROUP BY c.Category_Name " +
                "ORDER BY Total_Qty DESC";
        return runNameValueQuery(sql, "Category_Name", "Total_Qty");
    }

    // ---------------------------------------------------------------
    // Query 8: Items with the highest total quantity sold -> Top N Bar Chart
    // ---------------------------------------------------------------

    /** Top-selling menu items by total quantity sold (limited to topN). */
    public ObservableList<NameValueRow> getTopSellingItems(int topN) throws SQLException {
        String sql =
                "SELECT m.Item_Name, SUM(oi.Quantity) AS Total_Quantity_Sold " +
                "FROM MenuItem m " +
                "JOIN OrderItem oi ON oi.Item_ID = m.Item_ID " +
                "GROUP BY m.Item_ID, m.Item_Name " +
                "ORDER BY Total_Quantity_Sold DESC " +
                "LIMIT " + Math.max(1, topN);
        return runNameValueQuery(sql, "Item_Name", "Total_Quantity_Sold");
    }

    // ---------------------------------------------------------------
    // Query 5 (adapted): Daily revenue trend -> Line Chart
    // ---------------------------------------------------------------

    /** Daily revenue (sum of order-item subtotals) ordered chronologically, for the trend line chart. */
    public ObservableList<NameValueRow> getDailyRevenueTrend() throws SQLException {
        String sql =
                "SELECT o.Order_Date AS Order_Day, SUM(oi.Quantity * oi.Unit_Price) AS Daily_Revenue " +
                "FROM `Order` o " +
                "JOIN OrderItem oi ON oi.Order_ID = o.Order_ID " +
                "GROUP BY o.Order_Date " +
                "ORDER BY o.Order_Date";
        ObservableList<NameValueRow> list = FXCollections.observableArrayList();
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Date d = rs.getDate("Order_Day");
                list.add(new NameValueRow(d.toString(), rs.getDouble("Daily_Revenue")));
            }
        }
        return list;
    }

    // ---------------------------------------------------------------
    // Query 3 (adapted): Orders per branch
    // ---------------------------------------------------------------

    /** Number of orders placed per branch. */
    public ObservableList<NameValueRow> getOrderCountByBranch() throws SQLException {
        String sql =
                "SELECT b.Branch_Name, COUNT(o.Order_ID) AS Orders_Count " +
                "FROM Branch b " +
                "JOIN `Order` o ON o.BranchID = b.Branch_ID " +
                "GROUP BY b.Branch_ID, b.Branch_Name " +
                "ORDER BY Orders_Count DESC";
        return runNameValueQuery(sql, "Branch_Name", "Orders_Count");
    }

    private ObservableList<NameValueRow> runNameValueQuery(String sql, String nameCol, String valueCol) throws SQLException {
        ObservableList<NameValueRow> list = FXCollections.observableArrayList();
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new NameValueRow(rs.getString(nameCol), rs.getDouble(valueCol)));
            }
        }
        return list;
    }
}
