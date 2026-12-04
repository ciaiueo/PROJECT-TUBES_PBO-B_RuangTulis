package com.ruangtulis.util;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navigasi {

    //Menampilkan halaman login tanpa sidebar.
    public static void pindahHalaman(
            Stage stage,
            String namaFXML,
            String judul
    ) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    Navigasi.class.getResource(
                            "/fxml/" + namaFXML
                    )
            );

            Parent halaman = loader.load();

            Scene scene = new Scene(halaman, 900, 700);

            String css = Navigasi.class.getResource(
                    "/css/style.css"
            ).toExternalForm();

            scene.getStylesheets().add(css);

            stage.setTitle(judul);
            stage.setScene(scene);

            aturUkuranJendela(stage);

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();

            System.out.println(
                    "Gagal membuka halaman: " + namaFXML
            );
        }
    }

    //Menampilkan kerangka utama dengan sidebar.
    public static void bukaLayoutUtama(Stage stage) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    Navigasi.class.getResource(
                            "/fxml/layout-utama.fxml"
                    )
            );

            Parent halaman = loader.load();

            Scene scene = new Scene(halaman, 900, 700);

            String css = Navigasi.class.getResource(
                    "/css/style.css"
            ).toExternalForm();

            scene.getStylesheets().add(css);

            stage.setTitle("RuangTulis - Dashboard");
            stage.setScene(scene);

            aturUkuranJendela(stage);

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();

            System.out.println(
                    "Gagal membuka layout utama."
            );
        }
    }

    //Mengatur ukuran jendela agar tidak fullscreen.
    private static void aturUkuranJendela(Stage stage) {

        stage.setFullScreen(false);
        stage.setMaximized(false);
        stage.setResizable(true);

        stage.setWidth(900);
        stage.setHeight(700);

        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.centerOnScreen();
        stage.show();
    }
}