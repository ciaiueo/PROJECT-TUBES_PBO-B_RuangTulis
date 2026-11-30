package com.atkstore.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Mengatur perpindahan halaman (Scene) dalam mode windowed/normal (~1200 x 750 px)
 * yang aman terhadap resolusi dan DPI scaling layar Windows, tanpa fullscreen otomatis.
 */
public final class ViewManager {

    public static final double TARGET_WIDTH = 1200;
    public static final double TARGET_HEIGHT = 750;

    private static Stage primaryStage;

    private ViewManager() {
    }

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void switchScene(String fxmlPath, String title) throws IOException {
        URL resource = ViewManager.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("File FXML tidak ditemukan: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(resource);
        Parent root = loader.load();

        Scene existingScene = primaryStage.getScene();
        if (existingScene == null) {
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            double initialWidth = Math.min(TARGET_WIDTH, bounds.getWidth() * 0.90);
            double initialHeight = Math.min(TARGET_HEIGHT, bounds.getHeight() * 0.88);

            Scene scene = new Scene(root, initialWidth, initialHeight);
            attachStylesheet(scene);

            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setFullScreen(false);
            primaryStage.setMaximized(false);
            primaryStage.setMinWidth(Math.min(880, bounds.getWidth() * 0.75));
            primaryStage.setMinHeight(Math.min(540, bounds.getHeight() * 0.75));
            primaryStage.centerOnScreen();
        } else {
            attachStylesheet(existingScene);
            existingScene.setRoot(root);
        }

        primaryStage.setTitle(title);
        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    private static void attachStylesheet(Scene scene) {
        URL css = ViewManager.class.getResource("/com/atkstore/css/style.css");
        if (css != null) {
            String cssUrl = css.toExternalForm();
            if (!scene.getStylesheets().contains(cssUrl)) {
                scene.getStylesheets().add(cssUrl);
            }
        }
    }
}
