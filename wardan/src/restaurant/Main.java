package restaurant;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.sql.SQLException;
public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            try (java.sql.Connection connection = DatabaseConnection.getConnection()) { connection.getMetaData(); }
        } catch (SQLException e) {
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return;
        }
        try {
            BorderPane root = new BorderPane();
            TabPane tabPane = new TabPane();
            tabPane.getTabs().addAll(
                    new BranchTab(),
                    new CategoryTab(),
                    new CustomerTab(),
                    new EmployeeTab(),
                    new MenuItemTab(),
                    new OrderTab(),
                    new PaymentTab(),
                    new ChartsTab()
            );
            root.setCenter(tabPane);
            Scene scene = new Scene(root, 1100, 700);
            primaryStage.setTitle("Wardan - Branch and Order Management System");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
