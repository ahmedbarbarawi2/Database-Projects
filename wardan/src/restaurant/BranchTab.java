package restaurant;


import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;

/**
 * Branch management tab: view / add / edit / delete.
 */
public class BranchTab extends Tab {

    private final BranchDAO branchDAO = new BranchDAO();
    private final TableView<Branch> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField locationField = new TextField();
    private final TextField phoneField = new TextField();

    public BranchTab() {
        super("Branches");
        setClosable(false);
        buildUI();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // ---------- Table ----------
        TableColumn<Branch, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("branchId"));

        TableColumn<Branch, String> colName = new TableColumn<>("Branch Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("branchName"));
        colName.setPrefWidth(150);

        TableColumn<Branch, String> colLocation = new TableColumn<>("Location");
        colLocation.setCellValueFactory(new PropertyValueFactory<>("branchLocation"));
        colLocation.setPrefWidth(300);

        TableColumn<Branch, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("branchPhone"));
        colPhone.setPrefWidth(130);

        table.getColumns().addAll(colId, colName, colLocation, colPhone);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) fillForm(newVal);
        });

        // ---------- Input Form ----------
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15, 0, 0, 0));

        idField.setPromptText("ID");
        nameField.setPromptText("Branch Name");
        locationField.setPromptText("Location");
        phoneField.setPromptText("Phone");

        form.addRow(0, new Label("ID:"), idField, new Label("Branch Name:"), nameField);
        form.addRow(1, new Label("Location:"), locationField, new Label("Phone:"), phoneField);

        // ---------- Buttons ----------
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

    private void fillForm(Branch b) {
        idField.setText(String.valueOf(b.getBranchId()));
        idField.setDisable(true); // Primary key is not editable
        nameField.setText(b.getBranchName());
        locationField.setText(b.getBranchLocation());
        phoneField.setText(b.getBranchPhone());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        nameField.clear();
        locationField.clear();
        phoneField.clear();
    }

    private void refreshTable() {
        try {
            ObservableList<Branch> data = branchDAO.getAll();
            table.setItems(data);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load branches:\n" + e.getMessage());
        }
    }

    private void handleAdd() {
        try {
            if (nameField.getText().isBlank()) {
                AlertHelper.showError("Missing Data", "Please enter the branch name");
                return;
            }
            int id = idField.getText().isBlank() ? branchDAO.getNextId() : Integer.parseInt(idField.getText());
            Branch b = new Branch(id, nameField.getText(), locationField.getText(), phoneField.getText());
            branchDAO.insert(b);
            AlertHelper.showInfo("Done", "Successfully Added Branch successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Branch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a branch from the table first");
            return;
        }
        try {
            selected.setBranchName(nameField.getText());
            selected.setBranchLocation(locationField.getText());
            selected.setBranchPhone(phoneField.getText());
            branchDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated Branch successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Branch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select a branch from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Branch: " + selected.getBranchName() + "?");
        if (!confirmed) return;
        try {
            branchDAO.delete(selected.getBranchId());
            AlertHelper.showInfo("Done", "Successfully Deleted Branch successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be employees or orders linked to this branch.\n" + ex.getMessage());
        }
    }
}
