package org.example.doggofetch.tabs.product;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.ui.ProductTableView;
import org.example.doggofetch.ui.Ui;

/**
 * UpdateProductTab
 * @author katkoe 5apr26
 * Nov 2026 - rebuilt: select a product in the table, edit it in the form below, save.
 * (The old version was never shown, filled Quantity with the SKU and Location with the Name.)
 */
public class UpdateProductTab extends Tab {
    private static UpdateProductTab instance;

    private final ProductTableView tableView = new ProductTableView();
    private final TextField tfName = new TextField();
    private final TextField tfSku = new TextField();
    private final TextField tfQty = new TextField();
    private final TextField tfLocation = new TextField();
    private final ComboBox<Category> comboCategory = new ComboBox<>();
    private final ComboBox<Supplier> comboSupplier = new ComboBox<>();
    private final Text status = new Text("Select a product in the list to edit it.");

    private UpdateProductTab() {
        this.setText("Edit Product");

        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Text("Product name"), 0, 0);     form.add(tfName, 1, 0);
        form.add(new Text("SKU"), 0, 1);      form.add(tfSku, 1, 1);
        form.add(new Text("Quantity in stock"), 0, 2); form.add(tfQty, 1, 2);
        form.add(new Text("Shelf location"), 0, 3); form.add(tfLocation, 1, 3);
        form.add(new Text("Category"), 2, 0); form.add(comboCategory, 3, 0);
        form.add(new Text("Supplier"), 2, 1); form.add(comboSupplier, 3, 1);

        Button save = new Button("Save changes");
        save.getStyleClass().add("primary");
        form.add(save, 3, 3);
        form.add(status, 1, 4, 3, 1);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p != null) {
                tfName.setText(p.getName());
                tfSku.setText(String.valueOf(p.getSku()));
                tfQty.setText(String.valueOf(p.getQuantity()));
                tfLocation.setText(p.getLocation());
                Ui.selectById(comboCategory, p.getCategory());
                Ui.selectById(comboSupplier, p.getSupplier());
                status.setText("Editing " + p.getName() + ".");
            }
        });

        save.setOnAction(e -> {
            Product p = tableView.getSelectionModel().getSelectedItem();
            if (p == null) {
                status.setText("Select a product in the list first.");
                return;
            }
            Integer sku = Ui.parseInt(tfSku.getText());
            Integer qty = Ui.parseInt(tfQty.getText());
            if (Ui.blank(tfName.getText()) || Ui.blank(tfLocation.getText())) {
                status.setText("Enter a product name and a shelf location.");
                return;
            }
            if (sku == null || qty == null || qty < 0) {
                status.setText("SKU and quantity need to be whole numbers, and quantity can't be negative.");
                return;
            }
            if (comboCategory.getValue() == null || comboSupplier.getValue() == null) {
                status.setText("Choose a category and a supplier.");
                return;
            }
            Product sameSku = ProductTable.getInstance().findBySku(sku);
            if (sameSku != null && sameSku.getId() != p.getId()) {
                status.setText("SKU " + sku + " is already used by " + sameSku.getName()
                        + ". Each product needs its own SKU.");
                return;
            }
            int id = p.getId();
            p.setName(tfName.getText().trim());
            p.setSku(sku);
            p.setQuantity(qty);
            p.setLocation(tfLocation.getText().trim());
            p.setCategory(comboCategory.getValue().getId());
            p.setSupplier(comboSupplier.getValue().getId());
            if (!ProductTable.getInstance().updateProduct(p)) {
                status.setText("Couldn't save " + p.getName() + ". It may have been removed by someone else. Select Refresh and try again.");
                return;
            }
            refreshTable();
            ProductStatsTab.getInstance().generateChart();
            status.setText("Saved changes to " + p.getName() + ".");
        });

        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setBottom(form);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
        refreshTable();
    }

    /** Reloads the product list and the category/supplier choices. */
    public void refreshTable() {
        comboCategory.setItems(FXCollections.observableArrayList(CategoryTable.getInstance().getAllCategory()));
        comboSupplier.setItems(FXCollections.observableArrayList(SupplierTable.getInstance().getAllSuppliers()));
        tableView.reload();
        tfName.clear();
        tfSku.clear();
        tfQty.clear();
        tfLocation.clear();
        comboCategory.getSelectionModel().clearSelection();
        comboSupplier.getSelectionModel().clearSelection();
        status.setText("Select a product in the list to edit it.");
    }

    public static UpdateProductTab getInstance() {
        if (instance == null) {
            instance = new UpdateProductTab();
        }
        return instance;
    }
}
