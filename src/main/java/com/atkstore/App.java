package com.atkstore;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point JavaFX untuk aplikasi RuangTulis – Stationery & Supplies.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        ViewManager.setPrimaryStage(stage);

        if (!DatabaseConnection.testConnection()) {
            AlertUtil.showWarning(
                    "Koneksi Database",
                    "Tidak dapat terhubung ke MySQL (atk_store).\n"
                            + "Pastikan layanan MySQL/XAMPP berjalan dan periksa DatabaseConfig.java."
            );
        }

        ViewManager.switchScene("/com/atkstore/fxml/login.fxml", "RuangTulis – Stationery & Supplies");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
