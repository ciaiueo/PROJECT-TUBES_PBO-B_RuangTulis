package com.atkstore.controller;

import com.atkstore.database.DatabaseConfig;
import com.atkstore.model.DetailKeranjang;
import com.atkstore.model.Keranjang;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.Pembayaran;
import com.atkstore.model.PembayaranTransfer;
import com.atkstore.model.PembayaranTunai;
import com.atkstore.model.Transaksi;
import com.atkstore.service.KeranjangService;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.ImageUtil;
import com.atkstore.util.SessionManager;
import com.atkstore.util.ViewManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;

/**
 * Controller Keranjang Belanja & Checkout Pelanggan.
 */
public class KeranjangController {

    @FXML private TableView<DetailKeranjang> cartTable;
    @FXML private TableColumn<DetailKeranjang, String> colNama;
    @FXML private TableColumn<DetailKeranjang, String> colHarga;
    @FXML private TableColumn<DetailKeranjang, Number> colJumlah;
    @FXML private TableColumn<DetailKeranjang, Number> colStok;
    @FXML private TableColumn<DetailKeranjang, String> colSubtotal;

    @FXML private TextField qtyField;
    @FXML private Label totalLabel;

    @FXML private ToggleGroup metodeGroup;
    @FXML private RadioButton radioTunai;
    @FXML private RadioButton radioTransfer;
    @FXML private VBox tunaiInfoBox;
    @FXML private VBox transferBox;
    @FXML private Label rekeningLabel;
    @FXML private TextField buktiField;
    @FXML private Button checkoutButton;

    private final KeranjangService keranjangService = new KeranjangService();
    private final TransaksiService transaksiService = new TransaksiService();
    private PelangganDashboardController parentController;
    private Keranjang currentKeranjang;
    private String uploadedBuktiPath;

    public void setParentController(PelangganDashboardController parentController) {
        this.parentController = parentController;
    }

    @FXML
    public void initialize() {
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBarang()));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHargaSatuan())));
        colJumlah.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getJumlah()));
        colStok.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStokTersedia()));
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().hitungSubtotal())));

        rekeningLabel.setText(PembayaranTransfer.getInfoRekening());

        cartTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                qtyField.setText(String.valueOf(newVal.getJumlah()));
            }
        });

        metodeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean isTransfer = newVal == radioTransfer;
            transferBox.setVisible(isTransfer);
            transferBox.setManaged(isTransfer);
            tunaiInfoBox.setVisible(!isTransfer);
            tunaiInfoBox.setManaged(!isTransfer);
        });

        loadCart();
    }

    @FXML
    public void loadCart() {
        try {
            Pelanggan pel = SessionManager.getPelanggan();
            currentKeranjang = keranjangService.getOrCreateKeranjang(pel.getIdPelanggan());
            pel.setKeranjang(currentKeranjang);

            cartTable.setItems(FXCollections.observableArrayList(currentKeranjang.getItems()));
            totalLabel.setText(FormatUtil.formatRupiah(currentKeranjang.hitungTotal()));
            checkoutButton.setDisable(currentKeranjang.isEmpty());

            if (parentController != null) {
                parentController.refreshCartBadge();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat keranjang: " + e.getMessage());
        }
    }

    @FXML
    private void handleDecreaseQty() {
        DetailKeranjang selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Pilih Item", "Pilih barang di keranjang terlebih dahulu.");
            return;
        }
        int next = selected.getJumlah() - 1;
        if (next <= 0) {
            handleRemoveItem();
            return;
        }
        updateQty(selected.getIdDetailKeranjang(), next);
    }

    @FXML
    private void handleIncreaseQty() {
        DetailKeranjang selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Pilih Item", "Pilih barang di keranjang terlebih dahulu.");
            return;
        }
        updateQty(selected.getIdDetailKeranjang(), selected.getJumlah() + 1);
    }

    @FXML
    private void handleApplyQty() {
        DetailKeranjang selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Pilih Item", "Pilih barang di keranjang terlebih dahulu.");
            return;
        }
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            updateQty(selected.getIdDetailKeranjang(), qty);
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Tidak Valid", "Jumlah harus berupa angka bulat.");
        }
    }

    @FXML
    private void handleRemoveItem() {
        DetailKeranjang selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Pilih Item", "Pilih barang yang ingin dihapus dari keranjang.");
            return;
        }
        try {
            keranjangService.hapusItem(selected.getIdDetailKeranjang());
            qtyField.clear();
            loadCart();
        } catch (SQLException e) {
            AlertUtil.showError("Gagal Menghapus", e.getMessage());
        }
    }

    @FXML
    private void handleChooseBukti() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Bukti Transfer");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );
        File file = chooser.showOpenDialog(ViewManager.getPrimaryStage());
        if (file != null) {
            try {
                uploadedBuktiPath = ImageUtil.copyToDirectory(file, DatabaseConfig.UPLOAD_DIR);
                buktiField.setText(uploadedBuktiPath);
            } catch (Exception e) {
                AlertUtil.showError("Gagal Mengunggah", e.getMessage());
            }
        }
    }

    @FXML
    private void handleCheckout() {
        if (currentKeranjang == null || currentKeranjang.isEmpty()) {
            AlertUtil.showWarning("Keranjang Kosong", "Tambahkan barang ke keranjang terlebih dahulu.");
            return;
        }

        boolean isTransfer = radioTransfer.isSelected();
        if (isTransfer && (uploadedBuktiPath == null || uploadedBuktiPath.isBlank())) {
            AlertUtil.showWarning("Bukti Transfer Diperlukan", "Silakan unggah bukti transfer bank sebelum checkout.");
            return;
        }

        Pembayaran metode = isTransfer ? new PembayaranTransfer() : new PembayaranTunai();
        try {
            Pelanggan pel = SessionManager.getPelanggan();
            Transaksi trx = transaksiService.checkout(pel, metode, uploadedBuktiPath);
            uploadedBuktiPath = null;
            buktiField.clear();
            loadCart();

            AlertUtil.showInfo("Checkout Berhasil",
                    "Transaksi " + trx.getNomorTransaksi() + " berhasil dibuat!\n"
                            + "Total: " + FormatUtil.formatRupiah(trx.getTotal()) + "\n"
                            + "Status: " + trx.getStatusPembayaranTampil());

            if (parentController != null) {
                parentController.showRiwayat();
            }
        } catch (Exception e) {
            AlertUtil.showError("Checkout Gagal", e.getMessage());
        }
    }

    private void updateQty(int idDetailKeranjang, int qty) {
        try {
            keranjangService.ubahJumlah(idDetailKeranjang, qty);
            loadCart();
        } catch (Exception e) {
            AlertUtil.showError("Gagal Mengubah Jumlah", e.getMessage());
        }
    }
}
