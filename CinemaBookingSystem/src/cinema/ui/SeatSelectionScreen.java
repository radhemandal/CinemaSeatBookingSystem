package cinema.ui;

import cinema.db.BookingDAO;
import cinema.db.SeatDAO;
import cinema.model.*;
import cinema.util.UITheme;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Interactive seat map for a selected movie.
 * Green = available, Red = booked, Blue = selected by this user.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class SeatSelectionScreen {

    private final Stage      stage;
    private final User       currentUser;
    private final Movie      movie;
    private final SeatDAO    seatDAO    = new SeatDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final List<Seat>   seats        = new ArrayList<>();
    private final Set<Integer> selectedIds  = new LinkedHashSet<>();
    private final Map<Integer, Button> seatButtons = new HashMap<>();

    private Label statusLabel;
    private Label totalLabel;

    private static final double TICKET_PRICE = 12.00;

    public SeatSelectionScreen(Stage stage, User currentUser, Movie movie) {
        this.stage       = stage;
        this.currentUser = currentUser;
        this.movie       = movie;
    }

    public void show() {
        stage.setTitle("🎟  Select Seats — " + movie.getMovieName());

        // ── Movie info header ────────────────────────────────────────────────
        Label movieTitle = UITheme.title("🎬  " + movie.getMovieName());
        Label details    = UITheme.body(
                "🎭 " + movie.getGenre()
                + "   🌐 " + movie.getLanguage()
                + "   ⏱ " + movie.getDuration() + " min"
                + "   🕐 " + movie.getFormattedShowTime());

        Button btnBack = new Button("← Back");
        UITheme.styleSecondaryBtn(btnBack);
        btnBack.setOnAction(e -> new MovieListScreen(stage, currentUser).show());

        VBox header = new VBox(6, movieTitle, details);
        HBox topBar = new HBox(12, header, UITheme.hSpacer(), btnBack);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Legend ───────────────────────────────────────────────────────────
        HBox legend = new HBox(20,
                legendDot(UITheme.SEAT_AVAIL,    "Available"),
                legendDot(UITheme.SEAT_SELECTED, "Selected"),
                legendDot(UITheme.SEAT_BOOKED,   "Booked"),
                legendDot(UITheme.SEAT_RESERVED, "Reserved")
        );
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(12, 0, 12, 0));

        // ── Screen indicator ─────────────────────────────────────────────────
        Label screenBar = new Label("[ S C R E E N ]");
        screenBar.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        screenBar.setTextFill(Color.web(UITheme.C_MUTED));
        screenBar.setMaxWidth(Double.MAX_VALUE);
        screenBar.setAlignment(Pos.CENTER);
        screenBar.setPadding(new Insets(6, 0, 14, 0));
        screenBar.setStyle("-fx-background-color:#0F3460;"
                + "-fx-background-radius:4;");

        // ── Seat grid ────────────────────────────────────────────────────────
        GridPane seatGrid = new GridPane();
        seatGrid.setHgap(8);
        seatGrid.setVgap(8);
        seatGrid.setAlignment(Pos.CENTER);
        seatGrid.setPadding(new Insets(10));

        loadSeats(seatGrid);

        ScrollPane seatScroll = new ScrollPane(seatGrid);
        seatScroll.setFitToWidth(true);
        seatScroll.setFitToHeight(true);
        seatScroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;");

        VBox seatArea = new VBox(10, screenBar, seatScroll);
        seatArea.setPadding(new Insets(16, 24, 16, 24));
        UITheme.styleRoot(seatArea);

        // ── Bottom action panel ──────────────────────────────────────────────
        statusLabel = UITheme.body("Select seats to book.");
        totalLabel  = UITheme.accent("Total: £0.00");
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

        Button btnConfirm = new Button("Proceed to Payment →");
        UITheme.stylePrimaryBtn(btnConfirm);
        btnConfirm.setOnAction(e -> proceedToPayment());

        Button btnClear = new Button("Clear Selection");
        UITheme.styleDangerBtn(btnClear);
        btnClear.setOnAction(e -> clearSelection());

        HBox actionBar = new HBox(16, statusLabel, UITheme.hSpacer(), totalLabel, btnClear, btnConfirm);
        actionBar.setAlignment(Pos.CENTER_LEFT);
        actionBar.setPadding(new Insets(14, 24, 14, 24));
        actionBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Root ─────────────────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(new VBox(legend, seatArea));
        root.setBottom(actionBar);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 900, 620);
        stage.setScene(scene);
        stage.show();
    }

    private void loadSeats(GridPane grid) {
        grid.getChildren().clear();
        seats.clear();
        seatButtons.clear();
        selectedIds.clear();

        try {
            List<Seat> loaded = seatDAO.getSeatsByMovie(movie.getMovieId());
            seats.addAll(loaded);

            // Group by row letter
            Map<String, List<Seat>> byRow = new LinkedHashMap<>();
            for (Seat s : seats) {
                String row = s.getSeatNumber().substring(0, 1);
                byRow.computeIfAbsent(row, k -> new ArrayList<>()).add(s);
            }

            int rowIdx = 0;
            for (Map.Entry<String, List<Seat>> entry : byRow.entrySet()) {
                // Row label
                Label rowLabel = new Label(entry.getKey());
                rowLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
                rowLabel.setTextFill(Color.web(UITheme.C_MUTED));
                rowLabel.setMinWidth(22);
                rowLabel.setAlignment(Pos.CENTER_RIGHT);
                grid.add(rowLabel, 0, rowIdx);

                List<Seat> rowSeats = entry.getValue();
                int colIdx = 1;

                for (int i = 0; i < rowSeats.size(); i++) {
                    // Aisle gap in the middle
                    if (i == rowSeats.size() / 2) {
                        Region aisle = new Region();
                        aisle.setMinWidth(14);
                        grid.add(aisle, colIdx++, rowIdx);
                    }
                    Seat seat = rowSeats.get(i);
                    Button btn = buildSeatButton(seat);
                    seatButtons.put(seat.getSeatId(), btn);
                    grid.add(btn, colIdx++, rowIdx);
                }
                rowIdx++;
            }
        } catch (SQLException ex) {
            UITheme.error("Database Error", "Could not load seats: " + ex.getMessage());
        }
    }

    private Button buildSeatButton(Seat seat) {
        Button btn = new Button(seat.getSeatNumber());
        btn.setMinSize(54, 40);
        btn.setMaxSize(54, 40);
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));

        applySeatStyle(btn, seat.getStatus(), false);

        if (seat.isAvailable()) {
            btn.setOnAction(e -> toggleSeat(seat, btn));
        } else {
            btn.setDisable(false); // visible but not clickable
            btn.setOnAction(e -> {
                statusLabel.setText("Seat " + seat.getSeatNumber() + " is " + seat.getStatus() + ".");
                statusLabel.setTextFill(Color.web(UITheme.C_WARNING));
            });
        }
        return btn;
    }

    private void toggleSeat(Seat seat, Button btn) {
        int id = seat.getSeatId();
        if (selectedIds.contains(id)) {
            selectedIds.remove(id);
            applySeatStyle(btn, "available", false);
        } else {
            selectedIds.add(id);
            applySeatStyle(btn, "selected", false);
        }
        updateStatus();
    }

    private void applySeatStyle(Button btn, String status, boolean disabled) {
        String bg = switch (status) {
            case "available" -> UITheme.SEAT_AVAIL;
            case "selected"  -> UITheme.SEAT_SELECTED;
            case "booked"    -> UITheme.SEAT_BOOKED;
            case "reserved"  -> UITheme.SEAT_RESERVED;
            default          -> "#888";
        };
        btn.setStyle("-fx-background-color:" + bg + ";"
                + "-fx-text-fill:#FFFFFF;"
                + "-fx-background-radius:6;"
                + "-fx-cursor:" + (status.equals("available") || status.equals("selected") ? "hand" : "default") + ";"
                + "-fx-font-weight:bold;");
        btn.setDisable(disabled);
    }

    private void updateStatus() {
        int count = selectedIds.size();
        double total = count * TICKET_PRICE;
        statusLabel.setText(count == 0 ? "Select seats to book."
                : count + " seat(s) selected.");
        statusLabel.setTextFill(Color.web(UITheme.C_TEXT));
        totalLabel.setText(String.format("Total:  £%.2f", total));
    }

    private void clearSelection() {
        for (int id : selectedIds) {
            Button btn = seatButtons.get(id);
            if (btn != null) applySeatStyle(btn, "available", false);
        }
        selectedIds.clear();
        updateStatus();
    }

    private void proceedToPayment() {
        if (selectedIds.isEmpty()) {
            UITheme.error("No Seats Selected", "Please select at least one seat before proceeding.");
            return;
        }

        // Collect selected Seat objects
        List<Seat> selectedSeats = new ArrayList<>();
        for (Seat s : seats) {
            if (selectedIds.contains(s.getSeatId())) selectedSeats.add(s);
        }
        new PaymentScreen(stage, currentUser, movie, selectedSeats, seatDAO, bookingDAO).show();
    }

    // ── Legend helper ─────────────────────────────────────────────────────────
    private HBox legendDot(String color, String label) {
        Region dot = new Region();
        dot.setMinSize(16, 16);
        dot.setMaxSize(16, 16);
        dot.setStyle("-fx-background-color:" + color + ";-fx-background-radius:4;");
        Label lbl = UITheme.body(label);
        HBox h = new HBox(6, dot, lbl);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }
}
