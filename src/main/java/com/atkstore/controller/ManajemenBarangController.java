package com.atkstore.controller;

import com.atkstore.database.DatabaseConfig;
import com.atkstore.model.Barang;
import com.atkstore.service.BarangService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.FormatUtil;
import com.atkstore.util.ImageUtil;
import com.atkstore.util.ViewManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.SQLException;
import java.util.List;

/**
 * Controller untuk Manajemen Barang dan Manajemen Stok (Admin).
 */
public class ManajemenBarangController {

    @FXML private Label pageTitleLabel;
    @FXML private Label pageSubtitleLabel;
    @FXML private Label formTitleLabel;
    @FXML private TextField searchField;

    @FXML private TableView<Barang> barangTable;
    @FXML private TableColumn<Barang, Number> colId;
    @FXML private TableColumn<Barang, String> colNama;
    @FXML private TableColumn<Barang, String> colHarga;
    @FXML private TableColumn<Barang, Number> colStok;
    @FXML private TableColumn<Barang, String> colGambar;

    @FXML private ImageView previewImage;
    @FXML private Label noImageLabel;
    @FXML private TextField namaField;
    @FXML private TextField hargaField;
    @FXML private TextField stokField;
    @FXML private TextField gambarField;
    @FXML private VBox gambarBox;
    @FXML private HBox crudButtonsBox;
    @FXML private HBox crudSecondaryBox;
    @FXML private Button updateStokButton;

