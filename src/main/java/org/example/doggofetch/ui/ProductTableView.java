package org.example.doggofetch.ui;

import javafx.scene.control.TableView;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;

import java.util.HashMap;
import java.util.Map;

/** Product list showing supplier and category names instead of ids. */
public class ProductTableView extends TableView<Product> {
    private final Map<Integer, String> supplierNames = new HashMap<>();
    private final Map<Integer, String> categoryNames = new HashMap<>();

    public ProductTableView() {
        getColumns().add(Ui.col("ID", Product::getId));
        getColumns().add(Ui.col("Name", Product::getName));
        getColumns().add(Ui.col("SKU", Product::getSku));
        getColumns().add(Ui.col("Qty", Product::getQuantity));
        getColumns().add(Ui.col("Location", Product::getLocation));
        getColumns().add(Ui.col("Supplier", p -> supplierNames.getOrDefault(p.getSupplier(), "-")));
        getColumns().add(Ui.col("Category", p -> categoryNames.getOrDefault(p.getCategory(), "-")));
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new javafx.scene.control.Label("No products yet"));
        reload();
    }

    public void reload() {
        supplierNames.clear();
        for (Supplier s : SupplierTable.getInstance().getAllSuppliers()) supplierNames.put(s.getId(), s.getName());
        categoryNames.clear();
        for (Category c : CategoryTable.getInstance().getAllCategory()) categoryNames.put(c.getId(), c.getName());
        getItems().setAll(ProductTable.getInstance().getAllProducts());
    }
}
