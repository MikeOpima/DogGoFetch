/**
 * Supplier Tab
 * Mike - April 9
 * Tab to display supplier info
 * Nov 2026 - table is now actually shown (setContent was missing), Email column added,
 * refreshes when opened
 */
package org.example.doggofetch.tabs.supplier;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import org.example.doggofetch.ui.SupplierTableView;

public class SupplierTab extends Tab {
    private static SupplierTab instance;
    private final SupplierTableView tableView = new SupplierTableView();

    private SupplierTab() {
        this.setText("View Suppliers");
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> refreshTable());
        HBox actions = new HBox(10, refresh);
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

    public static SupplierTab getInstance() {
        if (instance == null) {
            instance = new SupplierTab();
        }
        return instance;
    }
}