    private final BarangService barangService = new BarangService();
    private Barang selectedBarang;
    private boolean stokOnlyMode = false;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdBarang()));
        colNama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNamaBarang()));
        colHarga.setCellValueFactory(c -> new SimpleStringProperty(FormatUtil.formatRupiah(c.getValue().getHarga())));
        colStok.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStok()));
        colGambar.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getGambar() != null ? c.getValue().getGambar() : "-"));

        barangTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });

        gambarField.textProperty().addListener((obs, oldVal, newVal) -> updatePreview(newVal));

        loadData("");
    }

    public void setStokOnlyMode(boolean stokOnly) {
        this.stokOnlyMode = stokOnly;
        if (stokOnly) {
            pageTitleLabel.setText("Manajemen Stok");
            pageSubtitleLabel.setText("Pilih barang pada tabel untuk memperbarui jumlah stok dengan cepat");
            formTitleLabel.setText("Perbarui Stok Barang");
            namaField.setDisable(true);
            hargaField.setDisable(true);
            gambarBox.setVisible(false);
            gambarBox.setManaged(false);
            crudButtonsBox.setVisible(false);
            crudButtonsBox.setManaged(false);
            crudSecondaryBox.setVisible(false);
            crudSecondaryBox.setManaged(false);
            updateStokButton.setVisible(true);
            updateStokButton.setManaged(true);
        } else {
            pageTitleLabel.setText("Manajemen Barang");
            pageSubtitleLabel.setText("Kelola daftar alat tulis kantor, harga, stok, dan gambar produk");
            formTitleLabel.setText("Detail Barang");
            namaField.setDisable(false);
            hargaField.setDisable(false);
            gambarBox.setVisible(true);
            gambarBox.setManaged(true);
            crudButtonsBox.setVisible(true);
            crudButtonsBox.setManaged(true);
            crudSecondaryBox.setVisible(true);
            crudSecondaryBox.setManaged(true);
            updateStokButton.setVisible(false);
            updateStokButton.setManaged(false);
        }
    }

    @FXML
    private void handleSearch() {
        loadData(searchField.getText());
    }

    @FXML
    private void handleResetSearch() {
        searchField.clear();
        loadData("");
    }

    @FXML
    private void handleChooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Gambar Barang");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );
        File file = chooser.showOpenDialog(ViewManager.getPrimaryStage());
        if (file != null) {
            try {
                String savedPath = ImageUtil.copyToDirectory(file, DatabaseConfig.PRODUCT_IMAGE_DIR);
                gambarField.setText(savedPath);
                updatePreview(savedPath);
            } catch (Exception e) {
                AlertUtil.showError("Gagal Menyimpan Gambar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleTambah() {
        try {
            Barang b = buildBarangFromForm(0);
            barangService.insert(b);
            AlertUtil.showInfo("Berhasil", "Barang '" + b.getNamaBarang() + "' berhasil ditambahkan.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Menambah Barang", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedBarang == null) {
            AlertUtil.showWarning("Pilih Barang", "Silakan pilih barang yang ingin diubah dari tabel.");
            return;
        }
        try {
            Barang b = buildBarangFromForm(selectedBarang.getIdBarang());
            barangService.update(b);
            AlertUtil.showInfo("Berhasil", "Data barang '" + b.getNamaBarang() + "' berhasil diperbarui.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Mengubah Barang", e.getMessage());
        }
    }

    @FXML
    private void handleUpdateStokOnly() {
        if (selectedBarang == null) {
            AlertUtil.showWarning("Pilih Barang", "Silakan pilih barang yang ingin diperbarui stoknya.");
            return;
        }
        try {
            int stokBaru = Integer.parseInt(stokField.getText().trim());
            if (stokBaru < 0) {
                throw new IllegalArgumentException("Stok tidak boleh negatif.");
            }
            barangService.updateStok(selectedBarang.getIdBarang(), stokBaru);
            AlertUtil.showInfo("Berhasil", "Stok '" + selectedBarang.getNamaBarang() + "' diperbarui menjadi " + stokBaru + ".");
            loadData(searchField.getText());
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Tidak Valid", "Stok harus berupa angka bulat.");
        } catch (Exception e) {
            AlertUtil.showError("Gagal Memperbarui Stok", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedBarang == null) {
            AlertUtil.showWarning("Pilih Barang", "Silakan pilih barang yang ingin dihapus.");
            return;
        }
        if (!AlertUtil.confirm("Konfirmasi Hapus",
                "Yakin ingin menghapus barang '" + selectedBarang.getNamaBarang() + "'?")) {
            return;
        }
        try {
            barangService.delete(selectedBarang.getIdBarang());
            AlertUtil.showInfo("Berhasil", "Barang berhasil dihapus.");
            clearForm();
            loadData(searchField.getText());
        } catch (Exception e) {
            AlertUtil.showError("Gagal Menghapus Barang", e.getMessage());
        }
    }

    @FXML
    private void clearForm() {
        selectedBarang = null;
        barangTable.getSelectionModel().clearSelection();
        namaField.clear();
        hargaField.clear();
        stokField.clear();
        gambarField.clear();
        updatePreview(null);
    }

    private void loadData(String keyword) {
        try {
            List<Barang> list = barangService.searchByName(keyword);
            barangTable.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            AlertUtil.showError("Error Database", "Gagal memuat data barang: " + e.getMessage());
        }
    }

    private void populateForm(Barang b) {
        this.selectedBarang = b;
        namaField.setText(b.getNamaBarang());
        hargaField.setText(String.valueOf((long) b.getHarga()));
        stokField.setText(String.valueOf(b.getStok()));
        gambarField.setText(b.getGambar() != null ? b.getGambar() : "");
        updatePreview(b.getGambar());
    }

    private void updatePreview(String gambarPath) {
        boolean hasInput = gambarPath != null && !gambarPath.isBlank();
        Image img = (hasInput || selectedBarang != null)
                ? ImageUtil.loadProductImage(gambarPath)
                : ImageUtil.loadImage(gambarPath);
        if (img != null) {
            previewImage.setImage(img);
            noImageLabel.setVisible(false);
        } else {
            previewImage.setImage(null);
            noImageLabel.setVisible(true);
        }
    }

    private Barang buildBarangFromForm(int idBarang) {
        String nama = namaField.getText();
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama barang tidak boleh kosong.");
        }
        double harga;
        int stok;
        try {
            harga = Double.parseDouble(hargaField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka yang valid.");
        }
        try {
            stok = Integer.parseInt(stokField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat yang valid.");
        }
        String gambar = gambarField.getText() != null && !gambarField.getText().isBlank()
                ? gambarField.getText().trim()
                : null;
        return new Barang(idBarang, nama.trim(), harga, stok, gambar);
    }
}
