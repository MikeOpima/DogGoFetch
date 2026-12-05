package org.example.doggofetch.tabs.product;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.ui.ProductTableView;
import org.example.doggofetch.ui.Ui;

/**
 * RemoveProductTab
 * Nov 2026 - rebuilt: pick a product from the table and remove it after confirming.
 */
public class RemoveProductTab extends Tab {
    private static RemoveProductTab instance;
    private final ProductTableView tableView = new ProductTableView();

    private RemoveProductTab() {
        this.setText("Remove Product");

        Text status = new Text("");
        Button refresh = new Button("Refresh");
        Button remove = new Button("Remove product");
        remove.getStyleClass().add("danger");

        refresh.setOnAction(e -> refreshTable());
        remove.setOnAction(e -> {
            Product selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                status.setText("Select a product in the list first.");
                return;
            }
            if (!Ui.confirm("Remove " + selected.getName() + "?",
                    "This deletes " + selected.getName() + " (SKU " + selected.getSku() + ", "
                            + selected.getQuantity() + " in stock) from inventory. This can't be undone.",
                    "Remove product", "Keep product")) {
                return;
            }
            if (ProductTable.getInstance().deleteProduct(selected.getId())) {
                status.setText("Removed " + selected.getName() + ".");
                refreshTable();
                ProductStatsTab.getInstance().generateChart();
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

        // reload whenever the tab is opened so new products show up
        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
    }

    public void refreshTable() {
        tableView.reload();
    }

    public static RemoveProductTab getInstance() {
        if (instance == null) {
            instance = new RemoveProductTab();
        }
        return instance;
    }
}
