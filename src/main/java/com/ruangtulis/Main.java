package com.ruangtulis;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    //Mengatur tampilan awal aplikasi.
    @Override
    public void start(Stage stage) {

        try {
            //Mengambil halaman login sebagai halaman pertama.
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
            );

            Parent halaman = loader.load();

            //Membuat scene dengan ukuran tablet.
            Scene scene = new Scene(halaman, 900, 700);

            //Menghubungkan file CSS ke aplikasi.
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
            );

            //Mengatur jendela utama aplikasi.
            stage.setTitle("RuangTulis - Stationery Store");
            stage.setScene(scene);
            stage.setWidth(900);
            stage.setHeight(700);
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            stage.setResizable(true);
            stage.setMaximized(false);
            stage.setFullScreen(false);

            //Menampilkan aplikasi.
            stage.show();

        } catch (IOException | NullPointerException e) {
            System.out.println("Gagal membuka aplikasi RuangTulis.");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}