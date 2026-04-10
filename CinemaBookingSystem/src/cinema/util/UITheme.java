package cinema.util;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

/**
 * Centralised look-and-feel helpers (no external CSS).
 * All styling is applied programmatically via JavaFX API.
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public final class UITheme {

    // ── Brand colours ────────────────────────────────────────────────────────
    public static final String C_PRIMARY     = "#1A1A2E";   // dark navy
    public static final String C_SECONDARY   = "#16213E";   // medium navy
    public static final String C_ACCENT      = "#E94560";   // red accent
    public static final String C_ACCENT2     = "#0F3460";   // blue accent
    public static final String C_TEXT        = "#EAEAEA";   // off-white
    public static final String C_MUTED       = "#A0A0B0";   // grey text
    public static final String C_SUCCESS     = "#27AE60";   // green
    public static final String C_WARNING     = "#F39C12";   // amber
    public static final String C_DANGER      = "#E74C3C";   // red

    // Seat colours
    public static final String SEAT_AVAIL    = "#27AE60";
    public static final String SEAT_BOOKED   = "#E74C3C";
    public static final String SEAT_SELECTED = "#3498DB";
    public static final String SEAT_RESERVED = "#F39C12";

    private UITheme() {}

    // ── Root pane ────────────────────────────────────────────────────────────
    public static void styleRoot(Region r) {
        r.setStyle("-fx-background-color:" + C_PRIMARY + ";");
    }

    public static void stylePanelCard(Region r) {
        r.setStyle("-fx-background-color:" + C_SECONDARY + ";"
                + "-fx-background-radius:12;"
                + "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.5),12,0,0,4);");
    }

    // ── Labels ───────────────────────────────────────────────────────────────
    public static Label title(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        l.setTextFill(Color.web(C_TEXT));
        return l;
    }

    public static Label heading(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 16));
        l.setTextFill(Color.web(C_TEXT));
        return l;
    }

    public static Label body(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", 13));
        l.setTextFill(Color.web(C_MUTED));
        return l;
    }

    public static Label accent(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        l.setTextFill(Color.web(C_ACCENT));
        return l;
    }

    // ── Text fields ──────────────────────────────────────────────────────────
    private static final String FIELD_BASE =
            "-fx-background-color:#0F3460;"
            + "-fx-text-fill:#EAEAEA;"
            + "-fx-prompt-text-fill:#7070A0;"
            + "-fx-background-radius:6;"
            + "-fx-border-color:#E94560;"
            + "-fx-border-radius:6;"
            + "-fx-border-width:1;"
            + "-fx-padding:8 10;";

    public static void styleField(TextInputControl f) {
        f.setStyle(FIELD_BASE);
        f.setFont(Font.font("Segoe UI", 13));
    }

    // ── Buttons ──────────────────────────────────────────────────────────────
    public static void stylePrimaryBtn(Button b) {
        String base = "-fx-background-color:" + C_ACCENT + ";"
                + "-fx-text-fill:#FFFFFF;"
                + "-fx-font-size:13;"
                + "-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-cursor:hand;"
                + "-fx-padding:9 22;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base + "-fx-background-color:#c73652;"));
        b.setOnMouseExited(e  -> b.setStyle(base));
    }

    public static void styleSecondaryBtn(Button b) {
        String base = "-fx-background-color:" + C_ACCENT2 + ";"
                + "-fx-text-fill:#FFFFFF;"
                + "-fx-font-size:13;"
                + "-fx-background-radius:8;"
                + "-fx-cursor:hand;"
                + "-fx-padding:9 22;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base + "-fx-background-color:#0a2a50;"));
        b.setOnMouseExited(e  -> b.setStyle(base));
    }

    public static void styleDangerBtn(Button b) {
        String base = "-fx-background-color:" + C_DANGER + ";"
                + "-fx-text-fill:#FFFFFF;"
                + "-fx-font-size:13;"
                + "-fx-background-radius:8;"
                + "-fx-cursor:hand;"
                + "-fx-padding:9 22;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base + "-fx-background-color:#c0392b;"));
        b.setOnMouseExited(e  -> b.setStyle(base));
    }

    public static void styleSuccessBtn(Button b) {
        String base = "-fx-background-color:" + C_SUCCESS + ";"
                + "-fx-text-fill:#FFFFFF;"
                + "-fx-font-size:13;"
                + "-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-cursor:hand;"
                + "-fx-padding:9 22;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base + "-fx-background-color:#219a52;"));
        b.setOnMouseExited(e  -> b.setStyle(base));
    }

    // ── ComboBox ─────────────────────────────────────────────────────────────
    public static void styleCombo(ComboBox<?> cb) {
        cb.setStyle("-fx-background-color:#0F3460;"
                + "-fx-text-fill:#EAEAEA;"
                + "-fx-border-color:#E94560;"
                + "-fx-border-radius:6;"
                + "-fx-background-radius:6;");
    }

    // ── Tables ───────────────────────────────────────────────────────────────
    public static void styleTable(TableView<?> tv) {
        tv.setStyle("-fx-background-color:#0F3460;"
                + "-fx-text-fill:#EAEAEA;"
                + "-fx-border-color:#1A1A2E;"
                + "-fx-table-cell-border-color:#1A1A2E;");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    // ── Separator ────────────────────────────────────────────────────────────
    public static Region hSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Insets pad(double all) { return new Insets(all); }
    public static Insets pad(double v, double h) { return new Insets(v, h, v, h); }

    // ── Alert helpers ─────────────────────────────────────────────────────────
    public static void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void error(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirm(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setTitle(title);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
