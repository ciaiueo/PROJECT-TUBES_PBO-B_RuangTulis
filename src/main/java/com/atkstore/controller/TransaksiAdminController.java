package com.atkstore.controller;

import com.atkstore.model.Admin;
import com.atkstore.model.DetailTransaksi;
import com.atkstore.model.Transaksi;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.ImageUtil;
import com.atkstore.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller Data Transaksi & Verifikasi Pembayaran Admin.
 */
public class TransaksiAdminController {

    @FXML private Label pageTitleLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private ComboBox<String> statusFilterCombo;

    @FXML private TableView<Transaksi> transaksiTable;
    @FXML private TableColumn<Transaksi, String> colNo;
    @FXML private TableColumn<Transaksi, String> colTanggal;
    @FXML private TableColumn<Transaksi, String> colPelanggan;
    @FXML private TableColumn<Transaksi, String> colMetode;
    @FXML private TableColumn<Transaksi, String> colTotal;
    @FXML private TableColumn<Transaksi, String> colStatusBayar;
    @FXML private TableColumn<Transaksi, String> colStatusTrx;

    @FXML private Label detailHeaderLabel;
    @FXML private Label detailMetaLabel;
    @FXML private TableView<DetailTransaksi> detailTable;
    @FXML private TableColumn<DetailTransaksi, String> colItemNama;
    @FXML private TableColumn<DetailTransaksi, Number> colItemQty;
    @FXML private TableColumn<DetailTransaksi, String> colItemHarga;
    @FXML private TableColumn<DetailTransaksi, String> colItemSub;

    @FXML private VBox tunaiBox;
    @FXML private TextField uangDiterimaField;
    @FXML private Label kembalianLabel;

    @FXML private VBox transferBox;
    @FXML private Label buktiPathLabel;
    @FXML private ImageView buktiImageView;
    @FXML private Label noBuktiImageLabel;

    @FXML private Label infoSelesaiLabel;

    private final TransaksiService transaksiService = new TransaksiService();
    private Transaksi selectedTransaksi;

