package cinema;

import cinema.db.DatabaseConnection;
import cinema.ui.LoginScreen;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Application entry point.
 * Cinema Seat Booking System
 * University of Bedfordshire – BSc (Hons) Software Engineering
 * Author : Radhe Kumar Mandal
 * ID     : 2541151
 *
 * Prerequisites:
 *   1. MySQL running on localhost:3306
 *   2. Run schema.sql to create the database and seed data
 *   3. Adjust DatabaseConnection.PASSWORD if needed
 *   4. JavaFX SDK 26 and MySQL Connector/J on the module path / classpath
 *
 * Build & Run (example with JavaFX SDK at ~/javafx-sdk-26):
 *   javac --module-path ~/javafx-sdk-26/lib --add-modules javafx.controls,javafx.fxml \
 *         -cp mysql-connector-j-8.x.x.jar -d out \
 *         $(find src -name "*.java")
 *
 *   java --module-path ~/javafx-sdk-26/lib --add-modules javafx.controls,javafx.fxml \
 *        -cp "out:mysql-connector-j-8.x.x.jar" cinema.Main
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Test DB connection on startup
        try {
            DatabaseConnection.getInstance();
            // Additional test: try a simple query
            testDatabaseConnection();
        } catch (SQLException ex) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Database Connection Failed");
            alert.setHeaderText("Cannot connect to MySQL");
            alert.setContentText(
                    "Make sure MySQL is running on localhost:3306\n"
                    + "and the password in DatabaseConnection.java is correct.\n\n"
                    + "Error: " + ex.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        new LoginScreen(primaryStage).show();
    }

    private void testDatabaseConnection() throws SQLException {
        try (var stmt = DatabaseConnection.getInstance().createStatement();
             var rs = stmt.executeQuery("SELECT 1")) {
            if (rs.next()) {
                System.out.println("Database connection test successful!");
            }
        }
    }

    @Override
    public void stop() {
        DatabaseConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
