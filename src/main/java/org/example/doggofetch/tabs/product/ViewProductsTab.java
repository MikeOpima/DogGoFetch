package org.example.doggofetch.tabs.product;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.ui.ProductTableView;

/**
 * ViewProductsTab - read-only product list with search and stock totals.
 * Dec 2026
 */
public class ViewProductsTab extends Tab {
    private static ViewProductsTab instance;

    private final ProductTableView tableView = new ProductTableView();
    private final TextField search = new TextField();
    private final Text summary = new Text("");

    private ViewProductsTab() {
        this.setText("All Products");

        search.setPromptText("Search by name, SKU, location, supplier or category");
        search.setPrefWidth(380);
        search.textProperty().addListener((obs, old, text) -> {
            tableView.setFilter(text);
            updateSummary();
        });
        Button clear = new Button("Clear");
        clear.setOnAction(e -> search.clear());
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> refreshTable());

        HBox top = new HBox(10, search, clear, refresh);
        top.setPadding(new Insets(10));
        HBox bottom = new HBox(summary);
        bottom.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(tableView);
        root.setBottom(bottom);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
        updateSummary();
    }

    private void updateSummary() {
        int units = 0;
        int low = 0;
        for (Product p : tableView.getItems()) {
            units += p.getQuantity();
            if (p.getQuantity() < ProductStatsTab.LOW_STOCK) low++;
        }
        int shown = tableView.getItems().size();
        summary.setText(shown + (shown == 1 ? " product" : " products") + "  ·  " + units + " units in stock  ·  "
                + (low == 0 ? "nothing running low" : low + " running low (under " + ProductStatsTab.LOW_STOCK + " units)"));
    }

    public void refreshTable() {
        tableView.reload();
        updateSummary();
    }

    public static ViewProductsTab getInstance() {
        if (instance == null) {
            instance = new ViewProductsTab();
        }
        return instance;
    }
}
