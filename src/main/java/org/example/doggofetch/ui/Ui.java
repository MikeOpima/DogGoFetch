package org.example.doggofetch.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.stage.Stage;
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

    /**
     * Confirmation dialog whose buttons name the action, e.g. "Remove product" / "Keep product".
     * Returns true only when the user picks the action.
     */
    public static boolean confirm(String header, String content, String actionLabel, String cancelLabel) {
        ButtonType action = new ButtonType(actionLabel, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(cancelLabel, ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, content, action, cancel);
        alert.setTitle(header);
        alert.setHeaderText(header);
        alert.setGraphic(null);
        style(alert);
        Button actionButton = (Button) alert.getDialogPane().lookupButton(action);
        actionButton.getStyleClass().add("danger");
        actionButton.setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(cancel)).setDefaultButton(true); // Enter = safe choice
        return alert.showAndWait().filter(b -> b == action).isPresent();
    }

    public static void error(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR, content, ButtonType.OK);
        alert.setTitle(header);
        alert.setHeaderText(header);
        alert.setGraphic(null);
        style(alert);
        alert.showAndWait();
    }

    /** Dialogs open in their own window, so give them the app stylesheet and icon too. */
    private static void style(Alert alert) {
        var css = Ui.class.getResource("/org/example/doggofetch/css/main.css");
        if (css != null) alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        alert.getDialogPane().getStyleClass().add("app-dialog");
        if (alert.getDialogPane().getScene() != null
                && alert.getDialogPane().getScene().getWindow() instanceof Stage stage) {
            Branding.applyIcons(stage);
        }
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
