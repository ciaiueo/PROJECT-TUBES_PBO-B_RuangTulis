package com.ruangtulis.controller;

import java.sql.SQLException;

import com.ruangtulis.dao.PelangganDAO;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

//Class PelangganController mengatur halaman data pelanggan.
public class PelangganController {

    @FXML
    private TableView<String[]> tabelPelanggan;

    @FXML
    private TableColumn<String[], String> kolomId;

    @FXML
    private TableColumn<String[], String> kolomNama;

    @FXML
    private TableColumn<String[], String> kolomTelepon;

    @FXML
    private TableColumn<String[], String> kolomUsername;

    @FXML
    private TextField namaField;

    @FXML
    private TextField teleponField;

    @FXML
    private Label pesanLabel;

    private PelangganDAO pelangganDAO;
    private ObservableList<String[]> daftarPelanggan;
    private int idPelangganDipilih = 0;

    //Menghubungkan controller dengan PelangganDAO.
    public PelangganController() {
        pelangganDAO = new PelangganDAO();
        daftarPelanggan = FXCollections.observableArrayList();
    }

    //Menyiapkan tabel dan mengambil data pelanggan.
    @FXML
    public void initialize() {

        kolomId.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[0])
        );

        kolomNama.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[2])
        );

        kolomTelepon.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()[3] == null
                    ? "-"
                    : data.getValue()[3]
            )
        );

        kolomUsername.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue()[4])
        );

        tabelPelanggan.setItems(daftarPelanggan);

        muatDataPelanggan();

        tabelPelanggan.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, lama, baru) -> {

                if (baru != null) {
                    tampilkanDataForm(baru);
                }
            });
    }

    //Mengambil seluruh data pelanggan dari database.
    @FXML
    private void muatDataPelanggan() {

        try {
            daftarPelanggan.setAll(
                pelangganDAO.getSemuaPelanggan()
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil data pelanggan.");
            e.printStackTrace();
        }
    }

    //Menampilkan data pelanggan yang dipilih.
    private void tampilkanDataForm(String[] data) {

        idPelangganDipilih = Integer.parseInt(data[0]);

        namaField.setText(data[2]);

        teleponField.setText(
            data[3] == null ? "" : data[3]
        );

        pesanLabel.setText(
            "Pelanggan dipilih: " + data[2]
        );
    }

    //Menyimpan perubahan data pelanggan.
    @FXML
    private void handleSimpan() {

        if (idPelangganDipilih == 0) {
            tampilkanPesan("Pilih pelanggan terlebih dahulu.");
            return;
        }

        String nama = namaField.getText().trim();
        String telepon = teleponField.getText().trim();

        if (nama.isEmpty()) {
            tampilkanPesan("Nama pelanggan wajib diisi.");
            return;
        }

        try {
            boolean berhasil = pelangganDAO.updatePelanggan(
                idPelangganDipilih,
                nama,
                telepon.isEmpty() ? null : telepon
            );

            if (berhasil) {
                tampilkanPesan(
                    "Data pelanggan berhasil diperbarui."
                );

                handleReset();
                muatDataPelanggan();

            } else {
                tampilkanPesan(
                    "Data pelanggan gagal diperbarui."
                );
            }

        } catch (SQLException e) {
            tampilkanPesan(
                "Terjadi kesalahan saat memperbarui pelanggan."
            );
            e.printStackTrace();
        }
    }

    //Mengosongkan form dan membatalkan pilihan tabel.
    @FXML
    private void handleReset() {

        idPelangganDipilih = 0;

        namaField.clear();
        teleponField.clear();

        tabelPelanggan.getSelectionModel().clearSelection();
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