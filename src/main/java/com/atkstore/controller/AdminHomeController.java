package com.atkstore.controller;

import com.atkstore.model.Transaksi;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller halaman utama Dashboard Admin (ringkasan & transaksi terbaru).
 */
public class AdminHomeController {

    @FXML private Label jmlBarangLabel;
    @FXML private Label jmlPelangganLabel;
    @FXML private Label jmlTransaksiLabel;
    @FXML private Label totalPenjualanLabel;

    @FXML private TableView<Transaksi> recentTable;
    @FXML private TableColumn<Transaksi, String> colNo;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colPelanggan;
    @FXML private TableColumn<Transaksi, String> colMetode;
    @FXML private TableColumn<Transaksi, String> colTotal;
    @FXML private TableColumn<Transaksi, String> colStatusBayar;
    @FXML private TableColumn<Transaksi, String> colStatusTrx;

    private final TransaksiService transaksiService = new TransaksiService();

    @FXML
    public void initialize() {
        colNo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomorTransaksi()));
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatDateTime(c.getValue().getTanggal())));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colMetode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotal())));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusPembayaranTampil()));
        colStatusTrx.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusTransaksi()));

        loadData();
    }

    @FXML
    public void loadData() {
        try {
            TransaksiService.DashboardSummary summary = transaksiService.getDashboardSummary();
            jmlBarangLabel.setText(String.valueOf(summary.jumlahBarang));
            jmlPelangganLabel.setText(String.valueOf(summary.jumlahPelanggan));
            jmlTransaksiLabel.setText(String.valueOf(summary.jumlahTransaksi));
            totalPenjualanLabel.setText(FormatUtil.formatRupiah(summary.totalPenjualan));

            List<Transaksi> recent = transaksiService.findRecent(10);
            recentTable.setItems(FXCollections.observableArrayList(recent));
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat ringkasan dashboard: " + e.getMessage());
        }
    }
}
