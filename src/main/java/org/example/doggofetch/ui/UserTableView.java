package org.example.doggofetch.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;

/** User list (password column deliberately not shown). */
public class UserTableView extends TableView<User> {
    public UserTableView() {
        getColumns().add(Ui.col("ID", User::getId));
        getColumns().add(Ui.col("Username", User::getUserName));
        getColumns().add(Ui.col("First Name", User::getFirstName));
        getColumns().add(Ui.col("Last Name", User::getLastName));
        getColumns().add(Ui.col("Role", User::getUserRole));
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new Label("No users yet. Add one in the Add User tab."));
        reload();
    }

    public void reload() {
        getItems().setAll(UserTable.getInstance().getAllUsers());
    }
}
