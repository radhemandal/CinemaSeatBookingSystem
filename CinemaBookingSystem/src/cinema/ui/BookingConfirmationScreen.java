package cinema.ui;

import cinema.db.BookingDAO;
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
import java.util.List;

/**
 * Booking confirmation / ticket screen shown after successful payment.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class BookingConfirmationScreen {

    private final Stage      stage;
    private final User       currentUser;
    private final Movie      movie;
    private final List<Seat> bookedSeats;
    private final BookingDAO bookingDAO = new BookingDAO();

    public BookingConfirmationScreen(Stage stage, User currentUser,
                                     Movie movie, List<Seat> bookedSeats) {
        this.stage       = stage;
        this.currentUser = currentUser;
        this.movie       = movie;
        this.bookedSeats = bookedSeats;
    }

    public void show() {
        stage.setTitle("✅  Booking Confirmed!");

        // ── Ticket card ──────────────────────────────────────────────────────
        Label checkMark = new Label("✅");
        checkMark.setFont(Font.font(64));
        checkMark.setAlignment(Pos.CENTER);

        Label confirmed = new Label("Booking Confirmed!");
        confirmed.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        confirmed.setTextFill(Color.web(UITheme.C_SUCCESS));
        confirmed.setAlignment(Pos.CENTER);

        Label subtitle = UITheme.body("Your seats have been successfully booked. Enjoy the show!");
        subtitle.setAlignment(Pos.CENTER);

        Region div = divider();

        // Movie details block
        VBox details = new VBox(10,
                infoRow("🎬  Movie",     movie.getMovieName()),
                infoRow("🎭  Genre",     movie.getGenre()),
                infoRow("🌐  Language",  movie.getLanguage()),
                infoRow("🕐  Show Time", movie.getFormattedShowTime()),
                infoRow("👤  Customer",  currentUser.getUsername())
        );

        // Seat + ticket block
        try {
            List<Booking> bookings = bookingDAO.getBookingsByUser(currentUser.getUserId());
            StringBuilder seats   = new StringBuilder();
            StringBuilder tickets = new StringBuilder();

            // Match last N bookings to our selected seats
            int n = bookedSeats.size();
            List<Booking> latest = bookings.subList(0, Math.min(n, bookings.size()));
            for (Booking b : latest) {
                if (seats.length() > 0) { seats.append(", "); tickets.append("\n"); }
                seats.append(b.getSeatNumber());
                tickets.append(b.getTicketId());
            }
            details.getChildren().add(infoRow("💺  Seats",      seats.toString()));
            details.getChildren().add(infoRow("🎫  Ticket IDs", tickets.toString()));
        } catch (SQLException ex) {
            details.getChildren().add(UITheme.body("Could not load ticket IDs."));
        }

        double total = bookedSeats.size() * 12.00;
        Label totalLabel = new Label(String.format("Total Paid:  £%.2f", total));
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 20));
        totalLabel.setTextFill(Color.web(UITheme.C_ACCENT));

        Region div2 = divider();

        // Action buttons
        Button btnHome = new Button("🏠  Browse More Movies");
        UITheme.stylePrimaryBtn(btnHome);
        btnHome.setOnAction(e -> new MovieListScreen(stage, currentUser).show());

        Button btnBookings = new Button("📋  My Bookings");
        UITheme.styleSecondaryBtn(btnBookings);
        btnBookings.setOnAction(e -> new MyBookingsScreen(stage, currentUser).show());

        HBox btns = new HBox(16, btnHome, btnBookings);
        btns.setAlignment(Pos.CENTER);

        VBox card = new VBox(16,
                checkMark, confirmed, subtitle,
                div, details,
                div2, totalLabel,
                btns
        );
        card.setPadding(new Insets(36));
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(520);
        UITheme.stylePanelCard(card);

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(40));
        UITheme.styleRoot(center);

        Scene scene = new Scene(center, 620, 660);
        stage.setScene(scene);
        stage.show();
    }

    private HBox infoRow(String label, String value) {
        Label l = UITheme.body(label);
        l.setMinWidth(130);
        Label v = new Label(value);
        v.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        v.setTextFill(Color.web(UITheme.C_TEXT));
        v.setWrapText(true);
        HBox h = new HBox(12, l, v);
        h.setAlignment(Pos.TOP_LEFT);
        return h;
    }

    private Region divider() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setStyle("-fx-background-color:#0F3460;");
        return r;
    }
}
