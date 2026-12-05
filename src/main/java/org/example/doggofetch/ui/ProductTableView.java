package org.example.doggofetch.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.example.doggofetch.pojo.Category;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.CategoryTable;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Product list showing supplier and category names instead of ids, with optional search filter. */
public class ProductTableView extends TableView<Product> {
    private final Map<Integer, String> supplierNames = new HashMap<>();
    private final Map<Integer, String> categoryNames = new HashMap<>();
    private List<Product> allProducts = new ArrayList<>();
    private String filter = "";
    private final Label placeholder = new Label();

    public ProductTableView() {
        getColumns().add(Ui.col("ID", Product::getId));
        getColumns().add(Ui.col("Name", Product::getName));
        getColumns().add(Ui.col("SKU", Product::getSku));
        getColumns().add(Ui.col("Qty", Product::getQuantity));
        getColumns().add(Ui.col("Location", Product::getLocation));
        getColumns().add(Ui.col("Supplier", this::supplierName));
        getColumns().add(Ui.col("Category", this::categoryName));
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(placeholder);
        reload();
    }

    public String supplierName(Product p) {
        return supplierNames.getOrDefault(p.getSupplier(), "-");
    }

    public String categoryName(Product p) {
        return categoryNames.getOrDefault(p.getCategory(), "-");
    }

    /** Re-reads products, suppliers and categories from the database. */
    public void reload() {
        supplierNames.clear();
        for (Supplier s : SupplierTable.getInstance().getAllSuppliers()) supplierNames.put(s.getId(), s.getName());
        categoryNames.clear();
        for (Category c : CategoryTable.getInstance().getAllCategory()) categoryNames.put(c.getId(), c.getName());
        allProducts = ProductTable.getInstance().getAllProducts();
        applyFilter();
    }

    /** Shows only products whose name, SKU, location, supplier or category contains the text. */
    public void setFilter(String text) {
        filter = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        applyFilter();
    }

    private void applyFilter() {
        placeholder.setText(filter.isEmpty()
                ? "No products yet. Add your first one in the Add Product tab."
                : "No products match \u201c" + filter + "\u201d. Try a different search.");
        if (filter.isEmpty()) {
            getItems().setAll(allProducts);
            return;
        }
        List<Product> matches = new ArrayList<>();
        for (Product p : allProducts) {
            String haystack = (p.getName() + " " + p.getSku() + " " + p.getLocation() + " "
                    + supplierName(p) + " " + categoryName(p)).toLowerCase(Locale.ROOT);
            if (haystack.contains(filter)) matches.add(p);
        }
        getItems().setAll(matches);
    }
}
