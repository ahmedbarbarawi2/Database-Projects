package restaurant;

import javafx.beans.property.*;

import java.time.LocalDate;

public class Payment {

    private final IntegerProperty paymentId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> paymentDate = new SimpleObjectProperty<>();
    private final DoubleProperty paymentAmount = new SimpleDoubleProperty();
    private final StringProperty paymentMethod = new SimpleStringProperty();
    private final IntegerProperty orderId = new SimpleIntegerProperty();
    private final IntegerProperty employeeId = new SimpleIntegerProperty();
    // For display only
    private final StringProperty employeeName = new SimpleStringProperty();

    public Payment() {
    }

    public Payment(int paymentId, LocalDate paymentDate, double paymentAmount,
                    String paymentMethod, int orderId, int employeeId) {
        setPaymentId(paymentId);
        setPaymentDate(paymentDate);
        setPaymentAmount(paymentAmount);
        setPaymentMethod(paymentMethod);
        setOrderId(orderId);
        setEmployeeId(employeeId);
    }

    public int getPaymentId() { return paymentId.get(); }
    public void setPaymentId(int v) { paymentId.set(v); }
    public IntegerProperty paymentIdProperty() { return paymentId; }

    public LocalDate getPaymentDate() { return paymentDate.get(); }
    public void setPaymentDate(LocalDate v) { paymentDate.set(v); }
    public ObjectProperty<LocalDate> paymentDateProperty() { return paymentDate; }

    public double getPaymentAmount() { return paymentAmount.get(); }
    public void setPaymentAmount(double v) { paymentAmount.set(v); }
    public DoubleProperty paymentAmountProperty() { return paymentAmount; }

    public String getPaymentMethod() { return paymentMethod.get(); }
    public void setPaymentMethod(String v) { paymentMethod.set(v); }
    public StringProperty paymentMethodProperty() { return paymentMethod; }

    public int getOrderId() { return orderId.get(); }
    public void setOrderId(int v) { orderId.set(v); }
    public IntegerProperty orderIdProperty() { return orderId; }

    public int getEmployeeId() { return employeeId.get(); }
    public void setEmployeeId(int v) { employeeId.set(v); }
    public IntegerProperty employeeIdProperty() { return employeeId; }

    public String getEmployeeName() { return employeeName.get(); }
    public void setEmployeeName(String v) { employeeName.set(v); }
    public StringProperty employeeNameProperty() { return employeeName; }
}
