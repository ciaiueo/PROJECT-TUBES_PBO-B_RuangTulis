package com.atkstore.controller;

import com.atkstore.model.Pelanggan;
import com.atkstore.service.AuthService;
import com.atkstore.service.PelangganService;
import com.atkstore.util.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller Data Pelanggan untuk Admin.
 */
public class DataPelangganController {

    @FXML private TextField searchField;
    @FXML private TableView<Pelanggan> pelangganTable;
    @FXML private TableColumn<Pelanggan, Number> colId;
    @FXML private TableColumn<Pelanggan, String> colNama;
    @FXML private TableColumn<Pelanggan, String> colUsername;
    @FXML private TableColumn<Pelanggan, String> colTelp;

    @FXML private TextField namaField;
    @FXML private TextField telpField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private final PelangganService pelangganService = new PelangganService();
    private final AuthService authService = new AuthService();
    private Pelanggan selectedPelanggan;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdPelanggan()));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colUsername.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colTelp.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNoTelepon() != null ? c.getValue().getNoTelepon() : "-"));

        pelangganTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedPelanggan = newVal;
                namaField.setText(newVal.getNamaPelanggan());
                telpField.setText(newVal.getNoTelepon() != null ? newVal.getNoTelepon() : "");
                usernameField.setText(newVal.getUsername());
                passwordField.clear();
            }
        });

        loadData("");
    }

    @FXML
    private void handleSearch() {
        loadData(searchField.getText());
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        loadData("");
    }

    @FXML
    private void handleTambah() {
        try {
            authService.registerPelanggan(
                    namaField.getText(),
                    usernameField.getText(),
                    passwordField.getText(),
                    telpField.getText()
            );
            AlertUtil.showInfo("Berhasil", "Pelanggan baru berhasil ditambahkan.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Menambah Pelanggan", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedPelanggan == null) {
            AlertUtil.showWarning("Pilih Pelanggan", "Silakan pilih pelanggan dari tabel.");
            return;
        }
        try {
            selectedPelanggan.setNamaPelanggan(namaField.getText().trim());
            selectedPelanggan.setNoTelepon(telpField.getText().trim());
            selectedPelanggan.setUsername(usernameField.getText().trim());
            pelangganService.updatePelanggan(selectedPelanggan, passwordField.getText());
            AlertUtil.showInfo("Berhasil", "Data pelanggan berhasil diperbarui.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Memperbarui Pelanggan", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedPelanggan == null) {
            AlertUtil.showWarning("Pilih Pelanggan", "Silakan pilih pelanggan yang ingin dihapus.");
            return;
        }
        if (!AlertUtil.confirm("Konfirmasi Hapus",
                "Yakin ingin menghapus akun pelanggan '" + selectedPelanggan.getNamaPelanggan() + "'?")) {
            return;
        }
        try {
            pelangganService.deletePelanggan(selectedPelanggan.getIdUser());
            AlertUtil.showInfo("Berhasil", "Data pelanggan berhasil dihapus.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Menghapus Pelanggan", e.getMessage());
        }
    }

    @FXML
    private void clearForm() {
        selectedPelanggan = null;
        pelangganTable.getSelectionModel().clearSelection();
        namaField.clear();
        telpField.clear();
        usernameField.clear();
        passwordField.clear();
    }

    private void loadData(String keyword) {
        try {
            List<Pelanggan> list = pelangganService.search(keyword);
            pelangganTable.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat data pelanggan: " + e.getMessage());
        }
    }
}
