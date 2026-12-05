/**
 * RemoveUserTab
 * @author hania - 13apr26
 * Nov 2026 - rebuilt: select a user and remove them. You can't remove the account you're
 * signed in with; users referenced by orders can't be removed.
 */
package org.example.doggofetch.tabs.user;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.example.doggofetch.UserCheck;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tables.UserTable;
import org.example.doggofetch.ui.Ui;
import org.example.doggofetch.ui.UserTableView;

public class RemoveUserTab extends Tab {
    private static RemoveUserTab instance;
    private final UserTableView tableView = new UserTableView();

    private RemoveUserTab() {
        this.setText("Remove User");
        Text status = new Text("");
        Button refresh = new Button("Refresh");
        Button remove = new Button("Remove user");
        remove.getStyleClass().add("danger");

        refresh.setOnAction(e -> refreshTable());
        remove.setOnAction(e -> {
            User selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                status.setText("Select a user in the list first.");
                return;
            }
            User me = UserCheck.getCurrentUser();
            if (me != null && me.getId() == selected.getId()) {
                status.setText("You can't remove your own account while you're signed in.");
                return;
            }
            if (selected.isAdmin() && UserTable.getInstance().countAdmins() <= 1) {
                status.setText(selected.getUserName() + " is the only Admin, so they can't be removed. Make someone else an Admin first.");
                return;
            }
            if (!Ui.confirm("Remove " + selected.getUserName() + "?",
                    selected.getUserName() + " won't be able to sign in any more. This can't be undone.",
                    "Remove user", "Keep user")) {
                return;
            }
            if (UserTable.getInstance().deleteUser(selected.getId())) {
                status.setText("Removed " + selected.getUserName() + ".");
                refreshTable();
            } else {
                status.setText("Couldn't remove " + selected.getUserName() + ". They may still have orders on record.");
            }
        });

        HBox actions = new HBox(10, refresh, remove, status);
        actions.setPadding(new Insets(10));
        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setBottom(actions);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
    }

    public void refreshTable() {
        tableView.reload();
    }

    public static RemoveUserTab getInstance() {
        if (instance == null) {
            instance = new RemoveUserTab();
        }
        return instance;
    }
}
