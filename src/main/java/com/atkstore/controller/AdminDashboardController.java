package com.atkstore.controller;

import com.atkstore.model.User;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.SessionManager;
import com.atkstore.util.ViewManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;

/**
 * Controller shell utama Dashboard Admin dengan navigasi sidebar.
 */
public class AdminDashboardController {

    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private StackPane contentPane;

    @FXML private Button navDashboard;
    @FXML private Button navBarang;
    @FXML private Button navStok;
    @FXML private Button navPelanggan;
    @FXML private Button navTransaksi;
    @FXML private Button navVerifikasi;
    @FXML private Button navLaporan;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        if (!SessionManager.isAdmin()) {
            javafx.application.Platform.runLater(() -> {
                AlertUtil.showError("Akses Ditolak", "Halaman ini hanya dapat diakses oleh Admin.");
                handleLogout();
            });
            return;
        }
        User user = SessionManager.getCurrentUser();
        userNameLabel.setText(user.getNama());
        userRoleLabel.setText(user.getRoleLabel());

        navButtons = List.of(navDashboard, navBarang, navStok, navPelanggan, navTransaksi, navVerifikasi, navLaporan);
        showHome();
    }

    @FXML
    private void showHome() {
        setActiveNav(navDashboard);
        loadView("/com/atkstore/fxml/admin_home.fxml");
    }

    @FXML
    private void showBarang() {
        setActiveNav(navBarang);
        ManajemenBarangController ctrl = loadView("/com/atkstore/fxml/manajemen_barang.fxml");
        if (ctrl != null) {
            ctrl.setStokOnlyMode(false);
        }
    }

    @FXML
    private void showStok() {
        setActiveNav(navStok);
        ManajemenBarangController ctrl = loadView("/com/atkstore/fxml/manajemen_barang.fxml");
        if (ctrl != null) {
            ctrl.setStokOnlyMode(true);
        }
    }

    @FXML
    private void showPelanggan() {
        setActiveNav(navPelanggan);
        loadView("/com/atkstore/fxml/data_pelanggan.fxml");
    }

    @FXML
    private void showTransaksi() {
        setActiveNav(navTransaksi);
        TransaksiAdminController ctrl = loadView("/com/atkstore/fxml/transaksi_admin.fxml");
        if (ctrl != null) {
            ctrl.setVerificationOnlyMode(false);
        }
    }

    @FXML
    private void showVerifikasi() {
        setActiveNav(navVerifikasi);
        TransaksiAdminController ctrl = loadView("/com/atkstore/fxml/transaksi_admin.fxml");
        if (ctrl != null) {
            ctrl.setVerificationOnlyMode(true);
        }
    }

    @FXML
    private void showLaporan() {
        setActiveNav(navLaporan);
        loadView("/com/atkstore/fxml/laporan_penjualan.fxml");
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        try {
            ViewManager.switchScene("/com/atkstore/fxml/login.fxml", "RuangTulis – Stationery & Supplies");
        } catch (IOException e) {
            AlertUtil.showError("Error", "Gagal kembali ke halaman login: " + e.getMessage());
        }
    }

    private void setActiveNav(Button active) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("nav-button-active");
        }
        if (active != null && !active.getStyleClass().contains("nav-button-active")) {
            active.getStyleClass().add("nav-button-active");
        }
    }

    private <T> T loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentPane.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException e) {
            AlertUtil.showError("Gagal Memuat Halaman", "Tidak dapat memuat " + fxmlPath + "\n" + e.getMessage());
            return null;
        }
    }
}
