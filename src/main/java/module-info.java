module org.example.doggofetch {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires java.desktop;
    requires mysql.connector.j;
    requires com.google.protobuf;

    // JavaFX needs to reach the Application class to start the app
    exports org.example.doggofetch;
}
