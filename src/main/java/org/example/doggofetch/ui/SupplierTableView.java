package org.example.doggofetch.ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.SupplierTable;

/** Supplier list used by the view, update and remove supplier tabs. */
public class SupplierTableView extends TableView<Supplier> {
    public SupplierTableView() {
        getColumns().add(Ui.col("ID", Supplier::getId));
        getColumns().add(Ui.col("Name", Supplier::getName));
        getColumns().add(Ui.col("Address", Supplier::getAddress));
        getColumns().add(Ui.col("City", Supplier::getCity));
        getColumns().add(Ui.col("Prov/State", Supplier::getProvince));
        getColumns().add(Ui.col("Postal Code", Supplier::getPostalcode));
        getColumns().add(Ui.col("Phone", Supplier::getPhone));
        getColumns().add(Ui.col("Email", Supplier::getEmail));
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new Label("No suppliers yet. Add your first one in the Add Supplier tab."));
        reload();
    }

    public void reload() {
        getItems().setAll(SupplierTable.getInstance().getAllSuppliers());
    }
}
