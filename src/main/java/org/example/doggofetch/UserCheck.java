package org.example.doggofetch;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;

/**
 * User Check class - login pane
 * @author katkoe
 * @version v2.1
 * Nov 2026 - real credential check against the User table (C2); signOut() returns here
 * instead of closing the app.
 */
public class UserCheck extends BorderPane {
    private static UserCheck instance;
    private static User currentUser;

    private final BorderPane loginPane = new BorderPane();
    private final TextField userUserTf = new TextField();
    private final PasswordField userPassTf = new PasswordField();
    private final Text userMessage = new Text("");

    private UserCheck() {
        VBox userVb = new VBox(6);
        Text userInstructions = new Text("Please Sign-in \n \n");
        Button userBtn = new Button(" Log In ");
        userBtn.setDefaultButton(true); // Enter key submits

        userVb.getChildren().addAll(
                userInstructions, new Text("Username: "), userUserTf,
                new Text("Password: "), userPassTf, userBtn, userMessage);

        userBtn.setOnAction(e -> {
            try {
                User user = UserTable.getInstance().authenticate(userUserTf.getText(), userPassTf.getText());
                userPassTf.clear();
                if (user != null) {
                    currentUser = user;
                    userMessage.setText("");
                    IndexPane main = IndexPane.getInstance();
                    main.onLogin(user);
                    this.setCenter(main);
                } else {
                    currentUser = null;
                    userMessage.setText("Login failed. Please check your username and password.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                userMessage.setText("Log-in error: " + ex.getMessage());
            }
        });

        loginPane.setCenter(userVb);
        showLogin();
    }

    private void showLogin() {
        userPassTf.clear();
        this.setCenter(loginPane);
        userUserTf.requestFocus();
    }

    /** Forget the signed-in user and go back to the login form. */
    public static void signOut() {
        currentUser = null;
        if (instance != null) {
            instance.userMessage.setText("You have been signed out.");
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
