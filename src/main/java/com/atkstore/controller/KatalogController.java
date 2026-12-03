package com.atkstore.controller;

import com.atkstore.model.Barang;
import com.atkstore.model.Pelanggan;
import com.atkstore.service.BarangService;
import com.atkstore.service.KeranjangService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.ImageUtil;
import com.atkstore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller Katalog Barang untuk Pelanggan.
 */
public class KatalogController {

    @FXML private TextField searchField;
    @FXML private FlowPane catalogFlow;

    private final BarangService barangService = new BarangService();
    private final KeranjangService keranjangService = new KeranjangService();
    private PelangganDashboardController parentController;

    public void setParentController(PelangganDashboardController parentController) {
        this.parentController = parentController;
    }

    @FXML
    public void initialize() {
        searchField.setOnAction(e -> handleSearch());
        loadCatalog("");
    }

    @FXML
    private void handleSearch() {
        loadCatalog(searchField.getText());
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        loadCatalog("");
    }

    private void loadCatalog(String keyword) {
        catalogFlow.getChildren().clear();
        try {
            List<Barang> list = barangService.searchByName(keyword);
            if (list.isEmpty()) {
                Label empty = new Label("Barang tidak ditemukan.");
                empty.getStyleClass().add("page-subtitle");
                catalogFlow.getChildren().add(empty);
                return;
            }
            for (Barang b : list) {
                catalogFlow.getChildren().add(createProductCard(b));
            }
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat katalog barang: " + e.getMessage());
        }
    }

    private VBox createProductCard(Barang barang) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPrefWidth(225);
        card.setMinWidth(215);
        card.setPadding(new Insets(14));

        StackPane imgBox = new StackPane();
        imgBox.setPrefHeight(105);
        imgBox.setStyle("-fx-background-color: #F4F7FA; -fx-background-radius: 8;");
        Image img = ImageUtil.loadProductImage(barang.getGambar());
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(160);
            iv.setFitHeight(95);
            iv.setPreserveRatio(true);
            imgBox.getChildren().add(iv);
        } else {
            Label placeholder = new Label("ATK");
            placeholder.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #8BA4BA;");
            imgBox.getChildren().add(placeholder);
        }

        Label namaLabel = new Label(barang.getNamaBarang());
        namaLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E2D3D;");
        namaLabel.setWrapText(true);
        namaLabel.setMinHeight(36);

        Label hargaLabel = new Label(FormatUtil.formatRupiah(barang.getHarga()));
        hargaLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #5B7C99;");

        Label stokLabel = new Label(barang.getStok() > 0 ? "Stok: " + barang.getStok() : "Stok Habis");
        stokLabel.setStyle(barang.getStok() > 0
                ? "-fx-font-size: 12px; -fx-text-fill: #2E7D5B;"
                : "-fx-font-size: 12px; -fx-text-fill: #C0392B; -fx-font-weight: bold;");

        Spinner<Integer> qtySpinner = new Spinner<>(1, Math.max(1, barang.getStok()), 1);
        qtySpinner.setPrefWidth(70);
        qtySpinner.setMinWidth(65);
        qtySpinner.setDisable(barang.getStok() <= 0);

        Button addBtn = new Button("+ Keranjang");
        addBtn.getStyleClass().addAll("btn-primary", "btn-sm");
        addBtn.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        addBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        addBtn.setDisable(barang.getStok() <= 0);

        addBtn.setOnAction(e -> {
            try {
                Pelanggan pel = SessionManager.getPelanggan();
                int qty = qtySpinner.getValue();
                keranjangService.tambahKeKeranjang(pel.getIdPelanggan(), barang.getIdBarang(), qty);
                if (parentController != null) {
                    parentController.refreshCartBadge();
                }
                AlertUtil.showInfo("Ditambahkan",
                        qty + "x " + barang.getNamaBarang() + " berhasil dimasukkan ke keranjang.");
            } catch (Exception ex) {
                AlertUtil.showError("Gagal Menambahkan", ex.getMessage());
            }
        });

        HBox actionRow = new HBox(8, qtySpinner, addBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(imgBox, namaLabel, hargaLabel, stokLabel, actionRow);
        return card;
    }
}
