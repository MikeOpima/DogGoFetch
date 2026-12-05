package org.example.doggofetch.tabs.user;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.example.doggofetch.UserCheck;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;
import org.example.doggofetch.ui.Ui;
import org.example.doggofetch.ui.UserTableView;

/**
 * UpdateUserTab
 * @author Hania Charikhi - April 13, 2026
 * Nov 2026 - now a real Tab (was a GridPane that was never shown); first name no longer
 * overwrote the username; password left blank keeps the current one.
 */
public class UpdateUserTab extends Tab {
    private static UpdateUserTab instance;

    private final UserTableView tableView = new UserTableView();
    private final TextField tfUserName = new TextField();
    private final TextField tfFirst = new TextField();
    private final TextField tfLast = new TextField();
    private final PasswordField tfPass = new PasswordField();
    private final ComboBox<String> comboRole = new ComboBox<>(FXCollections.observableArrayList("Staff", "Admin"));
    private final Text status = new Text("Select a user in the list to edit their details.");

    private UpdateUserTab() {
        this.setText("All Users");
        tfPass.setPromptText("Leave blank to keep current");

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Text("Username"), 0, 0);     form.add(tfUserName, 1, 0);
        form.add(new Text("First name"), 0, 1);   form.add(tfFirst, 1, 1);
        form.add(new Text("Last name"), 0, 2);    form.add(tfLast, 1, 2);
        form.add(new Text("New password"), 2, 0); form.add(tfPass, 3, 0);
        form.add(new Text("Role"), 2, 1);         form.add(comboRole, 3, 1);
        Button save = new Button("Save changes");
        save.getStyleClass().add("primary");
        form.add(save, 3, 2);
        form.add(status, 1, 3, 3, 1);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, u) -> {
            if (u != null) {
                tfUserName.setText(u.getUserName());
                tfFirst.setText(u.getFirstName());
                tfLast.setText(u.getLastName());
                tfPass.clear();
                comboRole.setValue(u.getUserRole());
                status.setText("Editing " + u.getUserName() + ".");
            }
        });

        save.setOnAction(e -> {
            User u = tableView.getSelectionModel().getSelectedItem();
            if (u == null) {
                status.setText("Select a user in the list first.");
                return;
            }
            String userName = tfUserName.getText().trim();
            if (userName.isEmpty() || Ui.blank(tfFirst.getText()) || Ui.blank(tfLast.getText())
                    || comboRole.getValue() == null) {
                status.setText("Enter a username, first name, last name and role.");
                return;
            }
            UserTable table = UserTable.getInstance();
            User existing = table.getUserByUserName(userName);
            if (existing != null && existing.getId() != u.getId()) {
                status.setText("The username \u201c" + userName + "\u201d is already taken. Try another.");
                return;
            }
            boolean demoting = u.isAdmin() && !"Admin".equalsIgnoreCase(comboRole.getValue());
            User me = UserCheck.getCurrentUser();
            if (demoting && me != null && me.getId() == u.getId()) {
                status.setText("You can't remove your own Admin role. Ask another Admin to change it.");
                return;
            }
            if (demoting && table.countAdmins() <= 1) {
                status.setText(u.getUserName() + " is the only Admin, so their role can't change. Make someone else an Admin first.");
                return;
            }
            int id = u.getId();
            u.setUserName(userName);
            u.setFirstName(tfFirst.getText().trim());
            u.setLastName(tfLast.getText().trim());
            u.setUserRole(comboRole.getValue());
            if (!tfPass.getText().isEmpty()) {
                u.setPassword(tfPass.getText()); // UserTable hashes it
            }
            table.updateUser(u);
            refreshTable();
            status.setText("Saved changes to " + userName + ".");
        });

        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setBottom(form);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
    }

    public void refreshTable() {
        tableView.reload();
        tfUserName.clear();
        tfFirst.clear();
        tfLast.clear();
        tfPass.clear();
        comboRole.getSelectionModel().clearSelection();
        status.setText("Select a user in the list to edit their details.");
    }

    public static UpdateUserTab getInstance() {
        if (instance == null) {
            instance = new UpdateUserTab();
        }
        return instance;
    }
}
