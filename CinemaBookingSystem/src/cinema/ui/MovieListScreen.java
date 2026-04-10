package cinema.ui;

import cinema.db.MovieDAO;
import cinema.model.Movie;
import cinema.model.User;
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
 * Displays all available movies as clickable cards.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class MovieListScreen {

    private final Stage    stage;
    private final User     currentUser;
    private final MovieDAO movieDAO = new MovieDAO();

    public MovieListScreen(Stage stage, User currentUser) {
        this.stage       = stage;
        this.currentUser = currentUser;
    }

    public void show() {
        stage.setTitle("🎬  Now Showing");

        // ── Top bar ──────────────────────────────────────────────────────────
        Label welcome = UITheme.heading("Welcome, " + currentUser.getUsername() + "  👋");
        welcome.setTextFill(Color.web(UITheme.C_TEXT));

        Button btnMyBookings = new Button("My Bookings");
        UITheme.styleSecondaryBtn(btnMyBookings);
        btnMyBookings.setOnAction(e -> new MyBookingsScreen(stage, currentUser).show());

        Button btnLogout = new Button("Logout");
        UITheme.styleDangerBtn(btnLogout);
        btnLogout.setOnAction(e -> new LoginScreen(stage).show());

        HBox topBar = new HBox(12, welcome, UITheme.hSpacer(), btnMyBookings, btnLogout);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 24, 16, 24));
        topBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Movie grid ───────────────────────────────────────────────────────
        FlowPane grid = new FlowPane(Orientation.HORIZONTAL);
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(24));
        grid.setAlignment(Pos.TOP_LEFT);
        UITheme.styleRoot(grid);

        try {
            List<Movie> movies = movieDAO.getAllMovies();
            if (movies.isEmpty()) {
                Label none = UITheme.heading("No movies currently available.");
                none.setTextFill(Color.web(UITheme.C_MUTED));
                grid.getChildren().add(none);
            } else {
                for (Movie m : movies) {
                    grid.getChildren().add(buildMovieCard(m));
                }
            }
        } catch (SQLException ex) {
            UITheme.error("Database Error", ex.getMessage());
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:" + UITheme.C_PRIMARY + ";"
                + "-fx-background:" + UITheme.C_PRIMARY + ";");

        // ── Root ─────────────────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scroll);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 950, 650);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    private VBox buildMovieCard(Movie m) {
        // Emoji genre icon
        String icon = genreIcon(m.getGenre());

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(42));
        iconLabel.setAlignment(Pos.CENTER);

        Label title = new Label(m.getMovieName());
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        title.setTextFill(Color.web(UITheme.C_TEXT));
        title.setWrapText(true);
        title.setMaxWidth(200);

        Label genre = UITheme.body("🎭 " + m.getGenre());
        Label lang  = UITheme.body("🌐 " + m.getLanguage());
        Label dur   = UITheme.body("⏱  " + m.getDuration() + " min");
        Label time  = UITheme.accent("🕐 " + m.getFormattedShowTime());

        Button btnBook = new Button("Book Seats →");
        UITheme.stylePrimaryBtn(btnBook);
        btnBook.setMaxWidth(Double.MAX_VALUE);
        btnBook.setOnAction(e -> new SeatSelectionScreen(stage, currentUser, m).show());

        VBox card = new VBox(10, iconLabel, title, genre, lang, dur, time, btnBook);
        card.setPadding(new Insets(18));
        card.setAlignment(Pos.TOP_LEFT);
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";"
                + "-fx-background-radius:14;"
                + "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),10,0,0,3);"
                + "-fx-cursor:hand;");

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color:#1e2a50;"
                        + "-fx-background-radius:14;"
                        + "-fx-effect:dropshadow(gaussian,rgba(233,69,96,0.5),16,0,0,4);"
                        + "-fx-cursor:hand;"));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color:" + UITheme.C_SECONDARY + ";"
                        + "-fx-background-radius:14;"
                        + "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),10,0,0,3);"
                        + "-fx-cursor:hand;"));

        return card;
    }

    private String genreIcon(String genre) {
        if (genre == null) return "🎬";
        return switch (genre.toLowerCase()) {
            case "action"  -> "💥";
            case "sci-fi"  -> "🚀";
            case "drama"   -> "🎭";
            case "comedy"  -> "😂";
            case "horror"  -> "👻";
            case "romance" -> "❤️";
            case "thriller"-> "🔪";
            default        -> "🎬";
        };
    }
}
