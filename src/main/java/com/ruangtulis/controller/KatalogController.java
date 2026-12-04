package com.ruangtulis.controller;

import java.io.File;
import java.io.InputStream;
import java.sql.SQLException;

import com.ruangtulis.dao.KeranjangDAO;
import com.ruangtulis.model.Barang;
import com.ruangtulis.model.Keranjang;
import com.ruangtulis.model.Pelanggan;
import com.ruangtulis.service.BarangService;
import com.ruangtulis.service.KeranjangService;
import com.ruangtulis.util.Session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

//Class KatalogController mengatur katalog barang untuk pelanggan.
public class KatalogController {

    @FXML
    private ListView<Barang> daftarBarangView;

    @FXML
    private Spinner<Integer> jumlahSpinner;

    @FXML
    private Label namaBarangLabel;

    @FXML
    private Label hargaBarangLabel;

    @FXML
    private Label stokBarangLabel;

    @FXML
    private ImageView gambarBarangView;

    @FXML
    private Label gambarPlaceholderLabel;

    @FXML
    private Label pesanLabel;

    private BarangService barangService;
    private KeranjangService keranjangService;
    private KeranjangDAO keranjangDAO;

    private ObservableList<Barang> daftarBarang;

    private Barang barangDipilih;
    private int idKeranjang;

    //Menghubungkan controller dengan service dan DAO.
    public KatalogController() {
        barangService = new BarangService();
        keranjangService = new KeranjangService();
        keranjangDAO = new KeranjangDAO();

        daftarBarang = FXCollections.observableArrayList();
    }

    //Menyiapkan daftar barang dan mengambil data katalog.
    @FXML
    public void initialize() {

        daftarBarangView.setItems(daftarBarang);

        if (jumlahSpinner != null) {
            jumlahSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1)
            );
        }

        //Mengatur tampilan setiap barang dalam daftar.
        daftarBarangView.setCellFactory(listView ->
            new ListCell<>() {

                @Override
                protected void updateItem(Barang barang, boolean kosong) {
                    super.updateItem(barang, kosong);

                    if (kosong || barang == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(
                            barang.getNamaBarang()
                            + "  |  Rp "
                            + String.format("%,.0f", barang.getHarga())
                            + "  |  Stok: "
                            + barang.getStok()
                        );
                        Image img = muatImageAman(barang.getGambar());
                        if (img != null) {
                            ImageView thumb = new ImageView(img);
                            thumb.setFitWidth(36);
                            thumb.setFitHeight(36);
                            thumb.setPreserveRatio(true);
                            setGraphic(thumb);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            }
        );

        daftarBarangView.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                if (baru != null) {
                    tampilkanDetailBarang(baru);
                }
            });

        muatKeranjang();
        muatBarang();
    }

    //Mengambil keranjang pelanggan yang sedang login.
    private void muatKeranjang() {

        try {
            if (!(Session.getUserLogin() instanceof Pelanggan pelanggan)) {
                tampilkanPesan("Silakan login sebagai pelanggan.");
                return;
            }

            Keranjang keranjang =
                keranjangDAO.getKeranjang(pelanggan.getIdPelanggan());

            if (keranjang == null) {
                tampilkanPesan(
                    "Keranjang belum tersedia untuk pelanggan ini."
                );
                return;
            }

            idKeranjang = keranjang.getIdKeranjang();

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil keranjang pelanggan.");
            e.printStackTrace();
        }
    }

    //Mengambil daftar barang dari database.
    @FXML
    private void muatBarang() {

        try {
            daftarBarang.setAll(
                barangService.getSemuaBarang()
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil katalog barang.");
            e.printStackTrace();
        }
    }

    //Menampilkan detail barang yang dipilih.
    private void tampilkanDetailBarang(Barang barang) {

        barangDipilih = barang;

        namaBarangLabel.setText(barang.getNamaBarang());

        hargaBarangLabel.setText(
            String.format("Rp %,.0f", barang.getHarga())
        );

        stokBarangLabel.setText(
            "Stok tersedia: " + barang.getStok()
        );

        tampilkanGambarDetail(barang.getGambar());

        if (jumlahSpinner != null
                && jumlahSpinner.getValueFactory() != null) {
            jumlahSpinner.getValueFactory().setValue(1);
        }
    }

    //Menampilkan gambar produk pada panel detail dengan fallback aman.
    private void tampilkanGambarDetail(String namaFile) {
        if (gambarBarangView == null) {
            return;
        }

        Image image = muatImageAman(namaFile);
        if (image != null) {
            gambarBarangView.setImage(image);
            gambarBarangView.setVisible(true);
            if (gambarPlaceholderLabel != null) {
                gambarPlaceholderLabel.setVisible(false);
            }
        } else {
            gambarBarangView.setImage(null);
            gambarBarangView.setVisible(false);
            if (gambarPlaceholderLabel != null) {
                gambarPlaceholderLabel.setText("Tidak ada\ngambar");
                gambarPlaceholderLabel.setVisible(true);
            }
        }
    }

    //Memuat file gambar dari folder resources/images secara aman tanpa crash.
    private Image muatImageAman(String namaFile) {
        if (namaFile == null || namaFile.isBlank()) {
            return null;
        }

        String bersih = namaFile.trim().replace("\\", "/");
        if (bersih.startsWith("images/")) {
            bersih = bersih.substring("images/".length());
        } else if (bersih.startsWith("/images/")) {
            bersih = bersih.substring("/images/".length());
        }

        try (InputStream stream = getClass().getResourceAsStream("/images/" + bersih)) {
            if (stream != null) {
                Image img = new Image(stream);
                if (!img.isError()) {
                    return img;
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar dari resources: " + e.getMessage());
        }

        File file = new File(namaFile);
        if (file.exists() && file.isFile()) {
            Image img = new Image(file.toURI().toString());
            if (!img.isError()) {
                return img;
            }
        }

        return null;
    }

    //Menambahkan barang yang dipilih ke keranjang.
    @FXML
    private void handleTambahKeranjang() {

        if (barangDipilih == null) {
            tampilkanPesan("Pilih barang terlebih dahulu.");
            return;
        }

        if (idKeranjang == 0) {
            tampilkanPesan("Keranjang pelanggan tidak ditemukan.");
            return;
        }

        if (jumlahSpinner == null || jumlahSpinner.getValue() == null) {
            tampilkanPesan("Pilih jumlah barang terlebih dahulu.");
            return;
        }

        int jumlah = jumlahSpinner.getValue();

        if (jumlah < 1) {
            tampilkanPesan("Jumlah minimal adalah 1.");
            return;
        }

        if (jumlah > barangDipilih.getStok()) {
            tampilkanPesan("Jumlah barang melebihi stok tersedia.");
            return;
        }

        try {
            boolean berhasil = keranjangService.tambahBarang(
                idKeranjang,
                barangDipilih,
                jumlah
            );

            if (berhasil) {
                tampilkanPesan(
                    "Barang berhasil ditambahkan ke keranjang."
                );
            } else {
                tampilkanPesan(
                    "Jumlah barang melebihi stok yang tersedia."
                );
            }

        } catch (SQLException e) {
            tampilkanPesan(
                "Terjadi kesalahan saat menambahkan barang."
            );
            e.printStackTrace();
        }
    }

    //Menampilkan pesan informasi kepada pelanggan.
    private void tampilkanPesan(String pesan) {

        pesanLabel.setText(pesan);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RuangTulis");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}