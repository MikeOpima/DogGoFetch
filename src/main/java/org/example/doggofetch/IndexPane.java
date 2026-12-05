package org.example.doggofetch;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.application.Platform;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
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

/**
 * IndexPane - main window after login (header, menu bar, tab panes)
 * katkoe
 * Nov 2026 - Suppliers menu wired up; Users pane shows the user tabs (was showing Update Product);
 * Sign Out returns to the login screen instead of closing the app; one shared instance so
 * tabs are never added to two tab panes.
 */
public class IndexPane extends BorderPane {
    private static IndexPane instance;

    private final MenuItem signedInAs = new MenuItem("");
    private final TabPane productTabPane = new TabPane();
    private final TabPane userTabPane = new TabPane();
    private final Menu usersMenu = new Menu("Users");
    private boolean admin;
    private final Text title = new Text("Dog.Go Fetch");
    private final ImageView logo;

    private IndexPane() {
        // menu bar
        MenuBar mainMenuBar = new MenuBar();
        mainMenuBar.getStyleClass().add("mainMenuBar");

        Menu spacer = new Menu("    ");
        Menu products = new Menu("Products");
        MenuItem viewProducts = new MenuItem("View Products");
        products.getItems().add(viewProducts);

        Menu suppliers = new Menu("Suppliers");
        MenuItem viewSuppliers = new MenuItem("View Suppliers");
        suppliers.getItems().add(viewSuppliers);

        // Users menu: only shown to Admin accounts (see onLogin)
        MenuItem viewUsers = new MenuItem("View Users");
        usersMenu.getItems().add(viewUsers);

        Menu account = new Menu("Account");
        signedInAs.setDisable(true);
        MenuItem signOut = new MenuItem("Sign Out");
        MenuItem exit = new MenuItem("Exit");
        account.getItems().addAll(signedInAs, signOut, exit);

        mainMenuBar.getMenus().addAll(spacer, products, suppliers, usersMenu, account);

        // header
        title.getStyleClass().add("title");
        logo = new ImageView(new Image(getClass().getResourceAsStream("images/doggofetch_logo.png")));
        logo.setFitHeight(108);
        logo.setFitWidth(108);

        BorderPane headerContent = new BorderPane();
        headerContent.getStyleClass().add("headerContent");
        headerContent.setCenter(title);
        headerContent.setLeft(logo);
        headerContent.setBottom(mainMenuBar);

        // tab panes
        productTabPane.getStyleClass().add("itemTabPane");
        productTabPane.getTabs().addAll(ViewProductsTab.getInstance(), AddProductTab.getInstance(), RemoveProductTab.getInstance(),
                UpdateProductTab.getInstance(), ProductStatsTab.getInstance());
        productTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        TabPane supplierTabPane = new TabPane();
        supplierTabPane.getStyleClass().add("itemTabPane");
        supplierTabPane.getTabs().addAll(SupplierTab.getInstance(), AddSupplierTab.getInstance(),
                UpdateSupplierTab.getInstance(), RemoveSupplierTab.getInstance());
        supplierTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        userTabPane.getStyleClass().add("itemTabPane");
        userTabPane.getTabs().addAll(AddUserTab.getInstance(), UpdateUserTab.getInstance(),
                RemoveUserTab.getInstance());
        userTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        this.setTop(headerContent);
        this.setCenter(productTabPane);

        viewProducts.setOnAction(e -> {
            this.setCenter(productTabPane);
            productTabPane.getSelectionModel().select(ViewProductsTab.getInstance());
            ViewProductsTab.getInstance().refreshTable();
        });
        viewSuppliers.setOnAction(e -> {
            this.setCenter(supplierTabPane);
            SupplierTab.getInstance().refreshTable();
        });
        viewUsers.setOnAction(e -> {
            if (admin) this.setCenter(userTabPane); // Staff never reach the user screens
        });
        signOut.setOnAction(e -> UserCheck.signOut());
        exit.setOnAction(e -> Platform.exit());
    }

    /** Called by UserCheck after a successful login. */
    public void onLogin(User user) {
        signedInAs.setText("Signed in as " + user.getUserName() + " (" + user.getUserRole() + ")");
        admin = user.isAdmin();
        usersMenu.setVisible(admin);
        this.setCenter(productTabPane);
        productTabPane.getSelectionModel().select(0);
        playIntro();
    }

    private void playIntro() {
        FadeTransition titleFade = new FadeTransition(Duration.seconds(3), title);
        titleFade.setFromValue(0);
        titleFade.setToValue(1);
        FadeTransition logoFade = new FadeTransition(Duration.seconds(3.5), logo);
        logoFade.setFromValue(0);
        logoFade.setToValue(1);
        new ParallelTransition(titleFade, logoFade).play();
    }

    public static IndexPane getInstance() {
        if (instance == null) {
            instance = new IndexPane();
        }
        return instance;
    }
}
