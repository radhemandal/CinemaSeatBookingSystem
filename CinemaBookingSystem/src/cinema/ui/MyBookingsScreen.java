package cinema.ui;

import cinema.db.BookingDAO;
import cinema.model.*;
import cinema.util.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * Shows a customer their own booking history.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class MyBookingsScreen {

    private final Stage      stage;
    private final User       currentUser;
    private final BookingDAO bookingDAO = new BookingDAO();

    public MyBookingsScreen(Stage stage, User currentUser) {
        this.stage       = stage;
        this.currentUser = currentUser;
    }

    @SuppressWarnings("unchecked")
    public void show() {
        stage.setTitle("📋  My Bookings");

        // ── Top bar ──────────────────────────────────────────────────────────
        Button btnBack = new Button("← Back to Movies");
        UITheme.styleSecondaryBtn(btnBack);
        btnBack.setOnAction(e -> new MovieListScreen(stage, currentUser).show());

        HBox topBar = new HBox(12, UITheme.title("📋  My Bookings"), UITheme.hSpacer(), btnBack);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Table ────────────────────────────────────────────────────────────
        TableView<Booking> table = new TableView<>();
        UITheme.styleTable(table);

        TableColumn<Booking, String> colTicket  = col("Ticket ID",   b -> b.getTicketId());
        TableColumn<Booking, String> colMovie   = col("Movie",       b -> b.getMovieName());
        TableColumn<Booking, String> colSeat    = col("Seat",        b -> b.getSeatNumber());
        TableColumn<Booking, String> colShow    = col("Show Time",   b -> b.getShowTime());
        TableColumn<Booking, String> colDate    = col("Booked On",   b -> b.getFormattedBookingDate());
        TableColumn<Booking, String> colStatus  = col("Payment",     b -> b.getPaymentStatus());

        styleStatusCol(colStatus);

        table.getColumns().addAll(colTicket, colMovie, colSeat, colShow, colDate, colStatus);

        try {
            List<Booking> bookings = bookingDAO.getBookingsByUser(currentUser.getUserId());
            table.setItems(FXCollections.observableArrayList(bookings));
            if (bookings.isEmpty()) {
                table.setPlaceholder(new Label("You have no bookings yet. Go book some movies!"));
            }
        } catch (SQLException ex) {
            UITheme.error("Database Error", ex.getMessage());
        }

        VBox content = new VBox(16,
                UITheme.body("All your confirmed bookings appear below."),
                table
        );
        content.setPadding(new Insets(24));
        VBox.setVgrow(table, Priority.ALWAYS);
        UITheme.styleRoot(content);

        // ── Root ─────────────────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(content);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 900, 520);
        stage.setScene(scene);
        stage.show();
    }

    @FunctionalInterface
    interface ValueExtractor<T> { String get(T t); }

    private TableColumn<Booking, String> col(String title, ValueExtractor<Booking> extractor) {
        TableColumn<Booking, String> c = new TableColumn<>(title);
        c.setCellValueFactory(data -> new SimpleStringProperty(extractor.get(data.getValue())));
        c.setStyle("-fx-alignment:CENTER;");
        return c;
    }

    private void styleStatusCol(TableColumn<Booking, String> col) {
        col.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item.toLowerCase()) {
                    case "completed" -> UITheme.C_SUCCESS;
                    case "failed"    -> UITheme.C_DANGER;
                    default          -> UITheme.C_WARNING;
                };
                setTextFill(Color.web(color));
                setStyle("-fx-font-weight:bold;-fx-alignment:CENTER;");
            }
        });
    }
}
