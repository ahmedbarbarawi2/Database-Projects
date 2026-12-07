package restaurant;

import javafx.beans.property.*;

public class OrderItem {

    private final IntegerProperty orderId = new SimpleIntegerProperty();
    private final IntegerProperty itemId = new SimpleIntegerProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty unitPrice = new SimpleDoubleProperty();
    private final DoubleProperty subtotal = new SimpleDoubleProperty();
    // For display only
    private final StringProperty itemName = new SimpleStringProperty();

    public OrderItem() {
    }

    public OrderItem(int orderId, int itemId, int quantity, double unitPrice, double subtotal) {
        setOrderId(orderId);
        setItemId(itemId);
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        setSubtotal(subtotal);
    }

    public int getOrderId() { return orderId.get(); }
    public void setOrderId(int v) { orderId.set(v); }
    public IntegerProperty orderIdProperty() { return orderId; }

    public int getItemId() { return itemId.get(); }
    public void setItemId(int v) { itemId.set(v); }
    public IntegerProperty itemIdProperty() { return itemId; }

    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int v) { quantity.set(v); }
    public IntegerProperty quantityProperty() { return quantity; }

    public double getUnitPrice() { return unitPrice.get(); }
    public void setUnitPrice(double v) { unitPrice.set(v); }
    public DoubleProperty unitPriceProperty() { return unitPrice; }

    public double getSubtotal() { return subtotal.get(); }
    public void setSubtotal(double v) { subtotal.set(v); }
    public DoubleProperty subtotalProperty() { return subtotal; }

    public String getItemName() { return itemName.get(); }
    public void setItemName(String v) { itemName.set(v); }
    public StringProperty itemNameProperty() { return itemName; }
}
