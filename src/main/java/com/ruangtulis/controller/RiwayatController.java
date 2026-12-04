package com.ruangtulis.controller;

import java.sql.SQLException;
import java.util.Locale;

import com.ruangtulis.model.Pelanggan;
import com.ruangtulis.service.TransaksiService;
import com.ruangtulis.util.Session;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

//Class RiwayatController mengatur halaman riwayat transaksi pelanggan.
public class RiwayatController {

    @FXML
    private TableView<String[]> tabelRiwayat;

    @FXML
    private TableColumn<String[], String> kolomId;

    @FXML
    private TableColumn<String[], String> kolomTanggal;

    @FXML
    private TableColumn<String[], String> kolomTotal;

    @FXML
    private TableColumn<String[], String> kolomMetode;

    @FXML
    private TableColumn<String[], String> kolomPembayaran;

    @FXML
    private TableColumn<String[], String> kolomStatus;

    @FXML
    private Label pesanLabel;

    private TransaksiService transaksiService;

    private ObservableList<String[]> daftarRiwayat;

    public RiwayatController() {
        transaksiService = new TransaksiService();
        daftarRiwayat = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan memuat riwayat transaksi.
    @FXML
    public void initialize() {

        kolomId.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[0])
        );

        kolomTanggal.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[1])
        );

        kolomTotal.setCellValueFactory(data ->
            new SimpleStringProperty(
                formatRupiah(
                    Double.parseDouble(data.getValue()[2])
                )
            )
        );

        kolomMetode.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[3])
        );

        kolomPembayaran.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[4])
        );

        kolomStatus.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[5])
        );

        tabelRiwayat.setItems(daftarRiwayat);

        muatRiwayat();
    }

    //Mengambil riwayat transaksi milik pelanggan yang login.
    @FXML
    private void muatRiwayat() {

        if (!(Session.getUserLogin() instanceof Pelanggan pelanggan)) {
            tampilkanPesan("Silakan login sebagai pelanggan.");
            return;
        }

        try {
            daftarRiwayat.setAll(
                transaksiService.getRiwayatTransaksi(
                    pelanggan.getIdPelanggan()
                )
            );

            if (daftarRiwayat.isEmpty()) {
                pesanLabel.setText(
                    "Belum ada transaksi yang dilakukan."
                );
            } else {
                pesanLabel.setText(
                    "Riwayat transaksi berhasil dimuat."
                );
            }

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil riwayat transaksi.");
            e.printStackTrace();
        }
    }

    //Mengubah angka menjadi format Rupiah.
    private String formatRupiah(double nilai) {

        return String.format(
            Locale.forLanguageTag("id-ID"),
            "Rp %,.0f",
            nilai
        );
    }

    //Memuat ulang daftar riwayat transaksi.
    @FXML
    public void handleMuatUlang() {
        muatRiwayat();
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