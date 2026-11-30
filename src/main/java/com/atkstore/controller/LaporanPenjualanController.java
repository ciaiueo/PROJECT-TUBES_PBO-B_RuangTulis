package com.atkstore.controller;

import com.atkstore.model.Transaksi;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.ViewManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller Laporan Penjualan Admin (filter tanggal, rekap barang, ekspor CSV).
 */
public class LaporanPenjualanController {

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label totalTrxLabel;
    @FXML private Label totalPendapatanLabel;

    @FXML private TableView<Transaksi> trxTable;
    @FXML private TableColumn<Transaksi, String> colNo;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colPelanggan;
    @FXML private TableColumn<Transaksi, String> colMetode;
    @FXML private TableColumn<Transaksi, String> colTotal;
    @FXML private TableColumn<Transaksi, String> colStatus;

    @FXML private TableView<Transaksi.RekapPenjualan> rekapTable;
    @FXML private TableColumn<Transaksi.RekapPenjualan, String> colRekapBarang;
    @FXML private TableColumn<Transaksi.RekapPenjualan, Number> colRekapQty;
    @FXML private TableColumn<Transaksi.RekapPenjualan, String> colRekapNominal;

    private final TransaksiService transaksiService = new TransaksiService();
    private List<Transaksi> currentTransactions;
    private List<Transaksi.RekapPenjualan> currentRekap;

    @FXML
    public void initialize() {
        colNo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomorTransaksi()));
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatDateTime(c.getValue().getTanggal())));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colMetode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotal())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusPembayaranTampil()));

        colRekapBarang.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBarang()));
        colRekapQty.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalTerjual()));
        colRekapNominal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotalPendapatan())));

        loadReport(null, null);
    }

    @FXML
    private void handleFilter() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start != null && end != null && start.isAfter(end)) {
            AlertUtil.showWarning("Filter Tidak Valid", "Tanggal mulai tidak boleh lebih besar dari tanggal akhir.");
            return;
        }
        loadReport(start, end);
    }

    @FXML
    private void handleReset() {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        loadReport(null, null);
    }

    @FXML
    private void handleExportCsv() {
        if (currentTransactions == null || currentTransactions.isEmpty()) {
            AlertUtil.showWarning("Data Kosong", "Tidak ada transaksi untuk diekspor.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan Penjualan CSV");
        chooser.setInitialFileName("laporan_penjualan_ruangtulis.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(ViewManager.getPrimaryStage());
        if (file == null) {
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF'); // BOM UTF-8 agar terbaca rapi di Excel
            writer.write("No Transaksi,Tanggal,Pelanggan,Metode Pembayaran,Status Pembayaran,Status Transaksi,Total");
            writer.newLine();

            for (Transaksi t : currentTransactions) {
                writer.write(String.join(",",
                        FormatUtil.escapeCsv(t.getNomorTransaksi()),
                        FormatUtil.escapeCsv(FormatUtil.formatDateTime(t.getTanggal())),
                        FormatUtil.escapeCsv(t.getNamaPelanggan()),
                        FormatUtil.escapeCsv(t.getMetodePembayaran()),
                        FormatUtil.escapeCsv(t.getStatusPembayaranTampil()),
                        FormatUtil.escapeCsv(t.getStatusTransaksi()),
                        String.valueOf((long) t.getTotal())
                ));
                writer.newLine();
            }
            AlertUtil.showInfo("Ekspor Berhasil", "Laporan berhasil disimpan ke:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Ekspor", "Tidak dapat menyimpan file CSV: " + e.getMessage());
        }
    }

    private void loadReport(LocalDate start, LocalDate end) {
        try {
            currentTransactions = transaksiService.findByDateRange(start, end);
            currentRekap = transaksiService.getRekapPenjualan(start, end);

            trxTable.setItems(FXCollections.observableArrayList(currentTransactions));
            rekapTable.setItems(FXCollections.observableArrayList(currentRekap));

            totalTrxLabel.setText(String.valueOf(currentTransactions.size()));
            double pendapatan = currentTransactions.stream()
                    .filter(t -> "Lunas".equalsIgnoreCase(t.getStatusPembayaran()))
                    .mapToDouble(Transaksi::getTotal)
                    .sum();
            totalPendapatanLabel.setText(FormatUtil.formatRupiah(pendapatan));
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat laporan penjualan: " + e.getMessage());
        }
    }
}
