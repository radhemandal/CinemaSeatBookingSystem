package cinema.ui;

import cinema.db.UserDAO;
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

/**
 * Login / Registration screen.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class LoginScreen {

    private final Stage     stage;
    private final UserDAO   userDAO = new UserDAO();

    // Login widgets
    private final TextField     loginUser   = new TextField();
    private final PasswordField loginPass   = new PasswordField();
    private final Label         loginStatus = new Label();

    // Register widgets
    private final TextField     regUser   = new TextField();
    private final TextField     regEmail  = new TextField();
    private final PasswordField regPass   = new PasswordField();
    private final PasswordField regPass2  = new PasswordField();
    private final Label         regStatus = new Label();

    public LoginScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        stage.setTitle("🎬  Cinema Seat Booking System");

        // ── Left branding panel ──────────────────────────────────────────────
        VBox brand = new VBox(16);
        brand.setAlignment(Pos.CENTER);
        brand.setPadding(new Insets(40));
        brand.setStyle("-fx-background-color:" + UITheme.C_SECONDARY + ";");
        brand.setPrefWidth(320);

        Label logo = new Label("🎬");
        logo.setFont(Font.font(64));

        Label appName = UITheme.title("Cinema Booking");
        appName.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 28));
        appName.setTextFill(Color.web(UITheme.C_ACCENT));
        appName.setWrapText(true);
        appName.setTextAlignment(TextAlignment.CENTER);

        Label tagline = UITheme.body("University of Bedfordshire\nBSc (Hons) Software Engineering\nPrinciple of Programming");
        tagline.setTextAlignment(TextAlignment.CENTER);
        tagline.setWrapText(true);

        Label student = UITheme.accent("Radhe Kumar Mandal\nID: 2541151");
        student.setTextAlignment(TextAlignment.CENTER);
        student.setWrapText(true);

        brand.getChildren().addAll(logo, appName, tagline, student);

        // ── Tab pane (Login | Register) ──────────────────────────────────────
        TabPane tabs = new TabPane();
        tabs.setStyle("-fx-background-color:" + UITheme.C_PRIMARY + ";"
                + "-fx-tab-min-width:120;");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab loginTab = new Tab("  Login  ", buildLoginPane());
        Tab regTab   = new Tab("  Register  ", buildRegisterPane());
        tabs.getTabs().addAll(loginTab, regTab);

        // ── Root layout ──────────────────────────────────────────────────────
        HBox root = new HBox(brand, tabs);
        HBox.setHgrow(tabs, Priority.ALWAYS);
        UITheme.styleRoot(root);

        Scene scene = new Scene(root, 780, 520);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    // ── Login pane ────────────────────────────────────────────────────────────
    private VBox buildLoginPane() {
        loginUser.setPromptText("Username");
        loginPass.setPromptText("Password");
        UITheme.styleField(loginUser);
        UITheme.styleField(loginPass);
        loginUser.setPrefWidth(300);
        loginPass.setPrefWidth(300);

        loginStatus.setFont(Font.font("Segoe UI", 13));
        loginStatus.setTextFill(Color.web(UITheme.C_DANGER));

        Button btnLogin = new Button("Login");
        UITheme.stylePrimaryBtn(btnLogin);
        btnLogin.setPrefWidth(300);
        btnLogin.setOnAction(e -> handleLogin());

        // Allow Enter key to login
        loginPass.setOnAction(e -> handleLogin());
        loginUser.setOnAction(e -> loginPass.requestFocus());

        VBox pane = new VBox(18,
                UITheme.title("Welcome Back"),
                UITheme.body("Sign in to your account"),
                new VBox(6, UITheme.body("Username"), loginUser),
                new VBox(6, UITheme.body("Password"), loginPass),
                loginStatus,
                btnLogin
        );
        pane.setAlignment(Pos.CENTER_LEFT);
        pane.setPadding(new Insets(40));
        UITheme.styleRoot(pane);
        return pane;
    }

    private void handleLogin() {
        String u = loginUser.getText().trim();
        String p = loginPass.getText();
        if (u.isEmpty() || p.isEmpty()) {
            loginStatus.setText("Please fill in all fields.");
            loginStatus.setTextFill(Color.web(UITheme.C_WARNING));
            return;
        }
        try {
            User user = userDAO.authenticate(u, p);
            if (user != null) {
                loginStatus.setText("Login successful!");
                loginStatus.setTextFill(Color.web(UITheme.C_SUCCESS));
                if (user.isAdmin()) {
                    new AdminDashboard(stage, user).show();
                } else {
                    new MovieListScreen(stage, user).show();
                }
            } else {
                loginStatus.setText("Invalid username or password.");
                loginStatus.setTextFill(Color.web(UITheme.C_DANGER));
            }
        } catch (SQLException ex) {
            loginStatus.setText("DB error: " + ex.getMessage());
            loginStatus.setTextFill(Color.web(UITheme.C_DANGER));
        }
    }

    // ── Register pane ─────────────────────────────────────────────────────────
    private VBox buildRegisterPane() {
        regUser.setPromptText("Choose a username");
        regEmail.setPromptText("Email address");
        regPass.setPromptText("Password");
        regPass2.setPromptText("Confirm password");

        for (TextInputControl f : new TextInputControl[]{regUser, regEmail, regPass, regPass2}) {
            UITheme.styleField(f);
            f.setPrefWidth(300);
        }

        regStatus.setFont(Font.font("Segoe UI", 13));

        Button btnReg = new Button("Create Account");
        UITheme.styleSuccessBtn(btnReg);
        btnReg.setPrefWidth(300);
        btnReg.setOnAction(e -> handleRegister());

        VBox pane = new VBox(14,
                UITheme.title("Create Account"),
                UITheme.body("Join us and start booking!"),
                new VBox(5, UITheme.body("Username"), regUser),
                new VBox(5, UITheme.body("Email"), regEmail),
                new VBox(5, UITheme.body("Password"), regPass),
                new VBox(5, UITheme.body("Confirm Password"), regPass2),
                regStatus,
                btnReg
        );
        pane.setAlignment(Pos.CENTER_LEFT);
        pane.setPadding(new Insets(40));
        UITheme.styleRoot(pane);
        return pane;
    }

    private void handleRegister() {
        String u  = regUser.getText().trim();
        String e  = regEmail.getText().trim();
        String p  = regPass.getText();
        String p2 = regPass2.getText();

        if (u.isEmpty() || e.isEmpty() || p.isEmpty()) {
            setRegStatus("All fields are required.", UITheme.C_WARNING); return;
        }
        if (!p.equals(p2)) {
            setRegStatus("Passwords do not match.", UITheme.C_DANGER); return;
        }
        if (p.length() < 4) {
            setRegStatus("Password must be at least 4 characters.", UITheme.C_WARNING); return;
        }
        if (!e.contains("@")) {
            setRegStatus("Enter a valid email address.", UITheme.C_WARNING); return;
        }
        try {
            if (userDAO.usernameExists(u)) {
                setRegStatus("Username already taken. Choose another.", UITheme.C_DANGER); return;
            }
            if (userDAO.register(u, e, p)) {
                setRegStatus("Account created! You can now log in.", UITheme.C_SUCCESS);
                regUser.clear(); regEmail.clear(); regPass.clear(); regPass2.clear();
            } else {
                setRegStatus("Registration failed. Try again.", UITheme.C_DANGER);
            }
        } catch (SQLException ex) {
            setRegStatus("DB error: " + ex.getMessage(), UITheme.C_DANGER);
        }
    }

    private void setRegStatus(String msg, String color) {
        regStatus.setText(msg);
        regStatus.setTextFill(Color.web(color));
    }
}
