package org.example.doggofetch;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;
import org.example.doggofetch.ui.AuthLayout;

/**
 * UserCheck - sign-in screen
 * @author katkoe
 * @version v3.0
 * Nov 2026 - real credential check (C2); signOut() returns here instead of closing the app.
 * Dec 2026 - redesigned over the animated warehouse background; sign-in runs off the UI thread.
 */
public class UserCheck extends BorderPane {
    private static UserCheck instance;
    private static User currentUser;

    private final StackPane loginScreen;
    private final TextField userTf = new TextField();
    private final PasswordField passTf = new PasswordField();
    private final Button signIn = new Button("Sign in");
    private final Label status = new Label("");

    private UserCheck() {
        userTf.setPromptText("Your username");
        passTf.setPromptText("Your password");
        signIn.getStyleClass().add("primary");
        signIn.setDefaultButton(true); // Enter submits
        signIn.setMaxWidth(Double.MAX_VALUE);
        status.getStyleClass().add("auth-status");
        status.setWrapText(true);

        signIn.setOnAction(e -> attemptSignIn());

        loginScreen = AuthLayout.screen(AuthLayout.card(
                "Welcome back",
                "Sign in to manage stock, suppliers and your team.",
                AuthLayout.fieldLabel("Username"), userTf,
                AuthLayout.fieldLabel("Password"), passTf,
                signIn,
                status));
        showLogin();
    }

    private void attemptSignIn() {
        String user = userTf.getText().trim();
        String pass = passTf.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            setStatus("error", "Enter your username and password.");
            return;
        }
        signIn.setDisable(true);
        setStatus("info", "Signing in…");
        new Thread(() -> {
            User found = null;
            String failure = null;
            try {
                found = UserTable.getInstance().authenticate(user, pass);
            } catch (Exception ex) {
                ex.printStackTrace();
                failure = "We couldn't reach the database. Check that MySQL is running, then try again.";
            }
            User result = found;
            String error = failure;
            Platform.runLater(() -> {
                signIn.setDisable(false);
                passTf.clear();
                if (result != null) {
                    currentUser = result;
                    setStatus("info", "");
                    IndexPane main = IndexPane.getInstance();
                    main.onLogin(result);
                    this.setCenter(main);
                } else {
                    setStatus("error", error != null ? error
                            : "That username and password don't match. Check them and try again.");
                    passTf.requestFocus();
                }
            });
        }, "sign-in").start();
    }

    private void setStatus(String kind, String message) {
        status.getStyleClass().removeAll("info", "error", "success");
        status.getStyleClass().add(kind);
        status.setText(message);
    }

    private void showLogin() {
        passTf.clear();
        this.setCenter(loginScreen);
        Platform.runLater(userTf::requestFocus);
    }

    /** Shown once, right after setup created the sample data and the default admin account. */
    public void showFirstRunNotice() {
        setStatus("success", "Setup complete. Sign in with the starter admin account (admin1 / can123), "
                + "then change its password under Users → All Users.");
    }

    /** Forget the signed-in user and go back to the sign-in screen. */
    public static void signOut() {
        currentUser = null;
        if (instance != null) {
            instance.setStatus("info", "You've signed out.");
            instance.userTf.clear();
            instance.showLogin();
        }
    }

    public static boolean isUserLoggedIn() {
        return currentUser != null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static UserCheck getInstance() {
        if (instance == null) {
            instance = new UserCheck();
        }
        return instance;
    }
}
