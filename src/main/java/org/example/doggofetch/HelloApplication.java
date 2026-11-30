package org.example.doggofetch;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.doggofetch.database.Database;

/**
 * HelloApplication
 * checks for config settings - displays landing page
 * Kat Koeller - Feb 2026
 * Nov 2026 - first-run flow rewritten (C10): Test really tests the connection, Connect saves
 * config.txt once, sample data is only loaded into an empty database, and the app goes to the
 * login screen instead of straight into the main window.
 */
public class HelloApplication extends Application {

    private BorderPane root;

    @Override
    public void start(Stage stage) {
        root = new BorderPane();

        if (Database.configExists()) {
            try {
                Database.getInstance();
                ConfigAddSampleData.seedIfEmpty();
                root.setCenter(UserCheck.getInstance());
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                root.setCenter(buildConfigForm("Saved database settings did not connect: " + ex.getMessage()
                        + "\nEnter them again."));
            }
        } else {
            root.setCenter(buildConfigForm("Missing Config Doc - enter your database details."));
        }

        Scene scene = new Scene(root, 1000, 800);
        scene.getStylesheets().add(String.valueOf(this.getClass().getResource("css/main.css")));
        stage.setScene(scene);
        stage.setTitle("Dog Go Fetch");
        stage.show();
    }

    private VBox buildConfigForm(String heading) {
        VBox form = new VBox(6);
        Text instructions = new Text(heading + "\n\n");
        Text dbName = new Text("Database NAME: ");
        TextField dbNameTf = new TextField();
        Text dbUser = new Text("Database USER: ");
        TextField dbUserTf = new TextField();
        Text dbPass = new Text("Database PASS: ");
        PasswordField dbPassTf = new PasswordField();
        Button test = new Button(" Test Connection ");
        Button connect = new Button(" Connect ");
        Text status = new Text("");

        form.getChildren().addAll(instructions, dbName, dbNameTf, dbUser, dbUserTf,
                dbPass, dbPassTf, new HBox(10, test, connect), status);

        test.setOnAction(e -> {
            try {
                Database.testConnection(dbNameTf.getText().trim(), dbUserTf.getText().trim(), dbPassTf.getText());
                status.setText("Connection successful. Click Connect to save and continue.");
            } catch (Exception ex) {
                status.setText("Connection failed: " + ex.getMessage());
            }
        });

        connect.setOnAction(e -> {
            String name = dbNameTf.getText().trim();
            String user = dbUserTf.getText().trim();
            String pass = dbPassTf.getText();
            try {
                Database.testConnection(name, user, pass);
                Database.saveConfig(name, user, pass);
                Database.getInstance();
                ConfigAddSampleData.seedIfEmpty();
                dbPassTf.clear();
                root.setCenter(UserCheck.getInstance());
            } catch (Exception ex) {
                ex.printStackTrace();
                status.setText("Could not connect: " + ex.getMessage());
            }
        });

        return form;
    }
}
