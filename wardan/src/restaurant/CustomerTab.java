package restaurant;


import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;

public class CustomerTab extends Tab {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final TableView<Customer> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();

    public CustomerTab() {
        super("Customers");
        setClosable(false);
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableColumn<Customer, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("customerId"));

        TableColumn<Customer, String> colName = new TableColumn<>("Full Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("customerFullName"));
        colName.setPrefWidth(250);

        TableColumn<Customer, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("customerPhone"));
        colPhone.setPrefWidth(150);

        table.getColumns().addAll(colId, colName, colPhone);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("ID");
        nameField.setPromptText("Full Name");
        phoneField.setPromptText("Phone");

        form.addRow(0, new Label("ID:"), idField, new Label("Name:"), nameField);
        form.addRow(1, new Label("Phone:"), phoneField);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear Fields");

        addBtn.setOnAction(e -> handleAdd());
        updateBtn.setOnAction(e -> handleUpdate());
        deleteBtn.setOnAction(e -> handleDelete());
        clearBtn.setOnAction(e -> clearForm());

        HBox buttonsBox = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn);
        buttonsBox.setAlignment(Pos.CENTER_LEFT);
        buttonsBox.setPadding(new Insets(15, 0, 0, 0));

        VBox bottomBox = new VBox(form, buttonsBox);

        root.setCenter(table);
        root.setBottom(bottomBox);

        setContent(root);
    }

    private void fillForm(Customer c) {
        idField.setText(String.valueOf(c.getCustomerId()));
        idField.setDisable(true);
        nameField.setText(c.getCustomerFullName());
        phoneField.setText(c.getCustomerPhone());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        nameField.clear();
        phoneField.clear();
    }

    private void refreshTable() {
        try {
            ObservableList<Customer> data = customerDAO.getAll();
            table.setItems(data);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load customers:\n" + e.getMessage());
        }
    }

    private void handleAdd() {
        try {
            if (nameField.getText().isBlank()) {
                AlertHelper.showError("Missing Data", "Please enter the customer name");
                return;
            }
            int id = idField.getText().isBlank() ? customerDAO.getNextId() : Integer.parseInt(idField.getText());
            Customer c = new Customer(id, nameField.getText(), phoneField.getText());
            customerDAO.insert(c);
            AlertHelper.showInfo("Done", "Successfully Added Customer successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Customer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a customer from the table first");
            return;
        }
        try {
            selected.setCustomerFullName(nameField.getText());
            selected.setCustomerPhone(phoneField.getText());
            customerDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated Customer successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Customer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a customer from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Customer: " + selected.getCustomerFullName() + "?");
        if (!confirmed) return;
        try {
            customerDAO.delete(selected.getCustomerId());
            AlertHelper.showInfo("Done", "Successfully Deleted Customer successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be orders linked to this customer.\n" + ex.getMessage());
        }
    }
}
