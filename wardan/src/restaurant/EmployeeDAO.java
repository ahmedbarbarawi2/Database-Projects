package restaurant;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class EmployeeDAO {

    /** Fetches all employees with branch name (JOIN) for table display */
    public ObservableList<Employee> getAll() throws SQLException {
        ObservableList<Employee> list = FXCollections.observableArrayList();
        String sql = "SELECT e.*, b.Branch_Name FROM Employee e " +
                "JOIN Branch b ON e.BranchID = b.Branch_ID ORDER BY e.Employee_ID";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("Employee_ID"),
                        rs.getString("Employee_FullName"),
                        rs.getString("Employee_Position"),
                        rs.getDouble("Employee_Salary"),
                        rs.getString("Employee_Phone"),
                        rs.getInt("BranchID")
                );
                emp.setBranchName(rs.getString("Branch_Name"));
                list.add(emp);
            }
        }
        return list;
    }

    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO Employee (Employee_ID, Employee_FullName, Employee_Position, " +
                "Employee_Salary, Employee_Phone, BranchID) VALUES (?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getEmployeeId());
            ps.setString(2, e.getEmployeeFullName());
            ps.setString(3, e.getEmployeePosition());
            ps.setDouble(4, e.getEmployeeSalary());
            ps.setString(5, e.getEmployeePhone());
            ps.setInt(6, e.getBranchId());
            ps.executeUpdate();
        }
    }

    public void update(Employee e) throws SQLException {
        String sql = "UPDATE Employee SET Employee_FullName=?, Employee_Position=?, " +
                "Employee_Salary=?, Employee_Phone=?, BranchID=? WHERE Employee_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getEmployeeFullName());
            ps.setString(2, e.getEmployeePosition());
            ps.setDouble(3, e.getEmployeeSalary());
            ps.setString(4, e.getEmployeePhone());
            ps.setInt(5, e.getBranchId());
            ps.setInt(6, e.getEmployeeId());
            ps.executeUpdate();
        }
    }

    public void delete(int employeeId) throws SQLException {
        String sql = "DELETE FROM Employee WHERE Employee_ID=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.executeUpdate();
        }
    }

    public int getNextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(Employee_ID),0)+1 AS nextId FROM Employee";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("nextId");
        }
        return 1;
    }
}
