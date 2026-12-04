package com.ruangtulis.controller;

import java.sql.SQLException;

import com.ruangtulis.dao.TransaksiDAO;
import com.ruangtulis.util.Session;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

//Class TransaksiController mengatur halaman transaksi Admin.
public class TransaksiController {

    @FXML
    private TableView<String[]> tabelTransaksi;

    @FXML
    private TableColumn<String[], String> kolomId;

    @FXML
    private TableColumn<String[], String> kolomPelanggan;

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
    private Label buktiTransferLabel;

    @FXML
    private Label pesanLabel;

    private TransaksiDAO transaksiDAO;
    private ObservableList<String[]> daftarTransaksi;

    private int idTransaksiDipilih = 0;
    private String statusPembayaranDipilih = "";

    //Menghubungkan controller dengan TransaksiDAO.
    public TransaksiController() {
        transaksiDAO = new TransaksiDAO();
        daftarTransaksi = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan mengambil data transaksi.
    @FXML
    public void initialize() {

        kolomId.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[0])
        );

        kolomPelanggan.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[1])
        );

        kolomTanggal.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[2])
        );

        kolomTotal.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[3])
        );

        kolomMetode.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[4])
        );

        kolomPembayaran.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[5])
        );

        kolomStatus.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[6])
        );

        tabelTransaksi.setItems(daftarTransaksi);

        muatDataTransaksi();

        tabelTransaksi.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                if (baru != null) {
                    idTransaksiDipilih =
                        Integer.parseInt(baru[0]);
                    statusPembayaranDipilih = baru[5] != null ? baru[5] : "";

                    String bukti = (baru.length > 7 && baru[7] != null && !baru[7].isBlank())
                        ? baru[7]
                        : "-";

                    if (buktiTransferLabel != null) {
                        buktiTransferLabel.setText("Bukti Transfer: " + bukti);
                    }

                    pesanLabel.setText(
                        "Transaksi dipilih: #" + baru[0]
                    );
                }
            });
    }

    //Mengambil seluruh transaksi dari database.
    @FXML
    private void muatDataTransaksi() {

        try {
            daftarTransaksi.setAll(
                transaksiDAO.getSemuaTransaksi()
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil data transaksi.");
            e.printStackTrace();
        }
    }

    //Memverifikasi pembayaran transfer.
    @FXML
    private void handleLunas() {
        ubahStatusPembayaran("Lunas");
    }

    //Menolak pembayaran transfer.
    @FXML
    private void handleTolak() {
        ubahStatusPembayaran("Ditolak");
    }

    //Mengubah status pembayaran transaksi.
    private void ubahStatusPembayaran(String status) {

        if (idTransaksiDipilih == 0) {
            tampilkanPesan("Pilih transaksi terlebih dahulu.");
            return;
        }

        try {
            int idAdmin = Session.getUserLogin().getIdUser();

            boolean berhasil = transaksiDAO.updateStatusPembayaran(
                idTransaksiDipilih,
                status,
                idAdmin
            );

            if (berhasil) {
                tampilkanPesan(
                    "Status pembayaran berhasil diubah menjadi "
                    + status + "."
                );

                resetPilihan();
                muatDataTransaksi();

            } else {
                tampilkanPesan("Status pembayaran gagal diubah.");
            }

        } catch (SQLException e) {
            tampilkanPesan(
                "Terjadi kesalahan saat memverifikasi pembayaran."
            );
            e.printStackTrace();
        }
    }

    //Mengubah status proses transaksi.
    @FXML
    private void handleDiproses() {
        ubahStatusTransaksi("Diproses");
    }

    @FXML
    private void handleSelesai() {
        if (idTransaksiDipilih != 0 && !"Lunas".equalsIgnoreCase(statusPembayaranDipilih)) {
            tampilkanPesan("Transaksi hanya dapat diselesaikan jika pembayaran sudah Lunas.");
            return;
        }
        ubahStatusTransaksi("Selesai");
    }

    @FXML
    private void handleDibatalkan() {
        ubahStatusTransaksi("Dibatalkan");
    }

    //Menyimpan perubahan status transaksi.
    private void ubahStatusTransaksi(String status) {

        if (idTransaksiDipilih == 0) {
            tampilkanPesan("Pilih transaksi terlebih dahulu.");
            return;
        }

        try {
            boolean berhasil = transaksiDAO.updateStatusTransaksi(
                idTransaksiDipilih,
                status
            );

            if (berhasil) {
                tampilkanPesan(
                    "Status transaksi berhasil diubah menjadi "
                    + status + "."
                );

                resetPilihan();
                muatDataTransaksi();

            } else {
                tampilkanPesan("Status transaksi gagal diubah.");
            }

        } catch (SQLException e) {
            tampilkanPesan(
                "Terjadi kesalahan saat mengubah status transaksi."
            );
            e.printStackTrace();
        }
    }

    //Menghapus pilihan transaksi setelah perubahan berhasil.
    private void resetPilihan() {
        idTransaksiDipilih = 0;
        statusPembayaranDipilih = "";
        tabelTransaksi.getSelectionModel().clearSelection();
        if (buktiTransferLabel != null) {
            buktiTransferLabel.setText("Bukti Transfer: -");
        }
        pesanLabel.setText("");
    }

    //Menampilkan pesan informasi kepada Admin.
    private void tampilkanPesan(String pesan) {

        pesanLabel.setText(pesan);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RuangTulis");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}