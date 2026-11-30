package org.example.doggofetch.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import org.example.doggofetch.pojo.DatabaseItem;

import java.util.function.Function;

/**
 * Small shared UI helpers: dialogs, table columns, combo selection.
 * Nov 2026
 */
public final class Ui {
    private Ui() {}

    public static <T> TableColumn<T, String> col(String title, Function<T, Object> value) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> {
            Object v = value.apply(cell.getValue());
            return new SimpleStringProperty(v == null ? "" : String.valueOf(v));
        });
        return c;
    }

    /** Yes/No dialog; returns true only when the user clicks Yes. */
    public static boolean confirm(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, content, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Please confirm");
        alert.setHeaderText(header);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static void error(String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR, content, ButtonType.OK);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** Parses a whole number, or returns null when the text isn't one. */
    public static Integer parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    public static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    /** Selects the item whose database id matches, if present. */
    public static <T extends DatabaseItem> void selectById(ComboBox<T> combo, int id) {
        for (T item : combo.getItems()) {
            if (item.getId() == id) {
                combo.getSelectionModel().select(item);
                return;
            }
        }
        combo.getSelectionModel().clearSelection();
    }
}
