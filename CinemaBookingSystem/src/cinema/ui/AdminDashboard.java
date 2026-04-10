package cinema.ui;

import cinema.db.*;
import cinema.model.*;
import cinema.util.UITheme;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Admin dashboard: manage movies, view bookings, view users.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class AdminDashboard {

    private final Stage    stage;
    private final User     admin;
    private final MovieDAO movieDAO   = new MovieDAO();
    private final UserDAO  userDAO    = new UserDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AdminDashboard(Stage stage, User admin) {
        this.stage = stage;
        this.admin = admin;
    }

    public void show() {
        stage.setTitle("🛠  Admin Panel — Cinema Booking System");

        // ── Top bar ──────────────────────────────────────────────────────────
        Label adminLabel = UITheme.heading("🛠  Admin: " + admin.getUsername());
        adminLabel.setTextFill(Color.web(UITheme.C_ACCENT));

        Button btnLogout = new Button("Logout");
        UITheme.styleDangerBtn(btnLogout);
        btnLogout.setOnAction(e -> new LoginScreen(stage).show());

        HBox topBar = new HBox(12, adminLabel, UITheme.hSpacer(), btnLogout);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");

        // ── Tab pane ─────────────────────────────────────────────────────────
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color:" + UITheme.C_PRIMARY + ";");

        Tab moviesTab   = new Tab("  🎬 Movies  ",   buildMoviesTab());
        Tab bookingsTab = new Tab("  📋 Bookings  ", buildBookingsTab());
        Tab usersTab    = new Tab("  👥 Users  ",    buildUsersTab());

        tabPane.getTabs().addAll(moviesTab, bookingsTab, usersTab);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 1050, 680);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MOVIES TAB
    // ══════════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private VBox buildMoviesTab() {

        TableView<Movie> table = new TableView<>();
        UITheme.styleTable(table);

        TableColumn<Movie,String> colId   = mCol("ID",        m -> String.valueOf(m.getMovieId()));
        TableColumn<Movie,String> colName = mCol("Title",     Movie::getMovieName);
        TableColumn<Movie,String> colGen  = mCol("Genre",     Movie::getGenre);
        TableColumn<Movie,String> colLang = mCol("Language",  Movie::getLanguage);
        TableColumn<Movie,String> colDur  = mCol("Duration",  m -> m.getDuration() + " min");
        TableColumn<Movie,String> colShow = mCol("Show Time", Movie::getFormattedShowTime);
        table.getColumns().addAll(colId, colName, colGen, colLang, colDur, colShow);

        Runnable reload = () -> {
            try { table.setItems(FXCollections.observableArrayList(movieDAO.getAllMovies())); }
            catch (SQLException ex) { UITheme.error("DB Error", ex.getMessage()); }
        };
        reload.run();

        // ── Form fields ───────────────────────────────────────────────────────
        TextField fName = styledField("Movie Title");
        TextField fGen  = styledField("Genre (Action, Sci-Fi …)");
        TextField fLang = styledField("Language");
        TextField fDur  = styledField("Duration (minutes)");
        TextField fShow = styledField("Show Time (yyyy-MM-dd HH:mm)");

        Label formStatus = new Label();
        formStatus.setFont(Font.font("Segoe UI", 12));

        Button btnAdd = new Button("➕ Add Movie");
        UITheme.styleSuccessBtn(btnAdd);

        Button btnUpdate = new Button("✏ Update Selected");
        UITheme.styleSecondaryBtn(btnUpdate);

        Button btnDelete = new Button("🗑 Delete Selected");
        UITheme.styleDangerBtn(btnDelete);

        // Populate form from selected row
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, m) -> {
            if (m == null) return;
            fName.setText(m.getMovieName());
            fGen.setText(m.getGenre());
            fLang.setText(m.getLanguage());
            fDur.setText(String.valueOf(m.getDuration()));
            fShow.setText(m.getShowTime().format(DT_FMT));
        });

        btnAdd.setOnAction(e -> {
            Movie m = buildMovieFromFields(fName, fGen, fLang, fDur, fShow, formStatus);
            if (m == null) return;
            try {
                if (movieDAO.addMovie(m)) { reload.run(); clearFields(fName,fGen,fLang,fDur,fShow); setStatus(formStatus,"Movie added!", UITheme.C_SUCCESS); }
            } catch (SQLException ex) { setStatus(formStatus, ex.getMessage(), UITheme.C_DANGER); }
        });

        btnUpdate.setOnAction(e -> {
            Movie sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setStatus(formStatus,"Select a movie to update.", UITheme.C_WARNING); return; }
            Movie m = buildMovieFromFields(fName, fGen, fLang, fDur, fShow, formStatus);
            if (m == null) return;
            m.setMovieId(sel.getMovieId());
            try {
                if (movieDAO.updateMovie(m)) { reload.run(); setStatus(formStatus,"Movie updated!", UITheme.C_SUCCESS); }
            } catch (SQLException ex) { setStatus(formStatus, ex.getMessage(), UITheme.C_DANGER); }
        });

        btnDelete.setOnAction(e -> {
            Movie sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { setStatus(formStatus,"Select a movie to delete.", UITheme.C_WARNING); return; }
            if (UITheme.confirm("Delete Movie", "Delete \"" + sel.getMovieName() + "\"? This removes all its seats and bookings.")) {
                try {
                    if (movieDAO.deleteMovie(sel.getMovieId())) { reload.run(); clearFields(fName,fGen,fLang,fDur,fShow); setStatus(formStatus,"Movie deleted.", UITheme.C_SUCCESS); }
                } catch (SQLException ex) { setStatus(formStatus, ex.getMessage(), UITheme.C_DANGER); }
            }
        });

        // Form layout
        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(10);
        form.setPadding(new Insets(16));
        form.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";-fx-background-radius:10;");

        form.add(UITheme.body("Title"),       0, 0); form.add(fName, 1, 0);
        form.add(UITheme.body("Genre"),       0, 1); form.add(fGen,  1, 1);
        form.add(UITheme.body("Language"),    0, 2); form.add(fLang, 1, 2);
        form.add(UITheme.body("Duration"),    0, 3); form.add(fDur,  1, 3);
        form.add(UITheme.body("Show Time"),   0, 4); form.add(fShow, 1, 4);

        HBox btnRow = new HBox(10, btnAdd, btnUpdate, btnDelete);
        btnRow.setPadding(new Insets(0, 16, 16, 16));

        VBox layout = new VBox(12, table, formStatus, form, btnRow);
        layout.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);
        UITheme.styleRoot(layout);
        return layout;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  BOOKINGS TAB
    // ══════════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private VBox buildBookingsTab() {
        TableView<Booking> table = new TableView<>();
        UITheme.styleTable(table);

        table.getColumns().addAll(
            bCol("Ticket ID",    Booking::getTicketId),
            bCol("Customer",     Booking::getUsername),
            bCol("Movie",        Booking::getMovieName),
            bCol("Seat",         Booking::getSeatNumber),
            bCol("Show Time",    Booking::getShowTime),
            bCol("Booked On",    Booking::getFormattedBookingDate),
            bCol("Payment",      Booking::getPaymentStatus)
        );

        try { table.setItems(FXCollections.observableArrayList(bookingDAO.getAllBookings())); }
        catch (SQLException ex) { UITheme.error("DB Error", ex.getMessage()); }

        Button btnRefresh = new Button("🔄 Refresh");
        UITheme.styleSecondaryBtn(btnRefresh);
        btnRefresh.setOnAction(e -> {
            try { table.setItems(FXCollections.observableArrayList(bookingDAO.getAllBookings())); }
            catch (SQLException ex) { UITheme.error("DB Error", ex.getMessage()); }
        });

        VBox layout = new VBox(12,
                new HBox(UITheme.heading("All Booking Records"), UITheme.hSpacer(), btnRefresh),
                table
        );
        layout.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);
        UITheme.styleRoot(layout);
        return layout;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  USERS TAB
    // ══════════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private VBox buildUsersTab() {
        TableView<User> table = new TableView<>();
        UITheme.styleTable(table);

        table.getColumns().addAll(
            uCol("ID",       u -> String.valueOf(u.getUserId())),
            uCol("Username", User::getUsername),
            uCol("Email",    User::getEmail),
            uCol("Role",     User::getRole)
        );

        try { table.setItems(FXCollections.observableArrayList(userDAO.getAllUsers())); }
        catch (SQLException ex) { UITheme.error("DB Error", ex.getMessage()); }

        VBox layout = new VBox(12, UITheme.heading("Registered Users"), table);
        layout.setPadding(new Insets(16));
        VBox.setVgrow(table, Priority.ALWAYS);
        UITheme.styleRoot(layout);
        return layout;
    }

    // ── Column helpers ────────────────────────────────────────────────────────
    @FunctionalInterface interface Extractor<T> { String get(T t); }

    private TableColumn<Movie,String> mCol(String title, Extractor<Movie> ex) {
        TableColumn<Movie,String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(ex.get(d.getValue())));
        c.setStyle("-fx-alignment:CENTER;"); return c;
    }
    private TableColumn<Booking,String> bCol(String title, Extractor<Booking> ex) {
        TableColumn<Booking,String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(ex.get(d.getValue())));
        c.setStyle("-fx-alignment:CENTER;"); return c;
    }
    private TableColumn<User,String> uCol(String title, Extractor<User> ex) {
        TableColumn<User,String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(ex.get(d.getValue())));
        c.setStyle("-fx-alignment:CENTER;"); return c;
    }

    // ── Field helpers ─────────────────────────────────────────────────────────
    private TextField styledField(String prompt) {
        TextField f = new TextField(); f.setPromptText(prompt);
        UITheme.styleField(f); f.setPrefWidth(250); return f;
    }

    private Movie buildMovieFromFields(TextField fName, TextField fGen,
                                       TextField fLang, TextField fDur,
                                       TextField fShow, Label status) {
        try {
            String name = fName.getText().trim();
            String gen  = fGen.getText().trim();
            String lang = fLang.getText().trim();
            int    dur  = Integer.parseInt(fDur.getText().trim());
            LocalDateTime showTime = LocalDateTime.parse(fShow.getText().trim(), DT_FMT);
            if (name.isEmpty() || gen.isEmpty() || lang.isEmpty()) throw new IllegalArgumentException("Fill all fields");
            return new Movie(0, name, dur, lang, gen, showTime);
        } catch (Exception ex) {
            setStatus(status, "Check inputs. Show Time format: yyyy-MM-dd HH:mm", UITheme.C_DANGER);
            return null;
        }
    }

    private void clearFields(TextField... fields) {
        for (TextField f : fields) f.clear();
    }

    private void setStatus(Label l, String msg, String color) {
        l.setText(msg);
        l.setTextFill(Color.web(color));
    }
}
