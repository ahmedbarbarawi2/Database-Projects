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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class OrderTab extends Tab {

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final BranchDAO branchDAO = new BranchDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    private final TableView<Order> orderTable = new TableView<>();
    private final TableView<OrderItem> itemsTable = new TableView<>();

    // -- Order data form --
    private final TextField idField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField timeField = new TextField(); // HH:mm:ss
    private final TextField totalField = new TextField();
    private final ComboBox<String> statusCombo = new ComboBox<>();
    private final ComboBox<Customer> customerCombo = new ComboBox<>();
    private final ComboBox<Branch> branchCombo = new ComboBox<>();

    // -- Order item form --
    private final ComboBox<MenuItem> itemCombo = new ComboBox<>();
    private final TextField quantityField = new TextField();
    private final TextField unitPriceField = new TextField();

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public OrderTab() {
        super("Orders");
        setClosable(false);
        buildUI();
        loadCombos();
        refreshOrderTable();
    }

    private void buildUI() {
        SplitPane split = new SplitPane();
        split.setOrientation(javafx.geometry.Orientation.VERTICAL);

        // ============ Upper section: Orders table + Order form ============
        BorderPane topPane = new BorderPane();
        topPane.setPadding(new Insets(15));

        TableColumn<Order, Integer> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Order, LocalDate> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        TableColumn<Order, LocalTime> colTime = new TableColumn<>("Time");
        colTime.setCellValueFactory(new PropertyValueFactory<>("orderTime"));

        TableColumn<Order, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));

        TableColumn<Order, String> colCustomer = new TableColumn<>("Customer");
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<Order, String> colBranch = new TableColumn<>("Branch");
        colBranch.setCellValueFactory(new PropertyValueFactory<>("branchName"));

        orderTable.getColumns().addAll(colId, colDate, colTime, colTotal, colStatus, colCustomer, colBranch);
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fillOrderForm(newVal);
                refreshItemsTable(newVal.getOrderId());
            }
        });

        GridPane orderForm = new GridPane();
        orderForm.setHgap(10);
        orderForm.setVgap(10);
        orderForm.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("Order ID");
        datePicker.setPromptText("Date");
        timeField.setPromptText("HH:mm:ss");
        totalField.setPromptText("Total");
        statusCombo.setItems(FXCollections.observableArrayList("Pending", "Completed", "Cancelled"));
        statusCombo.setPromptText("Status");
        customerCombo.setPromptText("Select Customer");
        branchCombo.setPromptText("Select Branch");

        customerCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Customer c) { return c == null ? "" : c.getCustomerFullName(); }
            @Override public Customer fromString(String s) { return null; }
        });
        branchCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Branch b) { return b == null ? "" : b.getBranchName(); }
            @Override public Branch fromString(String s) { return null; }
        });

        orderForm.addRow(0, new Label("Order ID:"), idField, new Label("Date:"), datePicker);
        orderForm.addRow(1, new Label("Time:"), timeField, new Label("Total:"), totalField);
        orderForm.addRow(2, new Label("Status:"), statusCombo, new Label("Customer:"), customerCombo);
        orderForm.addRow(3, new Label("Branch:"), branchCombo);

        Button addOrderBtn = new Button("Add Order");
        Button updateOrderBtn = new Button("Edit Order");
        Button deleteOrderBtn = new Button("Delete Order");
        Button clearOrderBtn = new Button("Clear Fields");

        addOrderBtn.setOnAction(e -> handleAddOrder());
        updateOrderBtn.setOnAction(e -> handleUpdateOrder());
        deleteOrderBtn.setOnAction(e -> handleDeleteOrder());
        clearOrderBtn.setOnAction(e -> clearOrderForm());

        HBox orderButtonsBox = new HBox(10, addOrderBtn, updateOrderBtn, deleteOrderBtn, clearOrderBtn);
        orderButtonsBox.setAlignment(Pos.CENTER_LEFT);
        orderButtonsBox.setPadding(new Insets(15, 0, 0, 0));

        VBox orderBottomBox = new VBox(orderForm, orderButtonsBox);

        topPane.setCenter(orderTable);
        topPane.setBottom(orderBottomBox);

        // ============ Lower section: Selected order items ============
        BorderPane bottomPane = new BorderPane();
        bottomPane.setPadding(new Insets(15));

        Label itemsTitle = new Label("Selected Order Items");
        itemsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        TableColumn<OrderItem, String> colItemName = new TableColumn<>("Item");
        colItemName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colItemName.setPrefWidth(200);

        TableColumn<OrderItem, Integer> colQty = new TableColumn<>("Quantity");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<OrderItem, Double> colUnitPrice = new TableColumn<>("Unit Price");
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));

        TableColumn<OrderItem, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        itemsTable.getColumns().addAll(colItemName, colQty, colUnitPrice, colSubtotal);
        itemsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        itemsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillItemForm(newVal);
        });

        HBox itemForm = new HBox(10);
        itemForm.setAlignment(Pos.CENTER_LEFT);
        itemForm.setPadding(new Insets(10, 0, 10, 0));

        itemCombo.setPromptText("Select Item");
        itemCombo.setPrefWidth(180);
        itemCombo.setConverter(new StringConverter<>() {
            @Override public String toString(MenuItem m) { return m == null ? "" : m.getItemName(); }
            @Override public MenuItem fromString(String s) { return null; }
        });
        itemCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) unitPriceField.setText(String.valueOf(newVal.getItemPrice()));
        });

        quantityField.setPromptText("Quantity");
        quantityField.setPrefWidth(80);
        unitPriceField.setPromptText("Unit Price");
        unitPriceField.setPrefWidth(100);

        Button addItemBtn = new Button("Add to Order");
        Button updateItemBtn = new Button("Edit Item");
        Button deleteItemBtn = new Button("Delete Item");
        Button clearItemBtn = new Button("Clear");

        addItemBtn.setOnAction(e -> handleAddItem());
        updateItemBtn.setOnAction(e -> handleUpdateItem());
        deleteItemBtn.setOnAction(e -> handleDeleteItem());
        clearItemBtn.setOnAction(e -> clearItemForm());

        itemForm.getChildren().addAll(
                new Label("Item:"), itemCombo,
                new Label("Quantity:"), quantityField,
                new Label("Unit Price:"), unitPriceField,
                addItemBtn, updateItemBtn, deleteItemBtn, clearItemBtn
        );

        VBox itemsBox = new VBox(8, itemsTitle, itemsTable, itemForm);
        bottomPane.setCenter(itemsBox);

        split.getItems().addAll(topPane, bottomPane);
        split.setDividerPositions(0.55);

        setContent(split);
    }

    private void loadCombos() {
        try {
            customerCombo.setItems(customerDAO.getAll());
            branchCombo.setItems(branchDAO.getAll());
            itemCombo.setItems(menuItemDAO.getAll());
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load customers/branches/items lists:\n" + e.getMessage());
        }
    }

    // ---------------- Orders table ----------------

    private void refreshCombos() {
        Customer selectedCustomer = customerCombo.getValue();
        Branch selectedBranch = branchCombo.getValue();
        MenuItem selectedItem = itemCombo.getValue();

        try {
            ObservableList<Customer> customers = customerDAO.getAll();
            customerCombo.setItems(customers);
            if (selectedCustomer != null) {
                for (Customer c : customers) {
                    if (c.getCustomerId() == selectedCustomer.getCustomerId()) {
                        customerCombo.setValue(c);
                        break;
                    }
                }
            }

            ObservableList<Branch> branches = branchDAO.getAll();
            branchCombo.setItems(branches);
            if (selectedBranch != null) {
                for (Branch b : branches) {
                    if (b.getBranchId() == selectedBranch.getBranchId()) {
                        branchCombo.setValue(b);
                        break;
                    }
                }
            }

            ObservableList<MenuItem> items = menuItemDAO.getAll();
            itemCombo.setItems(items);
            if (selectedItem != null) {
                for (MenuItem m : items) {
                    if (m.getItemId() == selectedItem.getItemId()) {
                        itemCombo.setValue(m);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to refresh combos:\n" + e.getMessage());
        }
    }

    private void refreshOrderTable() {
        try {
            ObservableList<Order> data = orderDAO.getAll();
            orderTable.setItems(data);
            refreshCombos();
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load orders:\n" + e.getMessage());
        }
    }

    private void fillOrderForm(Order o) {
        idField.setText(String.valueOf(o.getOrderId()));
        idField.setDisable(true);
        datePicker.setValue(o.getOrderDate());
        timeField.setText(o.getOrderTime().format(TIME_FMT));
        totalField.setText(String.valueOf(o.getTotalAmount()));
        statusCombo.setValue(o.getOrderStatus());
        for (Customer c : customerCombo.getItems()) {
            if (c.getCustomerId() == o.getCustomerId()) { customerCombo.setValue(c); break; }
        }
        for (Branch b : branchCombo.getItems()) {
            if (b.getBranchId() == o.getBranchId()) { branchCombo.setValue(b); break; }
        }
    }

    private void clearOrderForm() {
        orderTable.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        datePicker.setValue(null);
        timeField.clear();
        totalField.clear();
        statusCombo.setValue(null);
        customerCombo.setValue(null);
        branchCombo.setValue(null);
        itemsTable.getItems().clear();
        clearItemForm();
    }

    private boolean validateOrderForm() {
        if (datePicker.getValue() == null || timeField.getText().isBlank()
                || totalField.getText().isBlank() || statusCombo.getValue() == null
                || customerCombo.getValue() == null || branchCombo.getValue() == null) {
            AlertHelper.showError("Missing Data", "Please fill in all order fields");
            return false;
        }
        try {
            Double.parseDouble(totalField.getText());
            LocalTime.parse(timeField.getText(), TIME_FMT);
        } catch (Exception ex) {
            AlertHelper.showError("Error", "Ensure total is a number and time is in HH:mm:ss format");
            return false;
        }
        return true;
    }

    private void handleAddOrder() {
        if (!validateOrderForm()) return;
        try {
            int id = idField.getText().isBlank() ? orderDAO.getNextId() : Integer.parseInt(idField.getText());
            Order o = new Order(
                    id, datePicker.getValue(), LocalTime.parse(timeField.getText(), TIME_FMT),
                    Double.parseDouble(totalField.getText()), statusCombo.getValue(),
                    customerCombo.getValue().getCustomerId(), branchCombo.getValue().getBranchId()
            );
            orderDAO.insert(o);
            AlertHelper.showInfo("Done", "Successfully Added order successfully");
            clearOrderForm();
            refreshOrderTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Order ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdateOrder() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an order from the table first");
            return;
        }
        if (!validateOrderForm()) return;
        try {
            selected.setOrderDate(datePicker.getValue());
            selected.setOrderTime(LocalTime.parse(timeField.getText(), TIME_FMT));
            selected.setTotalAmount(Double.parseDouble(totalField.getText()));
            selected.setOrderStatus(statusCombo.getValue());
            selected.setCustomerId(customerCombo.getValue().getCustomerId());
            selected.setBranchId(branchCombo.getValue().getBranchId());
            orderDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated order successfully");
            clearOrderForm();
            refreshOrderTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDeleteOrder() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an order from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete order number " + selected.getOrderId() + "?\nAll its items will also be all its items as well.");
        if (!confirmed) return;
        try {
            orderDAO.delete(selected.getOrderId());
            AlertHelper.showInfo("Done", "Successfully Deleted order successfully");
            clearOrderForm();
            refreshOrderTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be payments linked to this order.\n" + ex.getMessage());
        }
    }

    // ---------------- Order items table ----------------

    private void refreshItemsTable(int orderId) {
        try {
            ObservableList<OrderItem> data = orderItemDAO.getByOrderId(orderId);
            itemsTable.setItems(data);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load order items:\n" + e.getMessage());
        }
    }

    private void fillItemForm(OrderItem oi) {
        for (MenuItem m : itemCombo.getItems()) {
            if (m.getItemId() == oi.getItemId()) { itemCombo.setValue(m); break; }
        }
        quantityField.setText(String.valueOf(oi.getQuantity()));
        unitPriceField.setText(String.valueOf(oi.getUnitPrice()));
    }

    private void clearItemForm() {
        itemsTable.getSelectionModel().clearSelection();
        itemCombo.setValue(null);
        quantityField.clear();
        unitPriceField.clear();
    }

    private Order getSelectedOrderOrWarn() {
        Order selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Order Selected", "Please select an order from the upper table first");
        }
        return selected;
    }

    private boolean validateItemForm() {
        if (itemCombo.getValue() == null || quantityField.getText().isBlank()
                || unitPriceField.getText().isBlank()) {
            AlertHelper.showError("Missing Data", "Please select an item and fill in quantity and price");
            return false;
        }
        try {
            int qty = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(unitPriceField.getText());
            if (qty <= 0) {
                AlertHelper.showError("Error", "Quantity must be greater than 0");
                return false;
            }
            if (price < 0) {
                AlertHelper.showError("Error", "Unit price cannot be negative");
                return false;
            }
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Ensure quantity is an integer and price is a number");
            return false;
        }
        return true;
    }

    private void handleAddItem() {
        Order order = getSelectedOrderOrWarn();
        if (order == null) return;
        if (!validateItemForm()) return;
        try {
            int qty = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(unitPriceField.getText());
            OrderItem oi = new OrderItem(order.getOrderId(), itemCombo.getValue().getItemId(),
                    qty, price, qty * price);
            orderItemDAO.insert(oi);
            AlertHelper.showInfo("Done", "Successfully Added item to the order successfully");
            clearItemForm();
            refreshItemsTable(order.getOrderId());
            recalcOrderTotal(order);
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error",
                    "Cannot add, this item may already exist in the same order.\n" + ex.getMessage());
        }
    }

    private void handleUpdateItem() {
        Order order = getSelectedOrderOrWarn();
        if (order == null) return;
        OrderItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an item from the items table first");
            return;
        }
        if (!validateItemForm()) return;
        try {
            int oldItemId = selected.getItemId();
            MenuItem chosen = itemCombo.getValue();
            int qty = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(unitPriceField.getText());

            selected.setItemId(chosen.getItemId());
            selected.setItemName(chosen.getItemName());
            selected.setQuantity(qty);
            selected.setUnitPrice(price);
            selected.setSubtotal(qty * price);

            orderItemDAO.update(oldItemId, selected);
            AlertHelper.showInfo("Done", "Successfully Updated item successfully");
            clearItemForm();
            refreshItemsTable(order.getOrderId());
            recalcOrderTotal(order);
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error",
                    "Cannot save, this item may already exist in the order.\n" + ex.getMessage());
        }
    }

    private void handleDeleteItem() {
        Order order = getSelectedOrderOrWarn();
        if (order == null) return;
        OrderItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an item from the items table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Item: " + selected.getItemName() + " from this order?");
        if (!confirmed) return;
        try {
            orderItemDAO.delete(selected.getOrderId(), selected.getItemId());
            AlertHelper.showInfo("Done", "Successfully Deleted item successfully");
            clearItemForm();
            refreshItemsTable(order.getOrderId());
            recalcOrderTotal(order);
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error", ex.getMessage());
        }
    }

    /**
     * Recomputes the order's total from its current items and persists it,
     * so Total_Amount always stays in sync after an item is added, edited, or removed.
     * Updates the same Order instance that's already in orderTable, so the
     * orders table's Total column refreshes automatically via its property binding.
     */
    private void recalcOrderTotal(Order order) {
        try {
            ObservableList<OrderItem> items = orderItemDAO.getByOrderId(order.getOrderId());
            double total = 0;
            for (OrderItem it : items) total += it.getSubtotal();
            order.setTotalAmount(total);
            orderDAO.update(order);
            totalField.setText(String.valueOf(total));
        } catch (SQLException e) {
            AlertHelper.showError("Error", "Failed to refresh order total:\n" + e.getMessage());
        }
    }
}
