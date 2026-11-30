package com.atkstore.controller;

import com.atkstore.model.DetailTransaksi;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.Transaksi;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller Riwayat Transaksi Pelanggan.
 */
public class RiwayatTransaksiController {

    @FXML private TableView<Transaksi> riwayatTable;
    @FXML private TableColumn<Transaksi, String> colNo;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colTotal;
    @FXML private TableColumn<Transaksi, String> colMetode;
    @FXML private TableColumn<Transaksi, String> colStatusBayar;
    @FXML private TableColumn<Transaksi, String> colStatusTrx;

    @FXML private Label detailHeaderLabel;
    @FXML private Label detailInfoLabel;
    @FXML private TableView<DetailTransaksi> detailTable;
    @FXML private TableColumn<DetailTransaksi, String> colItemNama;
    @FXML private TableColumn<DetailTransaksi, Number> colItemQty;
    @FXML private TableColumn<DetailTransaksi, String> colItemHarga;
    @FXML private TableColumn<DetailTransaksi, String> colItemSub;

    private final TransaksiService transaksiService = new TransaksiService();

    @FXML
    public void initialize() {
        colNo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomorTransaksi()));
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatDateTime(c.getValue().getTanggal())));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotal())));
        colMetode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusPembayaranTampil()));
        colStatusTrx.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusTransaksi()));

        colItemNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBarang()));
        colItemQty.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));
        colItemHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHargaSatuan())));
        colItemSub.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getSubtotal())));

        riwayatTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                detailHeaderLabel.setText(newVal.getNomorTransaksi() + " • " + FormatUtil.formatRupiah(newVal.getTotal()));
                detailInfoLabel.setText("Tanggal: " + FormatUtil.formatDateTime(newVal.getTanggal())
                        + "\nMetode: " + newVal.getMetodePembayaran()
                        + "\nPembayaran: " + newVal.getStatusPembayaranTampil()
                        + " | Transaksi: " + newVal.getStatusTransaksi());
                detailTable.setItems(FXCollections.observableArrayList(newVal.getDetails()));
            }
        });

        loadData();
    }

    @FXML
    public void loadData() {
        try {
            Pelanggan pel = SessionManager.getPelanggan();
            List<Transaksi> list = transaksiService.findByPelanggan(pel.getIdPelanggan());
            riwayatTable.setItems(FXCollections.observableArrayList(list));
            detailTable.getItems().clear();
            detailHeaderLabel.setText("Pilih transaksi dari tabel");
            detailInfoLabel.setText("Daftar barang dan status akan tampil di sini.");
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat riwayat transaksi: " + e.getMessage());
        }
    }
}
