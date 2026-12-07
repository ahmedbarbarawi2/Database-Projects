package restaurant;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.LocalDate;

public class PaymentTab extends Tab {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final TableView<Payment> table = new TableView<>();

    private final TextField idField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField amountField = new TextField();
    private final ComboBox<String> methodCombo = new ComboBox<>();
    private final ComboBox<Order> orderCombo = new ComboBox<>();
    private final ComboBox<Employee> employeeCombo = new ComboBox<>();

    public PaymentTab() {
        super("Payments");
        setClosable(false);
        buildUI();
        loadCombos();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableColumn<Payment, Integer> colId = new TableColumn<>("Payment ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("paymentId"));

        TableColumn<Payment, LocalDate> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        TableColumn<Payment, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("paymentAmount"));

        TableColumn<Payment, String> colMethod = new TableColumn<>("Payment Method");
        colMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        TableColumn<Payment, Integer> colOrder = new TableColumn<>("Order ID");
        colOrder.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Payment, String> colEmployee = new TableColumn<>("Responsible Employee");
        colEmployee.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colEmployee.setPrefWidth(160);

        table.getColumns().addAll(colId, colDate, colAmount, colMethod, colOrder, colEmployee);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("Payment ID");
        datePicker.setPromptText("Date");
        amountField.setPromptText("Amount");
        methodCombo.setItems(FXCollections.observableArrayList("Cash", "Credit Card", "Debit Card", "Online"));
        methodCombo.setPromptText("Payment Method");
        orderCombo.setPromptText("Select Order");
        employeeCombo.setPromptText("Select Employee");

        orderCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Order o) { return o == null ? "" : "Order #" + o.getOrderId(); }
            @Override public Order fromString(String s) { return null; }
        });
        employeeCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Employee e) { return e == null ? "" : e.getEmployeeFullName(); }
            @Override public Employee fromString(String s) { return null; }
        });

        form.addRow(0, new Label("Payment ID:"), idField, new Label("Date:"), datePicker);
        form.addRow(1, new Label("Amount:"), amountField, new Label("Payment Method:"), methodCombo);
        form.addRow(2, new Label("Order:"), orderCombo, new Label("Employee:"), employeeCombo);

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

    private void loadCombos() {
        try {
            orderCombo.setItems(orderDAO.getAll());
            employeeCombo.setItems(employeeDAO.getAll());
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load orders/employees lists:\n" + e.getMessage());
        }
    }

    private void fillForm(Payment p) {
        idField.setText(String.valueOf(p.getPaymentId()));
        idField.setDisable(true);
        datePicker.setValue(p.getPaymentDate());
        amountField.setText(String.valueOf(p.getPaymentAmount()));
        methodCombo.setValue(p.getPaymentMethod());
        for (Order o : orderCombo.getItems()) {
            if (o.getOrderId() == p.getOrderId()) { orderCombo.setValue(o); break; }
        }
        for (Employee emp : employeeCombo.getItems()) {
            if (emp.getEmployeeId() == p.getEmployeeId()) { employeeCombo.setValue(emp); break; }
        }
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        datePicker.setValue(null);
        amountField.clear();
        methodCombo.setValue(null);
        orderCombo.setValue(null);
        employeeCombo.setValue(null);
    }

    private void refreshCombos() {
        Order selectedOrder = orderCombo.getValue();
        Employee selectedEmployee = employeeCombo.getValue();

        try {
            ObservableList<Order> orders = orderDAO.getAll();
            orderCombo.setItems(orders);
            if (selectedOrder != null) {
                for (Order o : orders) {
                    if (o.getOrderId() == selectedOrder.getOrderId()) {
                        orderCombo.setValue(o);
                        break;
                    }
                }
            }

            ObservableList<Employee> employees = employeeDAO.getAll();
            employeeCombo.setItems(employees);
            if (selectedEmployee != null) {
                for (Employee e : employees) {
                    if (e.getEmployeeId() == selectedEmployee.getEmployeeId()) {
                        employeeCombo.setValue(e);
                        break;
                    }
                }
            }
        } catch (SQLException ex) {
            AlertHelper.showError("Connection Error", "Failed to refresh combos:\n" + ex.getMessage());
        }
    }

    private void refreshTable() {
        try {
            ObservableList<Payment> data = paymentDAO.getAll();
            table.setItems(data);
            refreshCombos();
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load payments:\n" + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (datePicker.getValue() == null || amountField.getText().isBlank()
                || methodCombo.getValue() == null || orderCombo.getValue() == null
                || employeeCombo.getValue() == null) {
            AlertHelper.showError("Missing Data", "Please fill in all fields");
            return false;
        }
        try {
            Double.parseDouble(amountField.getText());
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Amount must be a number");
            return false;
        }
        return true;
    }

    private void handleAdd() {
        if (!validateForm()) return;
        try {
            int id = idField.getText().isBlank() ? paymentDAO.getNextId() : Integer.parseInt(idField.getText());
            Payment p = new Payment(
                    id, datePicker.getValue(), Double.parseDouble(amountField.getText()),
                    methodCombo.getValue(), orderCombo.getValue().getOrderId(),
                    employeeCombo.getValue().getEmployeeId()
            );
            paymentDAO.insert(p);
            AlertHelper.showInfo("Done", "Successfully Added payment successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Payment ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Payment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a payment from the table first");
            return;
        }
        if (!validateForm()) return;
        try {
            selected.setPaymentDate(datePicker.getValue());
            selected.setPaymentAmount(Double.parseDouble(amountField.getText()));
            selected.setPaymentMethod(methodCombo.getValue());
            selected.setOrderId(orderCombo.getValue().getOrderId());
            selected.setEmployeeId(employeeCombo.getValue().getEmployeeId());
            paymentDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated payment successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Payment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a payment from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete payment number " + selected.getPaymentId() + "?");
        if (!confirmed) return;
        try {
            paymentDAO.delete(selected.getPaymentId());
            AlertHelper.showInfo("Done", "Successfully Deleted payment successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error", ex.getMessage());
        }
    }
}
