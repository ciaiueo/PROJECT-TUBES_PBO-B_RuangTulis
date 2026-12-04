package com.ruangtulis.controller;

import java.sql.SQLException;

import com.ruangtulis.dao.KeranjangDAO;
import com.ruangtulis.model.DetailKeranjang;
import com.ruangtulis.model.Keranjang;
import com.ruangtulis.model.Pelanggan;
import com.ruangtulis.service.KeranjangService;
import com.ruangtulis.util.Session;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

//Class KeranjangController mengatur halaman keranjang pelanggan.
public class KeranjangController {

    @FXML
    private TableView<DetailKeranjang> tabelKeranjang;

    @FXML
    private TableColumn<DetailKeranjang, String> kolomNama;

    @FXML
    private TableColumn<DetailKeranjang, Double> kolomHarga;

    @FXML
    private TableColumn<DetailKeranjang, Integer> kolomJumlah;

    @FXML
    private TableColumn<DetailKeranjang, Double> kolomSubtotal;

    @FXML
    private TextField jumlahField;

    @FXML
    private Label totalLabel;

    @FXML
    private Label pesanLabel;

    private KeranjangDAO keranjangDAO;
    private KeranjangService keranjangService;

    private ObservableList<DetailKeranjang> daftarBarang;

    private int idKeranjang = 0;

    public KeranjangController() {
        keranjangDAO = new KeranjangDAO();
        keranjangService = new KeranjangService();

        daftarBarang = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan mengambil data keranjang.
    @FXML
    public void initialize() {

        kolomNama.setCellValueFactory(
                data -> new SimpleStringProperty(
                        data.getValue().getBarang().getNamaBarang()));

        kolomHarga.setCellValueFactory(
                data -> new SimpleObjectProperty<>(
                        data.getValue().getBarang().getHarga()));

        kolomJumlah.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("jumlah"));

        kolomSubtotal.setCellValueFactory(
                data -> new SimpleObjectProperty<>(
                        data.getValue().hitungSubtotal()));

        tabelKeranjang.setItems(daftarBarang);

        tabelKeranjang.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, lama, baru) -> {

                    if (baru != null) {
                        jumlahField.setText(
                                String.valueOf(baru.getJumlah()));
                    }
                });

        muatKeranjang();
    }

    //Mengambil keranjang milik pelanggan yang sedang login.
    @FXML
    private void muatKeranjang() {

        try {
            if (!(Session.getUserLogin() instanceof Pelanggan pelanggan)) {
                tampilkanPesan("Silakan login sebagai pelanggan.");
                return;
            }

            Keranjang keranjang = keranjangDAO.getKeranjang(
                    pelanggan.getIdPelanggan());

            if (keranjang == null) {
                daftarBarang.clear();
                idKeranjang = 0;
                perbaruiTotal();
                return;
            }

            idKeranjang = keranjang.getIdKeranjang();

            daftarBarang.setAll(
                    keranjang.getDaftarBarang());

            perbaruiTotal();

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil data keranjang.");
            e.printStackTrace();
        }
    }

    //Mengubah jumlah barang yang dipilih.
    @FXML
    private void handleUbahJumlah() {

        DetailKeranjang detail = tabelKeranjang.getSelectionModel().getSelectedItem();

        if (detail == null) {
            tampilkanPesan("Pilih barang terlebih dahulu.");
            return;
        }

        try {
            int jumlah = Integer.parseInt(
                    jumlahField.getText().trim());

            if (jumlah < 1) {
                tampilkanPesan("Jumlah minimal adalah 1.");
                return;
            }

            if (jumlah > detail.getBarang().getStok()) {
                tampilkanPesan("Jumlah melebihi stok barang.");
                return;
            }

            boolean berhasil = keranjangService.updateJumlah(
                    detail.getIdDetailKeranjang(),
                    jumlah);

            if (berhasil) {
                tampilkanPesan("Jumlah barang berhasil diperbarui.");
                muatKeranjang();
            } else {
                tampilkanPesan("Gagal memperbarui jumlah barang.");
            }

        } catch (NumberFormatException e) {
            tampilkanPesan("Jumlah harus berupa angka.");

        } catch (SQLException e) {
            tampilkanPesan("Terjadi kesalahan saat mengubah jumlah.");
            e.printStackTrace();
        }
    }

    //Menghapus barang yang dipilih dari keranjang.
    @FXML
    private void handleHapusBarang() {

        DetailKeranjang detail = tabelKeranjang.getSelectionModel().getSelectedItem();

        if (detail == null) {
            tampilkanPesan("Pilih barang yang ingin dihapus.");
            return;
        }

        try {
            boolean berhasil = keranjangService.hapusBarang(
                    detail.getIdDetailKeranjang());

            if (berhasil) {
                tampilkanPesan("Barang berhasil dihapus.");
                jumlahField.clear();
                muatKeranjang();
            } else {
                tampilkanPesan("Barang gagal dihapus.");
            }

        } catch (SQLException e) {
            tampilkanPesan("Terjadi kesalahan saat menghapus barang.");
            e.printStackTrace();
        }
    }

    //Membuka halaman checkout melalui layout utama.
    @FXML
    private void handleCheckout() {

        if (daftarBarang.isEmpty() || idKeranjang == 0) {
            tampilkanPesan("Keranjang masih kosong.");
            return;
        }

        LayoutController.tampilkanHalaman("checkout.fxml");
    }

    //Kembali ke halaman katalog barang.
    @FXML
    private void handleKembali() {
        LayoutController.tampilkanHalaman("katalog.fxml");
    }

    //Menghitung dan menampilkan total belanja.
    private void perbaruiTotal() {

        double total = 0;

        for (DetailKeranjang detail : daftarBarang) {
            total += detail.hitungSubtotal();
        }

        totalLabel.setText(
                String.format("Rp %,.0f", total));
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