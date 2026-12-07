package restaurant;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.sql.SQLException;

public class EmployeeTab extends Tab {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final BranchDAO branchDAO = new BranchDAO();

    private final TableView<Employee> table = new TableView<>();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField positionField = new TextField();
    private final TextField salaryField = new TextField();
    private final TextField phoneField = new TextField();
    private final ComboBox<Branch> branchCombo = new ComboBox<>();

    public EmployeeTab() {
        super("Employees");
        setClosable(false);
        buildUI();
        loadBranches();
        refreshTable();
    }

    private void buildUI() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        TableColumn<Employee, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));

        TableColumn<Employee, String> colName = new TableColumn<>("Full Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("employeeFullName"));
        colName.setPrefWidth(180);

        TableColumn<Employee, String> colPosition = new TableColumn<>("Position");
        colPosition.setCellValueFactory(new PropertyValueFactory<>("employeePosition"));
        colPosition.setPrefWidth(120);

        TableColumn<Employee, Double> colSalary = new TableColumn<>("Salary");
        colSalary.setCellValueFactory(new PropertyValueFactory<>("employeeSalary"));
        colSalary.setPrefWidth(100);

        TableColumn<Employee, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("employeePhone"));
        colPhone.setPrefWidth(130);

        TableColumn<Employee, String> colBranch = new TableColumn<>("Branch");
        colBranch.setCellValueFactory(new PropertyValueFactory<>("branchName"));
        colBranch.setPrefWidth(150);

        table.getColumns().addAll(colId, colName, colPosition, colSalary, colPhone, colBranch);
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
        positionField.setPromptText("Position");
        salaryField.setPromptText("Salary");
        phoneField.setPromptText("Phone");
        branchCombo.setPromptText("Select Branch");
        branchCombo.setPrefWidth(200);

        branchCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Branch b) {
                return b == null ? "" : b.getBranchName();
            }
            @Override
            public Branch fromString(String s) {
                return null;
            }
        });

        form.addRow(0, new Label("ID:"), idField, new Label("Name:"), nameField);
        form.addRow(1, new Label("Position:"), positionField, new Label("Salary:"), salaryField);
        form.addRow(2, new Label("Phone:"), phoneField, new Label("Branch:"), branchCombo);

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

    private void loadBranches() {
        try {
            ObservableList<Branch> branches = branchDAO.getAll();
            branchCombo.setItems(branches);
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load branch list:\n" + e.getMessage());
        }
    }

    private void fillForm(Employee emp) {
        idField.setText(String.valueOf(emp.getEmployeeId()));
        idField.setDisable(true);
        nameField.setText(emp.getEmployeeFullName());
        positionField.setText(emp.getEmployeePosition());
        salaryField.setText(String.valueOf(emp.getEmployeeSalary()));
        phoneField.setText(emp.getEmployeePhone());
        for (Branch b : branchCombo.getItems()) {
            if (b.getBranchId() == emp.getBranchId()) {
                branchCombo.setValue(b);
                break;
            }
        }
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        idField.setDisable(false);
        nameField.clear();
        positionField.clear();
        salaryField.clear();
        phoneField.clear();
        branchCombo.setValue(null);
    }
    private void refreshBranches() {
        Branch selected = branchCombo.getValue();
        try {
            ObservableList<Branch> branches = branchDAO.getAll();
            branchCombo.setItems(branches);
            
            if (selected != null) {
                for (Branch b : branches) {
                    if (b.getBranchId() == selected.getBranchId()) {
                        branchCombo.setValue(b);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to refresh branch list:\n" + e.getMessage());
        }
    }
    
    
    private void refreshTable() {
        try {
            ObservableList<Employee> data = employeeDAO.getAll();
            table.setItems(data);
            refreshBranches();
        } catch (SQLException e) {
            AlertHelper.showError("Connection Error", "Failed to load employees:\n" + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (nameField.getText().isBlank() || positionField.getText().isBlank()
                || salaryField.getText().isBlank() || branchCombo.getValue() == null) {
            AlertHelper.showError("Missing Data", "Please fill in all fields and select a branch");
            return false;
        }
        try {
            Double.parseDouble(salaryField.getText());
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "Salary must be a number");
            return false;
        }
        return true;
    }

    private void handleAdd() {
        if (!validateForm()) return;
        try {
            int id = idField.getText().isBlank() ? employeeDAO.getNextId() : Integer.parseInt(idField.getText());
            Employee emp = new Employee(
                    id, nameField.getText(), positionField.getText(),
                    Double.parseDouble(salaryField.getText()), phoneField.getText(),
                    branchCombo.getValue().getBranchId()
            );
            employeeDAO.insert(emp);
            AlertHelper.showInfo("Done", "Successfully Added employee successfully");
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Error", "ID must be an integer");
        } catch (SQLException ex) {
            AlertHelper.showError("Add Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an employee from the table first");
            return;
        }
        if (!validateForm()) return;
        try {
            selected.setEmployeeFullName(nameField.getText());
            selected.setEmployeePosition(positionField.getText());
            selected.setEmployeeSalary(Double.parseDouble(salaryField.getText()));
            selected.setEmployeePhone(phoneField.getText());
            selected.setBranchId(branchCombo.getValue().getBranchId());
            employeeDAO.update(selected);
            AlertHelper.showInfo("Done", "Successfully Updated employee successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Edit Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("No Selection", "Please select an employee from the table first");
            return;
        }
        boolean confirmed = AlertHelper.confirm("Confirm Delete",
                "Are you sure you want to delete Employee: " + selected.getEmployeeFullName() + "?");
        if (!confirmed) return;
        try {
            employeeDAO.delete(selected.getEmployeeId());
            AlertHelper.showInfo("Done", "Successfully Deleted employee successfully");
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            AlertHelper.showError("Delete Error",
                    "Cannot delete, there may be payments linked to this employee.\n" + ex.getMessage());
        }
    }
}
