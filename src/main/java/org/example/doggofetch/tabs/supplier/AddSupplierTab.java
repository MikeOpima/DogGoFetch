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
        Button add = new Button("Add supplier");
        add.getStyleClass().add("primary");
        Text status = new Text("");

        add.setOnAction(e -> {
            String problem = form.validate();
            if (problem != null) {
                status.setText(problem);
                return;
            }
            org.example.doggofetch.pojo.Supplier s = form.toSupplier(0);
            SupplierTable.getInstance().createSupplier(s);
            form.clear();
            status.setText("Added " + s.getName() + " to your suppliers.");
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
