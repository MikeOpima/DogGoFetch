package org.example.doggofetch.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;

/**
 * Branding - loads the bundled fonts (Barlow / Barlow Condensed, SIL Open Font License)
 * and the DogGoFetch icon set.
 * Dec 2026
 */
public final class Branding {
    public static final String APP_NAME = "DogGoFetch";
    private static final String BASE = "/org/example/doggofetch/";
    private static final String[] FONTS = {
            "Barlow-Regular.ttf", "Barlow-Medium.ttf", "Barlow-SemiBold.ttf", "Barlow-Bold.ttf",
            "BarlowCondensed-SemiBold.ttf", "BarlowCondensed-Bold.ttf"
    };
    private static final int[] ICON_SIZES = {16, 24, 32, 48, 64, 128, 256};

    private Branding() {}

    /** Registers the bundled fonts so CSS can use them by family name. Call once at start-up. */
    public static void loadFonts() {
        for (String file : FONTS) {
            try (InputStream in = Branding.class.getResourceAsStream(BASE + "fonts/barlow/" + file)) {
                if (in == null || Font.loadFont(in, 14) == null) {
                    System.err.println("Could not load font " + file);
                }
            } catch (Exception e) {
                System.err.println("Could not load font " + file + ": " + e.getMessage());
            }
        }
    }

    /** Sets the window / taskbar icon at every size so Windows picks a sharp one. */
    public static void applyIcons(Stage stage) {
        for (int size : ICON_SIZES) {
            InputStream in = Branding.class.getResourceAsStream(BASE + "images/icon/icon-" + size + ".png");
            if (in != null) stage.getIcons().add(new Image(in));
        }
    }

    /** The DogGoFetch logo at the given display size. */
    public static ImageView logo(double size) {
        ImageView view = new ImageView(new Image(Branding.class.getResourceAsStream(BASE + "images/logo.png")));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}
