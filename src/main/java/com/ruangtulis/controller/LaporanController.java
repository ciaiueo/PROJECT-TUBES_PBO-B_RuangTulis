package com.ruangtulis.controller;

import java.sql.SQLException;
import java.util.Locale;

import com.ruangtulis.service.LaporanService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

//Class LaporanController mengatur halaman laporan penjualan.
public class LaporanController {

    @FXML
    private Label pendapatanLabel;

    @FXML
    private Label transaksiLabel;

    @FXML
    private Label pelangganLabel;

    @FXML
    private Label barangLabel;

    @FXML
    private TableView<String[]> tabelTerlaris;

    @FXML
    private TableColumn<String[], String> kolomNamaBarang;

    @FXML
    private TableColumn<String[], String> kolomJumlahTerjual;

    @FXML
    private DatePicker tanggalAwalPicker;

    @FXML
    private DatePicker tanggalAkhirPicker;

    @FXML
    private TableView<String[]> tabelLaporan;

    @FXML
    private TableColumn<String[], String> kolomTanggal;

    @FXML
    private TableColumn<String[], String> kolomPelanggan;

    @FXML
    private TableColumn<String[], String> kolomMetode;

    @FXML
    private TableColumn<String[], String> kolomTotal;

    @FXML
    private TableColumn<String[], String> kolomStatusPembayaran;

    @FXML
    private TableColumn<String[], String> kolomStatusTransaksi;

    @FXML
    private Label pesanLabel;

    private LaporanService laporanService;

    private ObservableList<String[]> daftarTerlaris;
    private ObservableList<String[]> daftarLaporan;

    public LaporanController() {
        laporanService = new LaporanService();

        daftarTerlaris = FXCollections.observableArrayList();
        daftarLaporan = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan menampilkan ringkasan laporan.
    @FXML
    public void initialize() {

        kolomNamaBarang.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[1])
        );

        kolomJumlahTerjual.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[2])
        );

        kolomTanggal.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[1])
        );

        kolomPelanggan.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[2])
        );

        kolomMetode.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[3])
        );

        kolomTotal.setCellValueFactory(data ->
            new SimpleStringProperty(
                formatRupiah(Double.parseDouble(data.getValue()[4]))
            )
        );

        kolomStatusPembayaran.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[5])
        );

        kolomStatusTransaksi.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[6])
        );

        tabelTerlaris.setItems(daftarTerlaris);
        tabelLaporan.setItems(daftarLaporan);

        muatRingkasan();
        muatBarangTerlaris();
    }

    //Mengambil data ringkasan dari database.
    @FXML
    private void muatRingkasan() {

        try {
            pendapatanLabel.setText(
                formatRupiah(laporanService.getTotalPendapatan())
            );

            transaksiLabel.setText(
                String.valueOf(laporanService.getJumlahTransaksi())
            );

            pelangganLabel.setText(
                String.valueOf(laporanService.getJumlahPelanggan())
            );

            barangLabel.setText(
                String.valueOf(laporanService.getJumlahBarang())
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil ringkasan laporan.");
            e.printStackTrace();
        }
    }

    //Menampilkan lima barang dengan penjualan tertinggi.
    @FXML
    private void muatBarangTerlaris() {

        try {
            daftarTerlaris.setAll(
                laporanService.getBarangTerlaris()
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil data barang terlaris.");
            e.printStackTrace();
        }
    }

    //Menampilkan laporan berdasarkan periode tanggal.
    @FXML
    private void handleCariLaporan() {

        if (tanggalAwalPicker.getValue() == null
                || tanggalAkhirPicker.getValue() == null) {

            tampilkanPesan(
                "Silakan pilih tanggal awal dan tanggal akhir."
            );
            return;
        }

        if (tanggalAwalPicker.getValue()
                .isAfter(tanggalAkhirPicker.getValue())) {

            tampilkanPesan(
                "Tanggal awal tidak boleh melebihi tanggal akhir."
            );
            return;
        }

        String tanggalAwal =
            tanggalAwalPicker.getValue().toString();

        String tanggalAkhir =
            tanggalAkhirPicker.getValue().toString();

        try {
            daftarLaporan.setAll(
                laporanService.getLaporanPeriode(
                    tanggalAwal,
                    tanggalAkhir
                )
            );

            pesanLabel.setText("Laporan berhasil dimuat.");

        } catch (SQLException e) {
            tampilkanPesan(
                "Gagal mengambil laporan berdasarkan periode."
            );
            e.printStackTrace();
        }
    }

    //Mengosongkan filter dan hasil laporan periode.
    @FXML
    private void handleReset() {

        tanggalAwalPicker.setValue(null);
        tanggalAkhirPicker.setValue(null);

        daftarLaporan.clear();
        pesanLabel.setText("");
    }

    //Mengubah angka menjadi format Rupiah.
    private String formatRupiah(double nilai) {

        return String.format(
            Locale.forLanguageTag("id-ID"),
            "Rp %,.0f",
            nilai
        );
    }

    //Menampilkan pesan kepada pengguna.
    private void tampilkanPesan(String pesan) {

        pesanLabel.setText(pesan);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RuangTulis");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}