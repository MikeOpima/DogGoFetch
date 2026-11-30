package org.example.doggofetch.tabs.user;

import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;

/**
 * AddUserTab
 * @author hania
 * @date 13apr26
 * Nov 2026 - read the text fields instead of the labels, added name/role fields,
 * no longer parses the password as a number, confirmation added once (C7)
 */
public class AddUserTab extends Tab {
    private static AddUserTab instance;

    public AddUserTab() {
        this.setText("Add User");

        GridPane root = new GridPane();
        root.setHgap(10);
        root.setVgap(10);

        UserTable userTable = UserTable.getInstance();

        TextField tfUserName = new TextField();
        TextField tfFirst = new TextField();
        TextField tfLast = new TextField();
        PasswordField tfPass = new PasswordField();
        ComboBox<String> comboRole = new ComboBox<>(FXCollections.observableArrayList("Staff", "Admin"));
        comboRole.getSelectionModel().select(0);

        root.add(new Text("Username: "), 0, 0);   root.add(tfUserName, 1, 0);
        root.add(new Text("First name: "), 0, 1); root.add(tfFirst, 1, 1);
        root.add(new Text("Last name: "), 0, 2);  root.add(tfLast, 1, 2);
        root.add(new Text("Password: "), 0, 3);   root.add(tfPass, 1, 3);
        root.add(new Text("Role: "), 0, 4);       root.add(comboRole, 1, 4);

        Button submitButton = new Button(" Add New User ");
        Text message = new Text("");
        root.add(submitButton, 1, 6);
        root.add(message, 1, 7);

        submitButton.setOnAction(e -> {
            String userName = tfUserName.getText().trim();
            if (userName.isEmpty() || tfFirst.getText().isBlank() || tfLast.getText().isBlank()
                    || tfPass.getText().isEmpty()) {
                message.setText("All fields are required.");
                return;
            }
            if (userTable.getUserByUserName(userName) != null) {
                message.setText("That username is already taken.");
                return;
            }
            try {
                userTable.createUser(new User(0, userName, tfFirst.getText().trim(), tfLast.getText().trim(),
                        tfPass.getText(), comboRole.getValue()));
                tfUserName.clear();
                tfFirst.clear();
                tfLast.clear();
                tfPass.clear();
                message.setText("User Added Successfully");
            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText("Could not add user: " + ex.getMessage());
            }
        });

        this.setContent(root);
    }

    public static AddUserTab getInstance() {
        if (instance == null) {
            instance = new AddUserTab();
        }
        return instance;
    }
}
