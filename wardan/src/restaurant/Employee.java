package restaurant;

import javafx.beans.property.*;

public class Employee {

    private final IntegerProperty employeeId = new SimpleIntegerProperty();
    private final StringProperty employeeFullName = new SimpleStringProperty();
    private final StringProperty employeePosition = new SimpleStringProperty();
    private final DoubleProperty employeeSalary = new SimpleDoubleProperty();
    private final StringProperty employeePhone = new SimpleStringProperty();
    private final IntegerProperty branchId = new SimpleIntegerProperty();
    // Branch name used for display only in table (Join with Branch)
    private final StringProperty branchName = new SimpleStringProperty();

    public Employee() {
    }

    public Employee(int employeeId, String employeeFullName, String employeePosition,
                     double employeeSalary, String employeePhone, int branchId) {
        setEmployeeId(employeeId);
        setEmployeeFullName(employeeFullName);
        setEmployeePosition(employeePosition);
        setEmployeeSalary(employeeSalary);
        setEmployeePhone(employeePhone);
        setBranchId(branchId);
    }

    public int getEmployeeId() { return employeeId.get(); }
    public void setEmployeeId(int v) { employeeId.set(v); }
    public IntegerProperty employeeIdProperty() { return employeeId; }

    public String getEmployeeFullName() { return employeeFullName.get(); }
    public void setEmployeeFullName(String v) { employeeFullName.set(v); }
    public StringProperty employeeFullNameProperty() { return employeeFullName; }

    public String getEmployeePosition() { return employeePosition.get(); }
    public void setEmployeePosition(String v) { employeePosition.set(v); }
    public StringProperty employeePositionProperty() { return employeePosition; }

    public double getEmployeeSalary() { return employeeSalary.get(); }
    public void setEmployeeSalary(double v) { employeeSalary.set(v); }
    public DoubleProperty employeeSalaryProperty() { return employeeSalary; }

    public String getEmployeePhone() { return employeePhone.get(); }
    public void setEmployeePhone(String v) { employeePhone.set(v); }
    public StringProperty employeePhoneProperty() { return employeePhone; }

    public int getBranchId() { return branchId.get(); }
    public void setBranchId(int v) { branchId.set(v); }
    public IntegerProperty branchIdProperty() { return branchId; }

    public String getBranchName() { return branchName.get(); }
    public void setBranchName(String v) { branchName.set(v); }
    public StringProperty branchNameProperty() { return branchName; }

    @Override
    public String toString() {
        return employeeId.get() + " - " + employeeFullName.get();
    }
}
