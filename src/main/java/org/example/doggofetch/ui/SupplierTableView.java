package org.example.doggofetch.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.example.doggofetch.pojo.Product;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.ProductTable;
import org.example.doggofetch.tables.SupplierTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Supplier list used by the view, update and remove supplier tabs. */
public class SupplierTableView extends TableView<Supplier> {
    /** supplier id -> names of the products that come from them */
    private final Map<Integer, List<String>> productsBySupplier = new HashMap<>();

    public SupplierTableView() {
        getColumns().add(Ui.col("ID", Supplier::getId));
        getColumns().add(Ui.col("Name", Supplier::getName));
        getColumns().add(Ui.col("Address", Supplier::getAddress));
        getColumns().add(Ui.col("City", Supplier::getCity));
        getColumns().add(Ui.col("Prov/State", Supplier::getProvince));
        getColumns().add(Ui.col("Postal Code", Supplier::getPostalcode));
        getColumns().add(Ui.col("Phone", Supplier::getPhone));
        getColumns().add(Ui.col("Email", Supplier::getEmail));
        getColumns().add(Ui.col("Products", s -> {
            List<String> names = productsBySupplier.getOrDefault(s.getId(), List.of());
            return names.isEmpty() ? "None yet" : names.size() + ": " + String.join(", ", names);
        }));
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new Label("No suppliers yet. Add your first one in the Add Supplier tab."));
        reload();
    }

    public void reload() {
        productsBySupplier.clear();
        for (Product p : ProductTable.getInstance().getAllProducts()) {
            productsBySupplier.computeIfAbsent(p.getSupplier(), k -> new ArrayList<>()).add(p.getName());
        }
        getItems().setAll(SupplierTable.getInstance().getAllSuppliers());
    }
}
