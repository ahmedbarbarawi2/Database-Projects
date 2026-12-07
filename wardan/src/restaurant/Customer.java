package restaurant;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Customer {

    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final StringProperty customerFullName = new SimpleStringProperty();
    private final StringProperty customerPhone = new SimpleStringProperty();

    public Customer() {
    }

    public Customer(int customerId, String customerFullName, String customerPhone) {
        setCustomerId(customerId);
        setCustomerFullName(customerFullName);
        setCustomerPhone(customerPhone);
    }

    public int getCustomerId() { return customerId.get(); }
    public void setCustomerId(int v) { customerId.set(v); }
    public IntegerProperty customerIdProperty() { return customerId; }

    public String getCustomerFullName() { return customerFullName.get(); }
    public void setCustomerFullName(String v) { customerFullName.set(v); }
    public StringProperty customerFullNameProperty() { return customerFullName; }

    public String getCustomerPhone() { return customerPhone.get(); }
    public void setCustomerPhone(String v) { customerPhone.set(v); }
    public StringProperty customerPhoneProperty() { return customerPhone; }

    @Override
    public String toString() {
        return customerId.get() + " - " + customerFullName.get();
    }
}
