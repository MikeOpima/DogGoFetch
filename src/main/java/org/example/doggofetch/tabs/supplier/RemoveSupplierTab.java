package org.example.doggofetch.tabs.supplier;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.ui.SupplierTableView;
import org.example.doggofetch.ui.Ui;

/**
 * Remove Supplier Tab
 * Nov 2026 - rebuilt: select a supplier and remove it. Suppliers that still have products
 * are blocked (the Product table has a foreign key to Supplier).
 */
public class RemoveSupplierTab extends Tab {
    private static RemoveSupplierTab instance;
    private final SupplierTableView tableView = new SupplierTableView();

    private RemoveSupplierTab() {
        this.setText("Remove Supplier");
        Text status = new Text("");
        Button refresh = new Button("Refresh");
        Button remove = new Button("Remove supplier");
        remove.getStyleClass().add("danger");

        refresh.setOnAction(e -> refreshTable());
        remove.setOnAction(e -> {
            Supplier selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                status.setText("Select a supplier in the list first.");
                return;
            }
            SupplierTable table = SupplierTable.getInstance();
            int products = table.getSupplierProductCount(selected.getId());
            if (products > 0) {
                status.setText("Can't remove " + selected.getName() + " yet: " + products
                        + (products == 1 ? " product still comes" : " products still come")
                        + " from them. Switch those products to another supplier in Products → Edit Product, then try again.");
                return;
            }
            if (!Ui.confirm("Remove " + selected.getName() + "?",
                    "This deletes " + selected.getName() + " and their contact details. This can't be undone.",
                    "Remove supplier", "Keep supplier")) {
                return;
            }
            if (table.deleteSupplier(selected.getId())) {
                status.setText("Removed " + selected.getName() + ".");
                refreshTable();
            } else {
                status.setText("Couldn't remove " + selected.getName() + ". Check your database connection and try again.");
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

    public static RemoveSupplierTab getInstance() {
        if (instance == null) {
            instance = new RemoveSupplierTab();
        }
        return instance;
    }
}
