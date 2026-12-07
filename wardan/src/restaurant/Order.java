package restaurant;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class Order {

    private final IntegerProperty orderId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> orderDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalTime> orderTime = new SimpleObjectProperty<>();
    private final DoubleProperty totalAmount = new SimpleDoubleProperty();
    private final StringProperty orderStatus = new SimpleStringProperty();
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final IntegerProperty branchId = new SimpleIntegerProperty();
    // For display only
    private final StringProperty customerName = new SimpleStringProperty();
    private final StringProperty branchName = new SimpleStringProperty();

    public Order() {
    }

    public Order(int orderId, LocalDate orderDate, LocalTime orderTime, double totalAmount,
                 String orderStatus, int customerId, int branchId) {
        setOrderId(orderId);
        setOrderDate(orderDate);
        setOrderTime(orderTime);
        setTotalAmount(totalAmount);
        setOrderStatus(orderStatus);
        setCustomerId(customerId);
        setBranchId(branchId);
    }

    public int getOrderId() { return orderId.get(); }
    public void setOrderId(int v) { orderId.set(v); }
    public IntegerProperty orderIdProperty() { return orderId; }

    public LocalDate getOrderDate() { return orderDate.get(); }
    public void setOrderDate(LocalDate v) { orderDate.set(v); }
    public ObjectProperty<LocalDate> orderDateProperty() { return orderDate; }

    public LocalTime getOrderTime() { return orderTime.get(); }
    public void setOrderTime(LocalTime v) { orderTime.set(v); }
    public ObjectProperty<LocalTime> orderTimeProperty() { return orderTime; }

    public double getTotalAmount() { return totalAmount.get(); }
    public void setTotalAmount(double v) { totalAmount.set(v); }
    public DoubleProperty totalAmountProperty() { return totalAmount; }

    public String getOrderStatus() { return orderStatus.get(); }
    public void setOrderStatus(String v) { orderStatus.set(v); }
    public StringProperty orderStatusProperty() { return orderStatus; }

    public int getCustomerId() { return customerId.get(); }
    public void setCustomerId(int v) { customerId.set(v); }
    public IntegerProperty customerIdProperty() { return customerId; }

    public int getBranchId() { return branchId.get(); }
    public void setBranchId(int v) { branchId.set(v); }
    public IntegerProperty branchIdProperty() { return branchId; }

    public String getCustomerName() { return customerName.get(); }
    public void setCustomerName(String v) { customerName.set(v); }
    public StringProperty customerNameProperty() { return customerName; }

    public String getBranchName() { return branchName.get(); }
    public void setBranchName(String v) { branchName.set(v); }
    public StringProperty branchNameProperty() { return branchName; }

    @Override
    public String toString() {
        return "Order #" + orderId.get();
    }
}
