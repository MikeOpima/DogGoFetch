package org.example.doggofetch.tabs.product;

import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.ui.Ui;

/**
 * AddProductTab
 * @author katkoe
 * @date 29mar26
 * add in products tab feature
 * @version 1.0
 */

public class AddProductTab extends Tab {
    private static AddProductTab instance;

    public AddProductTab(){
        this.setText("Add Product");

        Text welcome = new Text("Welcome to add items");
        Text confirmMessage = new Text("Product Added Successfully");

        GridPane root = new GridPane();
        root.setHgap(10);
        root.setVgap(10);

        //get table instances
        ProductTable productTable = ProductTable.getInstance();
        CategoryTable categoryTable = CategoryTable.getInstance();
        SupplierTable supplierTable = SupplierTable.getInstance();

        // product name
        Text name = new Text("Product name");
        TextField tfName = new TextField();
        root.add(name,0,0);
        root.add(tfName,1,0);

        // product sku
        Text sku = new Text("SKU");
        TextField tfSku = new TextField();
        root.add(sku,0,1);
        root.add(tfSku,1,1);

        // product Qty
        Text qty = new Text("Quantity in stock");
        TextField tfQty = new TextField();
        root.add(qty,0,2);
        root.add(tfQty,1,2);

        // product location
        Text location = new Text("Shelf location");
        TextField tfLocation = new TextField();
        root.add(location,0,3);
        root.add(tfLocation,1,3);

        Text category = new Text("Category");
        ComboBox<Category> comboCategory = new ComboBox<>();
        comboCategory.setItems(FXCollections.observableList(categoryTable.getAllCategory()));
        comboCategory.getSelectionModel().select(0);
        root.add(category, 0,4);
        root.add(comboCategory, 1, 4);

        Text supplier = new Text("Supplier");
        ComboBox<Supplier> comboSupplier = new ComboBox<>();
        comboSupplier.setItems(FXCollections.observableList(supplierTable.getAllSuppliers()));
        comboSupplier.getSelectionModel().select(0);
        root.add(supplier, 0,5);
        root.add(comboSupplier, 1, 5);

        Button submitButton = new Button("Add product");
        submitButton.getStyleClass().add("primary");
        tfLocation.setPromptText("e.g. Aisle 3 - Shelf B");
        submitButton.setOnAction(e -> {
            Integer skuValue = Ui.parseInt(tfSku.getText());
            Integer qtyValue = Ui.parseInt(tfQty.getText());
            Supplier supplierChoice = comboSupplier.getSelectionModel().getSelectedItem();
            Category categoryChoice = comboCategory.getSelectionModel().getSelectedItem();
            if (Ui.blank(tfName.getText()) || Ui.blank(tfLocation.getText())) {
                confirmMessage.setText("Enter a product name and a shelf location.");
                return;
            }
            if (skuValue == null || qtyValue == null || qtyValue < 0) {
                confirmMessage.setText("SKU and quantity need to be whole numbers, like 1004 and 25.");
                return;
            }
            if (supplierChoice == null || categoryChoice == null) {
                confirmMessage.setText("Choose a category and a supplier.");
                return;
            }
            Product existing = productTable.findBySku(skuValue);
            if (existing != null) {
                confirmMessage.setText("SKU " + skuValue + " is already used by " + existing.getName()
                        + ". Each product needs its own SKU.");
                return;
            }
            // constructor order is (..., supplierId, categoryId)
            Product product = new Product(0, tfName.getText().trim(), skuValue, qtyValue, tfLocation.getText().trim(),
                    supplierChoice.getId(), categoryChoice.getId());
            if (!productTable.createProduct(product)) {
                confirmMessage.setText("Couldn't add the product. Check your database connection and try again.");
                return;
            }
            tfName.clear();
            tfSku.clear();
            tfQty.clear();
            tfLocation.clear();
            confirmMessage.setText("Added " + product.getName() + " to inventory.");
            ProductStatsTab.getInstance().generateChart();
        });

        root.add(submitButton, 1, 6);
        // added once here instead of on every click - a 2nd add crashed the form (C7)
        confirmMessage.setText("");
        root.add(confirmMessage, 1, 7);

        // reload the dropdowns when the tab is opened so new categories/suppliers appear
        this.setOnSelectionChanged(ev -> {
            if (isSelected()) {
                comboCategory.setItems(FXCollections.observableList(categoryTable.getAllCategory()));
                comboSupplier.setItems(FXCollections.observableList(supplierTable.getAllSuppliers()));
                comboCategory.getSelectionModel().select(0);
                comboSupplier.getSelectionModel().select(0);
            }
        });

        this.setContent(root);

    } // end AddProductTab form

    public static AddProductTab getInstance(){
        if(instance == null){
            instance = new AddProductTab();
        }
        return instance;
    } // end create instance call


} // end addItemTab class
