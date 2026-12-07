package restaurant;

import javafx.beans.property.*;

public class MenuItem {

    private final IntegerProperty itemId = new SimpleIntegerProperty();
    private final StringProperty itemName = new SimpleStringProperty();
    private final DoubleProperty itemPrice = new SimpleDoubleProperty();
    private final StringProperty itemDescription = new SimpleStringProperty();
    private final StringProperty availabilityStatus = new SimpleStringProperty();
    private final IntegerProperty categoryId = new SimpleIntegerProperty();
    // Category name for display only
    private final StringProperty categoryName = new SimpleStringProperty();

    public MenuItem() {
    }

    public MenuItem(int itemId, String itemName, double itemPrice, String itemDescription,
                     String availabilityStatus, int categoryId) {
        setItemId(itemId);
        setItemName(itemName);
        setItemPrice(itemPrice);
        setItemDescription(itemDescription);
        setAvailabilityStatus(availabilityStatus);
        setCategoryId(categoryId);
    }

    public int getItemId() { return itemId.get(); }
    public void setItemId(int v) { itemId.set(v); }
    public IntegerProperty itemIdProperty() { return itemId; }

    public String getItemName() { return itemName.get(); }
    public void setItemName(String v) { itemName.set(v); }
    public StringProperty itemNameProperty() { return itemName; }

    public double getItemPrice() { return itemPrice.get(); }
    public void setItemPrice(double v) { itemPrice.set(v); }
    public DoubleProperty itemPriceProperty() { return itemPrice; }

    public String getItemDescription() { return itemDescription.get(); }
    public void setItemDescription(String v) { itemDescription.set(v); }
    public StringProperty itemDescriptionProperty() { return itemDescription; }

    public String getAvailabilityStatus() { return availabilityStatus.get(); }
    public void setAvailabilityStatus(String v) { availabilityStatus.set(v); }
    public StringProperty availabilityStatusProperty() { return availabilityStatus; }

    public int getCategoryId() { return categoryId.get(); }
    public void setCategoryId(int v) { categoryId.set(v); }
    public IntegerProperty categoryIdProperty() { return categoryId; }

    public String getCategoryName() { return categoryName.get(); }
    public void setCategoryName(String v) { categoryName.set(v); }
    public StringProperty categoryNameProperty() { return categoryName; }

    @Override
    public String toString() {
        return itemId.get() + " - " + itemName.get();
    }
}
