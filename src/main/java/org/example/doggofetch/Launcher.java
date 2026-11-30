package org.example.doggofetch;

import javafx.application.Application;

/**
 * Launcher
 * Entry point that does NOT extend Application. Starting a JavaFX Application subclass directly
 * from the classpath fails with "JavaFX runtime components are missing"; starting it from a
 * plain class works in IntelliJ, from a runnable jar, and from Gradle.
 * Nov 2026
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(HelloApplication.class, args);
    }
}
