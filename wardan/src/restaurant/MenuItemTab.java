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

public class MenuItemTab extends Tab {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final TableView<MenuItem> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField priceField = new TextField();
    private final TextField descriptionField = new TextField();
    private final ComboBox<String> statusCombo = new ComboBox<>();
    private final ComboBox<Category> categoryCombo = new ComboBox<>();

    public MenuItemTab() {
        super("Menu Items");
        setClosable(false);
        buildUI();
        loadCategories();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableColumn<MenuItem, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("itemId"));

        TableColumn<MenuItem, String> colName = new TableColumn<>("Item Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colName.setPrefWidth(150);

        TableColumn<MenuItem, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("itemPrice"));
        colPrice.setPrefWidth(80);

        TableColumn<MenuItem, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("itemDescription"));
        colDesc.setPrefWidth(220);

        TableColumn<MenuItem, String> colStatus = new TableColumn<>("Availability");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        colStatus.setPrefWidth(100);

        TableColumn<MenuItem, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colCategory.setPrefWidth(120);

        table.getColumns().addAll(colId, colName, colPrice, colDesc, colStatus, colCategory);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("ID");
        nameField.setPromptText("Item Name");
        priceField.setPromptText("Price");
        descriptionField.setPromptText("Description");
        statusCombo.setItems(FXCollections.observableArrayList("Available", "Unavailable"));
        statusCombo.setPromptText("Availability Status");
        categoryCombo.setPromptText("Select Category");
        categoryCombo.setPrefWidth(180);

        categoryCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category c) {
                return c == null ? "" : c.getCategoryName();
            }
            @Override
            public Category fromString(String s) {
                return null;
            }
        });

        form.addRow(0, new Label("ID:"), idField, new Label("Name:"), nameField);
        form.addRow(1, new Label("Price:"), priceField, new Label("Description:"), descriptionField);
        form.addRow(2, new Label("Availability:"), statusCombo, new Label("Category:"), categoryCombo);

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

    private void loadCategories() {
        try {
            ObservableList<Category> categories = categoryDAO.getAll();
            categoryCombo.setItems(categories);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load categories:\n" + e.getMessage());
        }
    }

    private void fillForm(MenuItem item) {
        idField.setText(String.valueOf(item.getItemId()));
        idField.setDisable(true);
        nameField.setText(item.getItemName());
        priceField.setText(String.valueOf(item.getItemPrice()));
        descriptionField.setText(item.getItemDescription());
        statusCombo.setValue(item.getAvailabilityStatus());
        for (Category c : categoryCombo.getItems()) {
            if (c.getCategoryId() == item.getCategoryId()) {
                categoryCombo.setValue(c);
                break;
            }
        }
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        nameField.clear();
        priceField.clear();
        descriptionField.clear();
        statusCombo.setValue(null);
        categoryCombo.setValue(null);
    }
    private void refreshCategories() {
        Category selected = categoryCombo.getValue();
        try {
            ObservableList<Category> categories = categoryDAO.getAll();
            categoryCombo.setItems(categories);
            if (selected != null) {
                for (Category c : categories) {
                    if (c.getCategoryId() == selected.getCategoryId()) {
                        categoryCombo.setValue(c);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to refresh categories:\n" + e.getMessage());
        }
    }
    private void refreshTable() {
        try {
            ObservableList<MenuItem> data = menuItemDAO.getAll();
            table.setItems(data);
            refreshCategories();
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load items:\n" + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (nameField.getText().isBlank() || priceField.getText().isBlank()
                || statusCombo.getValue() == null || categoryCombo.getValue() == null) {
            AlertHelper.showError("Missing Data", "Please fill in name, price and select availability and category");
            return false;
        }
        try {
            Double.parseDouble(priceField.getText());
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Price must be a number");
            return false;
        }
        return true;
    }

    private void handleAdd() {
        if (!validateForm()) return;
        try {
            int id = idField.getText().isBlank() ? menuItemDAO.getNextId() : Integer.parseInt(idField.getText());
            MenuItem item = new MenuItem(
                    id, nameField.getText(), Double.parseDouble(priceField.getText()),
                    descriptionField.getText(), statusCombo.getValue(),
                    categoryCombo.getValue().getCategoryId()
            );
            menuItemDAO.insert(item);
            AlertHelper.showInfo("Done", "Successfully Added Item successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        MenuItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an item from the table first");
            return;
        }
        if (!validateForm()) return;
        try {
            selected.setItemName(nameField.getText());
            selected.setItemPrice(Double.parseDouble(priceField.getText()));
            selected.setItemDescription(descriptionField.getText());
            selected.setAvailabilityStatus(statusCombo.getValue());
            selected.setCategoryId(categoryCombo.getValue().getCategoryId());
            menuItemDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated Item successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        MenuItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an item from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Item: " + selected.getItemName() + "?");
        if (!confirmed) return;
        try {
            menuItemDAO.delete(selected.getItemId());
            AlertHelper.showInfo("Done", "Successfully Deleted Item successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be orders linked to this item.\n" + ex.getMessage());
        }
    }
}
