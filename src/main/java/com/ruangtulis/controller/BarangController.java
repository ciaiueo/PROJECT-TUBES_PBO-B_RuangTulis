package com.ruangtulis.controller;

import java.sql.SQLException;

import com.ruangtulis.model.Barang;
import com.ruangtulis.service.BarangService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

//Class BarangController mengatur halaman pengelolaan barang.
public class BarangController {

    @FXML
    private TableView<Barang> tabelBarang;

    @FXML
    private TableColumn<Barang, Integer> kolomId;

    @FXML
    private TableColumn<Barang, String> kolomNama;

    @FXML
    private TableColumn<Barang, Double> kolomHarga;

    @FXML
    private TableColumn<Barang, Integer> kolomStok;

    @FXML
    private TextField namaField;

    @FXML
    private TextField hargaField;

    @FXML
    private TextField stokField;

    @FXML
    private TextField gambarField;

    @FXML
    private Label pesanLabel;

    @FXML
    private Button tombolSimpan;

    private BarangService barangService;
    private ObservableList<Barang> daftarBarang;
    private int idBarangDipilih = 0;

    //Menghubungkan controller dengan BarangService.
    public BarangController() {
        barangService = new BarangService();
        daftarBarang = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan mengambil data barang.
    @FXML
    public void initialize() {

        kolomId.setCellValueFactory(
            new PropertyValueFactory<>("idBarang")
        );

        kolomNama.setCellValueFactory(
            new PropertyValueFactory<>("namaBarang")
        );

        kolomHarga.setCellValueFactory(
            new PropertyValueFactory<>("harga")
        );

        kolomStok.setCellValueFactory(
            new PropertyValueFactory<>("stok")
        );

        tabelBarang.setItems(daftarBarang);

        muatDataBarang();

        tabelBarang.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                if (baru != null) {
                    tampilkanDataForm(baru);
                }
            });
    }

    //Mengambil data barang dari database.
    @FXML
    private void muatDataBarang() {

        try {
            daftarBarang.setAll(
                barangService.getSemuaBarang()
            );

        } catch (SQLException e) {
            tampilkanPesan(
                "Gagal mengambil data barang dari database."
            );
            e.printStackTrace();
        }
    }

    //Menampilkan barang yang dipilih ke dalam form.
    private void tampilkanDataForm(Barang barang) {

        idBarangDipilih = barang.getIdBarang();

        namaField.setText(barang.getNamaBarang());
        hargaField.setText(String.valueOf(barang.getHarga()));
        stokField.setText(String.valueOf(barang.getStok()));

        gambarField.setText(
            barang.getGambar() == null ? "" : barang.getGambar()
        );

        tombolSimpan.setText("Simpan Perubahan");
    }

    //Menambahkan atau memperbarui data barang.
    @FXML
    private void handleSimpan() {

        String nama = namaField.getText().trim();
        String hargaText = hargaField.getText().trim();
        String stokText = stokField.getText().trim();
        String gambar = gambarField.getText().trim();

        if (nama.isEmpty() || hargaText.isEmpty()
                || stokText.isEmpty()) {

            tampilkanPesan("Nama, harga, dan stok wajib diisi.");
            return;
        }

        try {
            double harga = Double.parseDouble(hargaText);
            int stok = Integer.parseInt(stokText);

            if (harga <= 0 || stok < 0) {
                tampilkanPesan(
                    "Harga harus lebih dari 0 dan stok tidak boleh negatif."
                );
                return;
            }

            Barang barang = new Barang(
                idBarangDipilih,
                nama,
                harga,
                stok,
                gambar.isEmpty() ? null : gambar
            );

            boolean berhasil;

            if (idBarangDipilih == 0) {
                berhasil = barangService.tambahBarang(barang);
            } else {
                berhasil = barangService.updateBarang(barang);
            }

            if (berhasil) {
                tampilkanPesan("Data barang berhasil disimpan.");
                handleReset();
                muatDataBarang();

            } else {
                tampilkanPesan(
                    "Data barang tidak valid atau gagal disimpan."
                );
            }

        } catch (NumberFormatException e) {
            tampilkanPesan("Harga dan stok harus berupa angka.");

        } catch (SQLException e) {
            tampilkanPesan(
                "Terjadi kesalahan saat menyimpan barang."
            );
            e.printStackTrace();
        }
    }

    //Memperbarui data barang yang dipilih pada tabel.
    @FXML
    private void handleUbah() {
        if (idBarangDipilih == 0) {
            tampilkanPesan("Pilih barang pada tabel yang ingin diubah.");
            return;
        }
        handleSimpan();
    }

    //Menghapus barang yang dipilih dari tabel.
    @FXML
    private void handleHapus() {

        Barang barang = tabelBarang.getSelectionModel()
            .getSelectedItem();

        if (barang == null) {
            tampilkanPesan("Pilih barang yang ingin dihapus.");
            return;
        }

        try {
            boolean berhasil = barangService.hapusBarang(
                barang.getIdBarang()
            );

            if (berhasil) {
                tampilkanPesan("Barang berhasil dihapus.");
                handleReset();
                muatDataBarang();

            } else {
                tampilkanPesan("Barang gagal dihapus.");
            }

        } catch (SQLException e) {
            tampilkanPesan(
                "Barang tidak dapat dihapus karena masih digunakan."
            );
            e.printStackTrace();
        }
    }

    //Mengosongkan form dan membatalkan pilihan tabel.
    @FXML
    private void handleReset() {

        idBarangDipilih = 0;

        namaField.clear();
        hargaField.clear();
        stokField.clear();
        gambarField.clear();

        tabelBarang.getSelectionModel().clearSelection();

        tombolSimpan.setText("Tambah Barang");
        pesanLabel.setText("");
    }

    //Menampilkan pesan informasi.
    private void tampilkanPesan(String pesan) {

        pesanLabel.setText(pesan);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RuangTulis");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}