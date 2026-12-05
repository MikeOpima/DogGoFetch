package org.example.doggofetch;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.doggofetch.database.Database;
import org.example.doggofetch.ui.AuthLayout;
import org.example.doggofetch.ui.Branding;

/**
 * HelloApplication
 * Checks for saved database settings, then shows the database setup screen or the sign-in screen.
 * Kat Koeller - Feb 2026
 * Nov 2026 - first-run flow rewritten (C10)
 * Dec 2026 - modern UI: animated warehouse background, bundled fonts, app icon, plain-language
 * connection errors, and connecting runs off the UI thread so the window never freezes.
 */
public class HelloApplication extends Application {

    private BorderPane root;

    @Override
    public void start(Stage stage) {
        Branding.loadFonts();
        root = new BorderPane();

        Scene scene = new Scene(root, 1100, 760);
        scene.getStylesheets().add(String.valueOf(this.getClass().getResource("css/main.css")));
        stage.setScene(scene);
        stage.setTitle(Branding.APP_NAME + " — Warehouse Manager");
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        Branding.applyIcons(stage);

        if (Database.configExists()) {
            // connect in the background; show the setup screen again if the saved details fail
            ProgressIndicator spinner = new ProgressIndicator();
            spinner.setMaxSize(36, 36);
            root.setCenter(AuthLayout.screen(AuthLayout.card(
                    "Opening your warehouse", "Connecting to your database…", spinner)));
            connectInBackground(null, null, null, null, null, error ->
                    root.setCenter(buildSetupScreen("We couldn't connect with your saved settings. " + error)));
        } else {
            root.setCenter(buildSetupScreen(null));
        }
        stage.show();
    }

    /** Database setup screen. {@code problem} is shown at the top when not null. */
    private javafx.scene.Node buildSetupScreen(String problem) {
        TextField nameTf = new TextField();
        nameTf.setPromptText("e.g. doggofetch");
        TextField userTf = new TextField();
        userTf.setPromptText("e.g. doggo");
        PasswordField passTf = new PasswordField();
        Button test = new Button("Test connection");
        test.getStyleClass().add("secondary");
        Button save = new Button("Save and continue");
        save.getStyleClass().add("primary");
        save.setDefaultButton(true);
        save.setMaxWidth(Double.MAX_VALUE);
        test.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(save, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(test, javafx.scene.layout.Priority.ALWAYS);

        Label status = new Label(problem == null ? "" : problem);
        status.getStyleClass().addAll("auth-status", problem == null ? "info" : "error");
        status.setWrapText(true);

        VBox setupCard = AuthLayout.card(
                "Connect your database",
                "DogGoFetch keeps products, suppliers and users in MySQL. Enter the details of your database to get started.",
                AuthLayout.fieldLabel("Database name"), nameTf,
                AuthLayout.fieldLabel("Username"), userTf,
                AuthLayout.fieldLabel("Password"), passTf,
                new HBox(10, test, save),
                status);

        test.setOnAction(e -> {
            if (!filledIn(nameTf, userTf, status)) return;
            setBusy(status, "Testing connection…", test, save);
            String name = nameTf.getText().trim(), user = userTf.getText().trim(), pass = passTf.getText();
            new Thread(() -> {
                String error = null;
                try {
                    Database.testConnection(name, user, pass);
                } catch (Exception ex) {
                    error = friendlyError(ex, name);
                }
                String result = error;
                Platform.runLater(() -> {
                    test.setDisable(false);
                    save.setDisable(false);
                    if (result == null) {
                        show(status, "info", "Connected. Select Save and continue to finish setup.");
                    } else {
                        show(status, "error", result);
                    }
                });
            }, "db-test").start();
        });

        save.setOnAction(e -> {
            if (!filledIn(nameTf, userTf, status)) return;
            setBusy(status, "Connecting and preparing your warehouse…", test, save);
            connectInBackground(nameTf.getText().trim(), userTf.getText().trim(), passTf.getText(),
                    test, save, error -> {
                        test.setDisable(false);
                        save.setDisable(false);
                        show(status, "error", error);
                    });
        });

        return AuthLayout.screen(setupCard);
    }

    /**
     * Saves (when details are given), connects, creates tables and seeds sample data on a
     * background thread, then shows the sign-in screen. {@code onError} runs on the UI thread.
     */
    private void connectInBackground(String name, String user, String pass, Button b1, Button b2,
                                     java.util.function.Consumer<String> onError) {
        new Thread(() -> {
            try {
                if (name != null) {
                    Database.testConnection(name, user, pass);
                    Database.saveConfig(name, user, pass);
                }
                Database.getInstance();
                boolean firstRun = ConfigAddSampleData.seedIfEmpty();
                Platform.runLater(() -> {
                    UserCheck login = UserCheck.getInstance();
                    if (firstRun) login.showFirstRunNotice();
                    root.setCenter(login);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                String message = friendlyError(ex, name);
                Platform.runLater(() -> onError.accept(message));
            }
        }, "db-connect").start();
    }

    private static boolean filledIn(TextField name, TextField user, Label status) {
        if (name.getText().isBlank() || user.getText().isBlank()) {
            show(status, "error", "Enter a database name and a username.");
            return false;
        }
        return true;
    }

    private static void setBusy(Label status, String message, Button... buttons) {
        for (Button b : buttons) b.setDisable(true);
        show(status, "info", message);
    }

    private static void show(Label status, String kind, String message) {
        status.getStyleClass().removeAll("info", "error");
        status.getStyleClass().add(kind);
        status.setText(message);
    }

    /** Turns JDBC errors into what happened + how to fix it. */
    static String friendlyError(Throwable e, String dbName) {
        String all = "";
        for (Throwable t = e; t != null; t = t.getCause()) all += " " + t.getMessage();
        String db = (dbName == null || dbName.isBlank()) ? "that database" : "“" + dbName + "”";
        if (all.contains("Communications link failure") || all.contains("Connection refused")) {
            return "MySQL isn't responding on this computer. Check that the MySQL service is running "
                    + "(Windows: Services → MySQL), then try again.";
        }
        if (all.contains("Access denied")) {
            return "The username or password wasn't accepted. Check them and try again.";
        }
        if (all.contains("Unknown database")) {
            return "There's no database called " + db + ". Check the name, or create it in MySQL first.";
        }
        if (all.contains("Public Key Retrieval")) {
            return "MySQL refused the secure sign-in handshake. Ask for help enabling public key retrieval.";
        }
        if (all.contains("Could not read")) {
            return "Your saved settings file couldn't be read. Enter your database details again.";
        }
        return "Something went wrong while connecting: " + e.getMessage();
    }
}
