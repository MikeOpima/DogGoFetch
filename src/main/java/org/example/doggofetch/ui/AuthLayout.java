package org.example.doggofetch.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * AuthLayout - full-window animated warehouse background with a centred card on top.
 * Used by the database setup screen and the sign-in screen.
 * Dec 2026
 */
public final class AuthLayout {
    private AuthLayout() {}

    /** Card with the logo + app name header, a title, a subtitle and the given body. */
    public static VBox card(String title, String subtitle, Node... body) {
        Label brand = new Label(Branding.APP_NAME);
        brand.getStyleClass().add("auth-brand");
        Label tagline = new Label("Warehouse Manager");
        tagline.getStyleClass().add("auth-tagline");
        VBox brandText = new VBox(0, brand, tagline);
        brandText.setAlignment(Pos.CENTER_LEFT);
        HBox header = new HBox(12, Branding.logo(48), brandText);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("auth-title");
        titleLabel.setWrapText(true);
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("auth-subtitle");
        subtitleLabel.setWrapText(true);

        VBox card = new VBox(10);
        card.getStyleClass().add("auth-card");
        card.getChildren().addAll(header, spacer(10), titleLabel, subtitleLabel, spacer(6));
        card.getChildren().addAll(body);
        card.setMaxWidth(420);
        card.setMaxHeight(Double.NEGATIVE_INFINITY); // shrink to content
        return card;
    }

    /** A field label placed above its input. */
    public static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("auth-label");
        return label;
    }

    /** Puts the card over the animated background. */
    public static StackPane screen(VBox card) {
        StackPane root = new StackPane(new WarehouseBackground(), card);
        root.getStyleClass().add("auth-screen");
        StackPane.setAlignment(card, Pos.CENTER);
        StackPane.setMargin(card, new Insets(24));
        return root;
    }

    private static Node spacer(double h) {
        VBox v = new VBox();
        v.setMinHeight(h);
        return v;
    }
}
