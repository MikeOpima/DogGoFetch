package org.example.doggofetch.tabs.supplier;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.ui.SupplierForm;

/**
 * AddSupplierTab
 * Nov 2026
 */
public class AddSupplierTab extends Tab {
    private static AddSupplierTab instance;

    private AddSupplierTab() {
        this.setText("Add Supplier");
        SupplierForm form = new SupplierForm();
        Button add = new Button(" Add New Supplier ");
        Text status = new Text("");

        add.setOnAction(e -> {
            String problem = form.validate();
            if (problem != null) {
                status.setText(problem);
                return;
            }
            SupplierTable.getInstance().createSupplier(form.toSupplier(0));
            form.clear();
            status.setText("Supplier Added Successfully");
        });

        VBox root = new VBox(10, form, add, status);
        root.setPadding(new Insets(10));
        this.setContent(root);
    }

    public static AddSupplierTab getInstance() {
        if (instance == null) {
            instance = new AddSupplierTab();
        }
        return instance;
    }
}
