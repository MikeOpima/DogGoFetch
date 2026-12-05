package org.example.doggofetch;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.example.doggofetch.pojo.User;
import org.example.doggofetch.tabs.product.AddProductTab;
import org.example.doggofetch.tabs.product.ProductStatsTab;
import org.example.doggofetch.tabs.product.RemoveProductTab;
import org.example.doggofetch.tabs.product.UpdateProductTab;
import org.example.doggofetch.tabs.product.ViewProductsTab;
import org.example.doggofetch.tabs.supplier.AddSupplierTab;
import org.example.doggofetch.tabs.supplier.RemoveSupplierTab;
import org.example.doggofetch.tabs.supplier.SupplierTab;
import org.example.doggofetch.tabs.supplier.UpdateSupplierTab;
import org.example.doggofetch.tabs.user.AddUserTab;
import org.example.doggofetch.tabs.user.RemoveUserTab;
import org.example.doggofetch.tabs.user.UpdateUserTab;
import org.example.doggofetch.ui.Branding;

/**
 * IndexPane - main window after sign-in: app bar (logo, name, navigation, signed-in user),
 * a section heading, and the tab pane for the chosen section.
 * katkoe
 * Nov 2026 - Suppliers menu wired; Sign Out returns to the sign-in screen
 * Dec 2026 - modern app bar and section headings; Users area is Admin-only
 */
public class IndexPane extends BorderPane {
    private static IndexPane instance;

    private final Label userChip = new Label("");
    private final MenuItem signedInAs = new MenuItem("");
    private final Label sectionTitle = new Label();
    private final Label sectionHint = new Label();
    private final TabPane productTabPane = new TabPane();
    private final TabPane supplierTabPane = new TabPane();
    private final TabPane userTabPane = new TabPane();
    private final Menu usersMenu = new Menu("Users");
    private boolean admin;

    private IndexPane() {
        getStyleClass().add("app-shell");

        // ---- app bar ----
        Label appName = new Label(Branding.APP_NAME);
        appName.getStyleClass().add("app-title");
        HBox brand = new HBox(10, Branding.logo(34), appName);
        brand.setAlignment(Pos.CENTER_LEFT);

        MenuBar nav = new MenuBar();
        nav.getStyleClass().add("app-nav");

        Menu products = new Menu("Products");
        MenuItem allProducts = new MenuItem("All products");
        MenuItem addProduct = new MenuItem("Add a product");
        MenuItem stock = new MenuItem("Stock overview");
        products.getItems().addAll(allProducts, addProduct, stock);

        Menu suppliers = new Menu("Suppliers");
        MenuItem allSuppliers = new MenuItem("All suppliers");
        MenuItem addSupplier = new MenuItem("Add a supplier");
        suppliers.getItems().addAll(allSuppliers, addSupplier);

        // Users menu is only shown to Admin accounts (see onLogin)
        MenuItem manageUsers = new MenuItem("All users");
        MenuItem addUser = new MenuItem("Add a user");
        usersMenu.getItems().addAll(manageUsers, addUser);

        Menu account = new Menu("Account");
        signedInAs.setDisable(true);
        MenuItem signOut = new MenuItem("Sign out");
        MenuItem quit = new MenuItem("Quit " + Branding.APP_NAME);
        account.getItems().addAll(signedInAs, new SeparatorMenuItem(), signOut, quit);

        nav.getMenus().addAll(products, suppliers, usersMenu, account);

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        userChip.getStyleClass().add("user-chip");

        HBox appBar = new HBox(24, brand, nav, grow, userChip);
        appBar.getStyleClass().add("app-bar");
        appBar.setAlignment(Pos.CENTER_LEFT);

        // ---- section heading ----
        sectionTitle.getStyleClass().add("section-title");
        sectionHint.getStyleClass().add("section-hint");
        VBox heading = new VBox(2, sectionTitle, sectionHint);
        heading.getStyleClass().add("section-heading");

        setTop(new VBox(appBar, heading));

        // ---- tab panes ----
        setup(productTabPane, ViewProductsTab.getInstance(), AddProductTab.getInstance(),
                UpdateProductTab.getInstance(), RemoveProductTab.getInstance(), ProductStatsTab.getInstance());
        setup(supplierTabPane, SupplierTab.getInstance(), AddSupplierTab.getInstance(),
                UpdateSupplierTab.getInstance(), RemoveSupplierTab.getInstance());
        setup(userTabPane, UpdateUserTab.getInstance(), AddUserTab.getInstance(), RemoveUserTab.getInstance());

        allProducts.setOnAction(e -> show(productTabPane, ViewProductsTab.getInstance()));
        addProduct.setOnAction(e -> show(productTabPane, AddProductTab.getInstance()));
        stock.setOnAction(e -> show(productTabPane, ProductStatsTab.getInstance()));
        allSuppliers.setOnAction(e -> show(supplierTabPane, SupplierTab.getInstance()));
        addSupplier.setOnAction(e -> show(supplierTabPane, AddSupplierTab.getInstance()));
        manageUsers.setOnAction(e -> show(userTabPane, UpdateUserTab.getInstance()));
        addUser.setOnAction(e -> show(userTabPane, AddUserTab.getInstance()));
        signOut.setOnAction(e -> UserCheck.signOut());
        quit.setOnAction(e -> Platform.exit());

        show(productTabPane, ViewProductsTab.getInstance());
    }

    private static void setup(TabPane pane, Tab... tabs) {
        pane.getStyleClass().add("section-tabs");
        pane.getTabs().addAll(tabs);
        pane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    }

    private void show(TabPane pane, Tab tab) {
        if (pane == userTabPane && !admin) {
            return; // Staff can't open the user screens
        }
        if (pane == productTabPane) {
            sectionTitle.setText("Products");
            sectionHint.setText("Everything on your shelves: search stock, add new items and keep counts up to date.");
        } else if (pane == supplierTabPane) {
            sectionTitle.setText("Suppliers");
            sectionHint.setText("The companies you buy from and how to reach them.");
        } else {
            sectionTitle.setText("Users");
            sectionHint.setText("Who can sign in to DogGoFetch, and what role they have.");
        }
        if (getCenter() != pane) {
            setCenter(pane);
            FadeTransition fade = new FadeTransition(Duration.millis(180), pane);
            fade.setFromValue(0.4);
            fade.setToValue(1);
            fade.play();
        }
        pane.getSelectionModel().select(tab);
    }

    /** Called by UserCheck after a successful sign-in. */
    public void onLogin(User user) {
        String who = user.getFirstName() == null || user.getFirstName().isBlank()
                ? user.getUserName() : user.getFirstName();
        userChip.setText(who + "  ·  " + user.getUserRole());
        signedInAs.setText("Signed in as " + user.getUserName());
        admin = user.isAdmin();
        usersMenu.setVisible(admin);
        show(productTabPane, ViewProductsTab.getInstance());
        ViewProductsTab.getInstance().refreshTable();
    }

    public static IndexPane getInstance() {
        if (instance == null) {
            instance = new IndexPane();
        }
        return instance;
    }
}
