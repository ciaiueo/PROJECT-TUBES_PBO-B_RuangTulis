package com.ruangtulis.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.ruangtulis.model.User;
import com.ruangtulis.util.Navigasi;
import com.ruangtulis.util.Session;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LayoutController implements Initializable {

    @FXML
    private Label roleLabel;

    @FXML
    private VBox menuContainer;

    @FXML
    private StackPane contentPane;

    private Button menuAktif;

    //Menyimpan controller layout yang sedang digunakan.
    private static LayoutController instance;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        instance = this;

        //Mengambil akun yang sedang login.
        User user = Session.getUserLogin();

        if (user == null) {
            return;
        }

        String role = user.getRole();

        if (role.equalsIgnoreCase("Admin")) {
            roleLabel.setText("ADMIN");
            buatMenuAdmin();

        } else {
            roleLabel.setText("PELANGGAN");
            buatMenuPelanggan();
        }
    }

    //Membuat menu khusus Admin.
    private void buatMenuAdmin() {

        tambahMenu("Dashboard", "admin-dashboard.fxml");
        tambahMenu("Manajemen Barang", "barang.fxml");
        tambahMenu("Data Pelanggan", "pelanggan.fxml");
        tambahMenu("Transaksi", "transaksi.fxml");
        tambahMenu("Laporan Penjualan", "laporan.fxml");

        //Membuka dashboard dan mengaktifkan menu pertama.
        muatHalaman(
            "admin-dashboard.fxml",
            "Dashboard",
            (Button) menuContainer.getChildren().get(0)
        );
    }

    //Membuat menu khusus Pelanggan.
    private void buatMenuPelanggan() {

        tambahMenu("Dashboard", "customer-dashboard.fxml");
        tambahMenu("Katalog Barang", "katalog.fxml");
        tambahMenu("Keranjang", "keranjang.fxml");
        tambahMenu("Riwayat Transaksi", "riwayat.fxml");

        //Membuka dashboard dan mengaktifkan menu pertama.
        muatHalaman(
            "customer-dashboard.fxml",
            "Dashboard",
            (Button) menuContainer.getChildren().get(0)
        );
    }

    //Membuat tombol menu pada sidebar.
    private void tambahMenu(String namaMenu, String namaFXML) {

        Button tombol = new Button(namaMenu);

        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.getStyleClass().add("sidebar-menu-button");

        tombol.setOnAction(event ->
            muatHalaman(namaFXML, namaMenu, tombol)
        );

        menuContainer.getChildren().add(tombol);
    }

    //Mengganti halaman pada area konten tanpa menghilangkan sidebar.
    private void muatHalaman(
            String namaFXML,
            String judul,
            Button tombol
    ) {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/" + namaFXML)
            );

            Parent halaman = loader.load();

            contentPane.getChildren().setAll(halaman);

            //Mengatur tampilan tombol menu yang sedang aktif.
            if (menuAktif != null) {
                menuAktif.getStyleClass().remove("aktif");
            }

            if (tombol != null) {
                tombol.getStyleClass().add("aktif");
                menuAktif = tombol;
            }

            //Mengubah judul jendela sesuai halaman.
            if (judul != null && contentPane.getScene() != null
                    && contentPane.getScene().getWindow() instanceof Stage stage) {
                stage.setTitle("RuangTulis - " + judul);
            }

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();

            System.out.println(
                "Gagal memuat halaman: " + namaFXML
            );
        }
    }

    //Membuka halaman dari controller lain tanpa menghilangkan sidebar.
    public static void tampilkanHalaman(String namaFXML) {

        if (instance != null) {
            instance.muatHalaman(namaFXML, null, null);
        }
    }

    //Mengakhiri sesi dan kembali ke halaman login.
    @FXML
    private void handleLogout() {

        Session.logout();

        Stage stage = (Stage) contentPane
            .getScene()
            .getWindow();

        instance = null;

        Navigasi.pindahHalaman(
            stage,
            "login.fxml",
            "RuangTulis - Login"
        );
    }
}