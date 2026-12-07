package restaurant;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Branch {

    private final IntegerProperty branchId = new SimpleIntegerProperty();
    private final StringProperty branchName = new SimpleStringProperty();
    private final StringProperty branchLocation = new SimpleStringProperty();
    private final StringProperty branchPhone = new SimpleStringProperty();

    public Branch() {
    }

    public Branch(int branchId, String branchName, String branchLocation, String branchPhone) {
        setBranchId(branchId);
        setBranchName(branchName);
        setBranchLocation(branchLocation);
        setBranchPhone(branchPhone);
    }

    public int getBranchId() { return branchId.get(); }
    public void setBranchId(int v) { branchId.set(v); }
    public IntegerProperty branchIdProperty() { return branchId; }

    public String getBranchName() { return branchName.get(); }
    public void setBranchName(String v) { branchName.set(v); }
    public StringProperty branchNameProperty() { return branchName; }

    public String getBranchLocation() { return branchLocation.get(); }
    public void setBranchLocation(String v) { branchLocation.set(v); }
    public StringProperty branchLocationProperty() { return branchLocation; }

    public String getBranchPhone() { return branchPhone.get(); }
    public void setBranchPhone(String v) { branchPhone.set(v); }
    public StringProperty branchPhoneProperty() { return branchPhone; }

    @Override
    public String toString() {
        return branchId.get() + " - " + branchName.get();
    }
}
