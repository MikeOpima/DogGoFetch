package org.example.doggofetch.ui;

import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.example.doggofetch.pojo.Supplier;

/** Supplier fields shared by Add Supplier and Update Supplier. */
public class SupplierForm extends GridPane {
    private final TextField name = new TextField();
    private final TextField address = new TextField();
    private final TextField city = new TextField();
    private final TextField province = new TextField();
    private final TextField postal = new TextField();
    private final TextField phone = new TextField();
    private final TextField email = new TextField();

    public SupplierForm() {
        setHgap(10);
        setVgap(10);
        province.setPromptText("e.g. ON");
        email.setPromptText("e.g. orders@supplier.com");
        String[] labels = {"Company name", "Street address", "City", "Province / state", "Postal / ZIP code", "Phone", "Email"};
        TextField[] fields = {name, address, city, province, postal, phone, email};
        for (int i = 0; i < fields.length; i++) {
            add(new Text(labels[i]), 0, i);
            add(fields[i], 1, i);
        }
    }

    public void fill(Supplier s) {
        name.setText(s.getName());
        address.setText(s.getAddress());
        city.setText(s.getCity());
        province.setText(s.getProvince());
        postal.setText(s.getPostalcode());
        phone.setText(s.getPhone());
        email.setText(s.getEmail());
    }

    public void clear() {
        for (TextField f : new TextField[]{name, address, city, province, postal, phone, email}) f.clear();
    }

    /** Returns an error message, or null when the fields are valid. */
    public String validate() {
        for (TextField f : new TextField[]{name, address, city, province, postal, phone, email}) {
            if (Ui.blank(f.getText())) return "Fill in every field so you can reach this supplier later.";
        }
        if (province.getText().trim().length() > 4) return "Use the short code for province or state, like ON or MI.";
        if (!email.getText().contains("@")) return "Enter an email address like orders@supplier.com.";
        return null;
    }

    public Supplier toSupplier(int id) {
        return new Supplier(id, name.getText().trim(), address.getText().trim(), city.getText().trim(),
                province.getText().trim().toUpperCase(), postal.getText().trim(), phone.getText().trim(),
                email.getText().trim());
    }
}
