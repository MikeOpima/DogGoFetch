package org.example.doggofetch.tabs.supplier;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Supplier;
import org.example.doggofetch.tables.SupplierTable;
import org.example.doggofetch.ui.SupplierForm;
import org.example.doggofetch.ui.SupplierTableView;

/**
 * UpdateSupplierTab - select a supplier in the table, edit it in the form, save.
 * Nov 2026
 */
public class UpdateSupplierTab extends Tab {
    private static UpdateSupplierTab instance;
    private final SupplierTableView tableView = new SupplierTableView();
    private final SupplierForm form = new SupplierForm();
    private final Text status = new Text("Select a supplier above to edit it.");

    private UpdateSupplierTab() {
        this.setText("Update Supplier");
        Button save = new Button(" Update Supplier ");

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> {
            if (s != null) {
                form.fill(s);
                status.setText("Editing supplier #" + s.getId());
            }
        });

        save.setOnAction(e -> {
            Supplier selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                status.setText("Select a supplier first.");
                return;
            }
            String problem = form.validate();
            if (problem != null) {
                status.setText(problem);
                return;
            }
            int id = selected.getId();
            SupplierTable.getInstance().updateSupplier(form.toSupplier(id));
            refreshTable();
            status.setText("Saved supplier #" + id + ".");
        });

        VBox bottom = new VBox(10, form, save, status);
        bottom.setPadding(new Insets(10));
        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setBottom(bottom);
        this.setContent(root);

        this.setOnSelectionChanged(e -> {
            if (isSelected()) refreshTable();
        });
    }

    public void refreshTable() {
        tableView.reload();
        form.clear();
        status.setText("Select a supplier above to edit it.");
    }

    public static UpdateSupplierTab getInstance() {
        if (instance == null) {
            instance = new UpdateSupplierTab();
        }
        return instance;
    }
}
