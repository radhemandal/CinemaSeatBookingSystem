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
import java.util.List;
import java.util.UUID;

/**
 * Payment processing screen.
 * Simulates payment → reserves seats → creates bookings.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class PaymentScreen {

    private final Stage      stage;
    private final User       currentUser;
    private final Movie      movie;
    private final List<Seat> selectedSeats;
    private final SeatDAO    seatDAO;
    private final BookingDAO bookingDAO;

    private static final double TICKET_PRICE = 12.00;

    // Payment fields
    private final ComboBox<String> methodBox    = new ComboBox<>();
    private final TextField        cardNumber   = new TextField();
    private final TextField        cardHolder   = new TextField();
    private final TextField        expiry       = new TextField();
    private final TextField        cvv          = new TextField();
    private final Label            statusLabel  = new Label();

    public PaymentScreen(Stage stage, User currentUser, Movie movie,
                         List<Seat> selectedSeats, SeatDAO seatDAO, BookingDAO bookingDAO) {
        this.stage         = stage;
        this.currentUser   = currentUser;
        this.movie         = movie;
        this.selectedSeats = selectedSeats;
        this.seatDAO       = seatDAO;
        this.bookingDAO    = bookingDAO;
    }

    public void show() {
        stage.setTitle("💳  Payment — " + movie.getMovieName());

        // ── Back bar ─────────────────────────────────────────────────────────
        Button btnBack = new Button("← Back to Seats");
        UITheme.styleSecondaryBtn(btnBack);
        btnBack.setOnAction(e -> new SeatSelectionScreen(stage, currentUser, movie).show());

        HBox topBar = new HBox(btnBack);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Order summary card ───────────────────────────────────────────────
        VBox summary = new VBox(10);
        summary.setPadding(new Insets(20));
        UITheme.stylePanelCard(summary);

        summary.getChildren().add(UITheme.heading("📋  Order Summary"));
        summary.getChildren().add(separator());
        summary.getChildren().add(row("Movie:",      movie.getMovieName()));
        summary.getChildren().add(row("Show Time:",  movie.getFormattedShowTime()));

        StringBuilder seatNums = new StringBuilder();
        for (Seat s : selectedSeats) {
            if (seatNums.length() > 0) seatNums.append(", ");
            seatNums.append(s.getSeatNumber());
        }
        summary.getChildren().add(row("Seats:",  seatNums.toString()));
        summary.getChildren().add(row("Tickets:", selectedSeats.size() + " × £" + TICKET_PRICE));

        double total = selectedSeats.size() * TICKET_PRICE;
        Label totalLabel = new Label(String.format("Total:  £%.2f", total));
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 20));
        totalLabel.setTextFill(Color.web(UITheme.C_ACCENT));
        summary.getChildren().add(separator());
        summary.getChildren().add(totalLabel);

        // ── Payment form card ────────────────────────────────────────────────
        methodBox.getItems().addAll("Credit / Debit Card", "Digital Wallet", "Online Banking");
        methodBox.setValue("Credit / Debit Card");
        UITheme.styleCombo(methodBox);
        methodBox.setPrefWidth(300);
        methodBox.setOnAction(e -> updateFormVisibility());

        cardHolder.setPromptText("Name on card");
        cardNumber.setPromptText("1234 5678 9012 3456");
        expiry.setPromptText("MM/YY");
        cvv.setPromptText("CVV");

        for (TextInputControl f : new TextInputControl[]{cardHolder, cardNumber, expiry, cvv}) {
            UITheme.styleField(f);
        }
        cardHolder.setPrefWidth(300);
        cardNumber.setPrefWidth(300);
        expiry.setPrefWidth(140);
        cvv.setPrefWidth(140);

        HBox expiryRow = new HBox(10, expiry, cvv);

        VBox cardFields = new VBox(8,
                new VBox(4, UITheme.body("Cardholder Name"), cardHolder),
                new VBox(4, UITheme.body("Card Number"),     cardNumber),
                new VBox(4, UITheme.body("Expiry / CVV"),    expiryRow)
        );

        statusLabel.setFont(Font.font("Segoe UI", 13));

        Button btnPay = new Button(String.format("Pay  £%.2f", total));
        UITheme.styleSuccessBtn(btnPay);
        btnPay.setPrefWidth(300);
        btnPay.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        btnPay.setOnAction(e -> processPayment());

        VBox payForm = new VBox(14,
                UITheme.heading("💳  Payment Details"),
                separator(),
                new VBox(5, UITheme.body("Payment Method"), methodBox),
                cardFields,
                statusLabel,
                btnPay
        );
        payForm.setPadding(new Insets(20));
        UITheme.stylePanelCard(payForm);

        // ── Root layout ──────────────────────────────────────────────────────
        HBox cards = new HBox(24, summary, payForm);
        cards.setPadding(new Insets(24));
        cards.setAlignment(Pos.TOP_CENTER);
        UITheme.styleRoot(cards);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(cards);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 850, 560);
        stage.setScene(scene);
        stage.show();
    }

    private void updateFormVisibility() {
        // Non-card methods hide card fields (simulated)
        boolean isCard = "Credit / Debit Card".equals(methodBox.getValue());
        cardHolder.setVisible(isCard);
        cardNumber.setVisible(isCard);
        expiry.setVisible(isCard);
        cvv.setVisible(isCard);
    }

    private void processPayment() {
        boolean isCard = "Credit / Debit Card".equals(methodBox.getValue());

        if (isCard) {
            if (cardHolder.getText().trim().isEmpty()
                    || cardNumber.getText().trim().length() < 13
                    || expiry.getText().trim().isEmpty()
                    || cvv.getText().trim().length() < 3) {
                setStatus("Please fill in all card details correctly.", UITheme.C_DANGER);
                return;
            }
        }

        // Step 1: Atomically reserve all seats
        List<Integer> reserved = new java.util.ArrayList<>();
        try {
            for (Seat seat : selectedSeats) {
                if (seatDAO.reserveSeat(seat.getSeatId())) {
                    reserved.add(seat.getSeatId());
                } else {
                    // Another user grabbed this seat — rollback all reservations
                    for (int id : reserved) seatDAO.releaseSeat(id);
                    UITheme.error("Seat Conflict",
                            "Seat " + seat.getSeatNumber() + " was just taken by another user.\n"
                                    + "Please go back and choose a different seat.");
                    new SeatSelectionScreen(stage, currentUser, movie).show();
                    return;
                }
            }
        } catch (SQLException ex) {
            UITheme.error("Database Error", ex.getMessage()); return;
        }

        // Step 2: Confirm seats as booked and create booking records
        try {
            for (Seat seat : selectedSeats) {
                seatDAO.confirmSeat(seat.getSeatId());

                String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                Booking booking = new Booking(0, currentUser.getUserId(), seat.getSeatId(),
                        LocalDateTime.now(), "completed", ticketId);
                bookingDAO.createBooking(booking);
            }

            // Step 3: Show confirmation screen
            setStatus("Payment successful! Redirecting…", UITheme.C_SUCCESS);
            new BookingConfirmationScreen(stage, currentUser, movie, selectedSeats).show();

        } catch (SQLException ex) {
            // Release all reserved seats on failure
            for (int id : reserved) {
                try { seatDAO.releaseSeat(id); } catch (SQLException ignored) {}
            }
            UITheme.error("Payment Failed", "An error occurred: " + ex.getMessage());
        }
    }

    private void setStatus(String msg, String color) {
        statusLabel.setText(msg);
        statusLabel.setTextFill(Color.web(color));
    }

    private Region separator() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setStyle("-fx-background-color:#0F3460;");
        return r;
    }

    private HBox row(String label, String value) {
        Label l = UITheme.body(label);
        l.setMinWidth(90);
        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", 13));
        v.setTextFill(Color.web(UITheme.C_TEXT));
        v.setWrapText(true);
        HBox h = new HBox(10, l, v);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }
}
