package restaurant;


import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;

public class CategoryTab extends Tab {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final TableView<Category> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();

    public CategoryTab() {
        super("Categories");
        setClosable(false);
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableColumn<Category, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("categoryId"));

        TableColumn<Category, String> colName = new TableColumn<>("Category Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colName.setPrefWidth(250);

        table.getColumns().addAll(colId, colName);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("ID");
        nameField.setPromptText("Category Name");

        form.addRow(0, new Label("ID:"), idField, new Label("Name:"), nameField);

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

    private void fillForm(Category c) {
        idField.setText(String.valueOf(c.getCategoryId()));
        idField.setDisable(true);
        nameField.setText(c.getCategoryName());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        nameField.clear();
    }

    private void refreshTable() {
        try {
            ObservableList<Category> data = categoryDAO.getAll();
            table.setItems(data);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load categories:\n" + e.getMessage());
        }
    }

    private void handleAdd() {
        try {
            if (nameField.getText().isBlank()) {
                AlertHelper.showError("Missing Data", "Please enter the category name");
                return;
            }
            int id = idField.getText().isBlank() ? categoryDAO.getNextId() : Integer.parseInt(idField.getText());
            Category c = new Category(id, nameField.getText());
            categoryDAO.insert(c);
            AlertHelper.showInfo("Done", "Successfully Added Category successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a category from the table first");
            return;
        }
        try {
            selected.setCategoryName(nameField.getText());
            categoryDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated Category successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Category selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a category from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Category: " + selected.getCategoryName() + "?");
        if (!confirmed) return;
        try {
            categoryDAO.delete(selected.getCategoryId());
            AlertHelper.showInfo("Done", "Successfully Deleted Category successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be menu items linked to this category.\n" + ex.getMessage());
        }
    }
}