    @FXML
    public void initialize() {
        colNo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomorTransaksi()));
        colTanggal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatDateTime(c.getValue().getTanggal())));
        colPelanggan.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaPelanggan()));
        colMetode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodePembayaran()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getTotal())));
        colStatusBayar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusPembayaranTampil()));
        colStatusTrx.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusTransaksi()));

        colItemNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBarang()));
        colItemQty.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));
        colItemHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHargaSatuan())));
        colItemSub.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getSubtotal())));

        statusFilterCombo.setItems(FXCollections.observableArrayList(
                "Semua Status", "Menunggu", "Lunas", "Ditolak"
        ));
        statusFilterCombo.setValue("Semua Status");
        statusFilterCombo.setOnAction(e -> loadData());

        transaksiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showDetail(newVal);
            }
        });

        uangDiterimaField.textProperty().addListener((obs, oldVal, newVal) -> updateKembalianPreview());

        loadData();
    }

    public void setVerificationOnlyMode(boolean verificationOnly) {
        if (verificationOnly) {
            pageTitleLabel.setText("Verifikasi Pembayaran");
            pageSubtitleLabel.setText("Konfirmasi pembayaran Tunai atau verifikasi bukti Transfer Bank pelanggan");
            statusFilterCombo.setValue("Menunggu");
        } else {
            pageTitleLabel.setText("Data Transaksi");
            pageSubtitleLabel.setText("Lihat detail seluruh transaksi dan verifikasi pembayaran pelanggan");
            statusFilterCombo.setValue("Semua Status");
        }
        loadData();
    }

    @FXML
    public void loadData() {
        try {
            List<Transaksi> all = transaksiService.findAll();
            String filter = statusFilterCombo.getValue();
            if (filter != null && !"Semua Status".equals(filter)) {
                all = all.stream()
                        .filter(t -> filter.equalsIgnoreCase(t.getStatusPembayaran()))
                        .collect(Collectors.toList());
            }
            transaksiTable.setItems(FXCollections.observableArrayList(all));
            clearDetail();
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat data transaksi: " + e.getMessage());
        }
    }

    @FXML
    private void handleKonfirmasiTunai() {
        if (selectedTransaksi == null) {
            return;
        }
        try {
            double uang = Double.parseDouble(uangDiterimaField.getText().trim());
            Admin admin = SessionManager.getAdmin();
            Transaksi updated = transaksiService.konfirmasiPembayaranTunai(selectedTransaksi.getIdTransaksi(), admin, uang);
            String catatan = admin.buatCatatanVerifikasi(updated.getIdTransaksi(), true,
                    "Tunai, Kembalian " + FormatUtil.formatRupiah(updated.getKembalian()));
            AlertUtil.showInfo("Pembayaran Dikonfirmasi", catatan);
            loadData();
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Tidak Valid", "Masukkan nominal uang yang diterima dalam angka.");
        } catch (Exception e) {
            AlertUtil.showError("Gagal Konfirmasi", e.getMessage());
        }
    }

    @FXML
    private void handleTerimaTransfer() {
        verifikasiTransfer(true);
    }

    @FXML
    private void handleTolakTransfer() {
        if (selectedTransaksi == null) {
            return;
        }
        if (!AlertUtil.confirm("Tolak Pembayaran",
                "Tolak pembayaran transfer untuk " + selectedTransaksi.getNomorTransaksi()
                        + "?\nStok barang akan dikembalikan otomatis.")) {
            return;
        }
        verifikasiTransfer(false);
    }

    private void verifikasiTransfer(boolean diterima) {
        if (selectedTransaksi == null) {
            return;
        }
        try {
            Admin admin = SessionManager.getAdmin();
            transaksiService.verifikasiPembayaranTransfer(selectedTransaksi.getIdTransaksi(), admin, diterima);
            AlertUtil.showInfo("Verifikasi Selesai", admin.buatCatatanVerifikasi(selectedTransaksi.getIdTransaksi(), diterima));
            loadData();
        } catch (Exception e) {
            AlertUtil.showError("Gagal Verifikasi", e.getMessage());
        }
    }

    private void showDetail(Transaksi trx) {
        this.selectedTransaksi = trx;
        detailHeaderLabel.setText(trx.getNomorTransaksi() + " • " + FormatUtil.formatRupiah(trx.getTotal()));
        detailMetaLabel.setText("Pelanggan: " + trx.getNamaPelanggan()
                + "\nTanggal: " + FormatUtil.formatDateTime(trx.getTanggal())
                + "\nMetode: " + trx.getMetodePembayaran()
                + " | Pembayaran: " + trx.getStatusPembayaranTampil()
                + "\nAdmin: " + trx.getNamaAdmin());

        detailTable.setItems(FXCollections.observableArrayList(trx.getDetails()));

        setPaneVisible(tunaiBox, false);
        setPaneVisible(transferBox, false);
        setPaneVisible(infoSelesaiLabel, false);

        if ("Menunggu".equalsIgnoreCase(trx.getStatusPembayaran())) {
            if ("Tunai".equalsIgnoreCase(trx.getMetodePembayaran())) {
                uangDiterimaField.clear();
                kembalianLabel.setText("Rp 0");
                setPaneVisible(tunaiBox, true);
            } else {
                String bukti = trx.getBuktiTransfer();
                buktiPathLabel.setText("File: " + (bukti != null ? bukti : "-"));
                Image img = ImageUtil.loadImage(bukti);
                if (img != null) {
                    buktiImageView.setImage(img);
                    noBuktiImageLabel.setVisible(false);
                } else {
                    buktiImageView.setImage(null);
                    noBuktiImageLabel.setVisible(true);
                }
                setPaneVisible(transferBox, true);
            }
        } else {
            String info = "Status: " + trx.getStatusPembayaranTampil() + " (" + trx.getStatusTransaksi() + ")";
            if ("Tunai".equalsIgnoreCase(trx.getMetodePembayaran()) && "Lunas".equalsIgnoreCase(trx.getStatusPembayaran())) {
                info += "\nBayar: " + FormatUtil.formatRupiah(trx.getBayar())
                        + " | Kembalian: " + FormatUtil.formatRupiah(trx.getKembalian());
            }
            infoSelesaiLabel.setText(info);
            setPaneVisible(infoSelesaiLabel, true);
        }
    }

    private void updateKembalianPreview() {
        if (selectedTransaksi == null) {
            return;
        }
        try {
            double uang = Double.parseDouble(uangDiterimaField.getText().trim());
            double kembali = uang - selectedTransaksi.getTotal();
            if (kembali >= 0) {
                kembalianLabel.setText(FormatUtil.formatRupiah(kembali));
            } else {
                kembalianLabel.setText("Kurang " + FormatUtil.formatRupiah(Math.abs(kembali)));
            }
        } catch (NumberFormatException e) {
            kembalianLabel.setText("Rp 0");
        }
    }

    private void clearDetail() {
        selectedTransaksi = null;
        detailHeaderLabel.setText("Pilih transaksi dari tabel");
        detailMetaLabel.setText("Detail pelanggan dan status akan tampil di sini.");
        detailTable.getItems().clear();
        setPaneVisible(tunaiBox, false);
        setPaneVisible(transferBox, false);
        setPaneVisible(infoSelesaiLabel, false);
    }

    private void setPaneVisible(javafx.scene.Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
