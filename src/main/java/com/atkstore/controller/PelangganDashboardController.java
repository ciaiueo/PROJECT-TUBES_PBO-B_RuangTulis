package com.atkstore.controller;

import com.atkstore.model.Keranjang;
import com.atkstore.model.Pelanggan;
import com.atkstore.service.KeranjangService;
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
 * Controller shell utama Dashboard Pelanggan dengan navigasi sidebar.
 */
public class PelangganDashboardController {

    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private StackPane contentPane;

    @FXML private Button navKatalog;
    @FXML private Button navKeranjang;
    @FXML private Button navRiwayat;

    private final KeranjangService keranjangService = new KeranjangService();
    private List<Button> navButtons;

    @FXML
    public void initialize() {
        if (!SessionManager.isPelanggan()) {
            javafx.application.Platform.runLater(() -> {
                AlertUtil.showError("Akses Ditolak", "Halaman ini hanya dapat diakses oleh Pelanggan.");
                handleLogout();
            });
            return;
        }
        Pelanggan pel = SessionManager.getPelanggan();
        userNameLabel.setText(pel.getNamaPelanggan());
        userRoleLabel.setText(pel.getRoleLabel());

        navButtons = List.of(navKatalog, navKeranjang, navRiwayat);
        refreshCartBadge();
        showKatalog();
    }

    public void refreshCartBadge() {
        try {
            Pelanggan pel = SessionManager.getPelanggan();
            Keranjang k = keranjangService.getOrCreateKeranjang(pel.getIdPelanggan());
            pel.setKeranjang(k);
            int count = k.getTotalJumlahBarang();
            navKeranjang.setText(count > 0 ? "Keranjang Belanja (" + count + ")" : "Keranjang Belanja");
        } catch (Exception ignored) {
            navKeranjang.setText("Keranjang Belanja");
        }
    }

    @FXML
    public void showKatalog() {
        setActiveNav(navKatalog);
        KatalogController ctrl = loadView("/com/atkstore/fxml/katalog_barang.fxml");
        if (ctrl != null) {
            ctrl.setParentController(this);
        }
    }

    @FXML
    public void showKeranjang() {
        setActiveNav(navKeranjang);
        KeranjangController ctrl = loadView("/com/atkstore/fxml/keranjang_belanja.fxml");
        if (ctrl != null) {
            ctrl.setParentController(this);
        }
    }

    @FXML
    public void showRiwayat() {
        setActiveNav(navRiwayat);
        loadView("/com/atkstore/fxml/riwayat_transaksi.fxml");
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
