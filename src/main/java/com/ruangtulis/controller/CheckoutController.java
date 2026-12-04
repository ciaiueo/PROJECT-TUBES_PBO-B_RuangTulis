package com.ruangtulis.controller;

import java.io.File;
import java.sql.SQLException;

import com.ruangtulis.dao.KeranjangDAO;
import com.ruangtulis.dao.TransaksiDAO;
import com.ruangtulis.model.Keranjang;
import com.ruangtulis.model.Pelanggan;
import com.ruangtulis.model.Pembayaran;
import com.ruangtulis.model.PembayaranTransfer;
import com.ruangtulis.model.PembayaranTunai;
import com.ruangtulis.util.Session;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

//Class CheckoutController mengatur proses checkout pelanggan.
public class CheckoutController {

    @FXML
    private Label totalLabel;

    @FXML
    private ComboBox<String> metodeComboBox;

    @FXML
    private TextField uangDiterimaField;

    @FXML
    private TextField buktiTransferField;

    @FXML
    private Label kembalianLabel;

    @FXML
    private Label pesanLabel;

    private KeranjangDAO keranjangDAO;
    private TransaksiDAO transaksiDAO;

    private Keranjang keranjang;
    private double totalBelanja = 0;

    public CheckoutController() {
        keranjangDAO = new KeranjangDAO();
        transaksiDAO = new TransaksiDAO();
    }

    @FXML
    public void initialize() {

        metodeComboBox.setItems(
            FXCollections.observableArrayList(
                "Tunai",
                "Transfer"
            )
        );

        metodeComboBox.setValue("Tunai");

        metodeComboBox.setOnAction(event ->
            aturTampilanPembayaran()
        );

        muatDataCheckout();
        aturTampilanPembayaran();
    }

    //Mengambil isi keranjang dan menghitung total belanja.
    private void muatDataCheckout() {

        try {
            if (!(Session.getUserLogin() instanceof Pelanggan pelanggan)) {
                tampilkanPesan("Silakan login sebagai pelanggan.");
                return;
            }

            keranjang = keranjangDAO.getKeranjang(
                pelanggan.getIdPelanggan()
            );

            if (keranjang == null || keranjang.getDaftarBarang().isEmpty()) {
                pesanLabel.setText("Keranjang masih kosong.");
                return;
            }

            totalBelanja = keranjang.hitungTotal();

            totalLabel.setText(
                String.format("Rp %,.0f", totalBelanja)
            );

        } catch (SQLException e) {
            tampilkanPesan("Gagal mengambil data checkout.");
            e.printStackTrace();
        }
    }

    //Mengatur input sesuai metode pembayaran.
    private void aturTampilanPembayaran() {

        String metode = metodeComboBox.getValue();

        boolean pembayaranTunai = "Tunai".equals(metode);

        uangDiterimaField.setDisable(!pembayaranTunai);
        buktiTransferField.setDisable(pembayaranTunai);
    }

    //Memilih file bukti transfer dari komputer.
    @FXML
    private void handlePilihBukti() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Pilih Bukti Transfer");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "File Gambar",
                "*.png",
                "*.jpg",
                "*.jpeg"
            )
        );

        Stage stage = (Stage) totalLabel.getScene().getWindow();

        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            buktiTransferField.setText(file.getAbsolutePath());
        }
    }

    //Memproses pembayaran berdasarkan metode yang dipilih.
    @FXML
    private void handleBayar() {

        if (keranjang == null || keranjang.getDaftarBarang().isEmpty()) {
            tampilkanPesan("Keranjang masih kosong.");
            return;
        }

        if (!(Session.getUserLogin() instanceof Pelanggan pelanggan)) {
            tampilkanPesan("Silakan login sebagai pelanggan.");
            return;
        }

        String metode = metodeComboBox.getValue();

        if (metode == null) {
            tampilkanPesan("Pilih metode pembayaran.");
            return;
        }

        try {
            boolean berhasil;

            if ("Tunai".equals(metode)) {
                berhasil = prosesTunai(pelanggan);
            } else if ("Transfer".equals(metode)) {
                berhasil = prosesTransfer(pelanggan);
            } else {
                tampilkanPesan("Metode pembayaran tidak valid.");
                return;
            }

            if (berhasil) {

                keranjangDAO.kosongkanKeranjang(
                    keranjang.getIdKeranjang()
                );

                if ("Tunai".equals(metode)) {
                    tampilkanPesan(
                        "Pembayaran tunai berhasil! " + kembalianLabel.getText()
                    );
                } else {
                    tampilkanPesan(
                        "Pesanan transfer berhasil dikirim! Menunggu verifikasi admin."
                    );
                }

                //Membuka halaman riwayat tanpa menghilangkan sidebar.
                LayoutController.tampilkanHalaman("riwayat.fxml");
            }

        } catch (NumberFormatException e) {
            tampilkanPesan("Uang yang dibayarkan harus berupa angka.");

        } catch (SQLException e) {
            tampilkanPesan("Terjadi kesalahan saat menyimpan transaksi.");
            e.printStackTrace();
        }
    }

    //Memproses pembayaran tunai.
    private boolean prosesTunai(Pelanggan pelanggan)
            throws SQLException {

        String uangText = uangDiterimaField.getText().trim();

        if (uangText.isEmpty()) {
            tampilkanPesan("Masukkan jumlah uang yang dibayarkan.");
            return false;
        }

        double uangDiterima = Double.parseDouble(uangText);

        if (!Double.isFinite(uangDiterima) || uangDiterima < 0) {
            tampilkanPesan("Jumlah uang yang dimasukkan tidak valid.");
            return false;
        }

        // MATERI OOP 5: INTERFACE
        // Referensi bertipe interface Pembayaran diisi dengan objek PembayaranTunai.
        Pembayaran pembayaran =
            new PembayaranTunai(uangDiterima);

        // MATERI OOP 4: POLYMORPHISM
        // Method prosesPembayaran() menjalankan logika validasi uang milik PembayaranTunai.
        if (!pembayaran.prosesPembayaran(totalBelanja)) {
            tampilkanPesan("Uang yang dibayarkan masih kurang.");
            return false;
        }

        int idTransaksi = transaksiDAO.simpanTransaksi(
            pelanggan.getIdPelanggan(),
            null,
            pembayaran.getNamaMetode(),
            uangDiterima,
            null,
            keranjang.getDaftarBarang()
        );

        boolean berhasil = idTransaksi > 0;

        if (berhasil) {

            PembayaranTunai tunai =
                (PembayaranTunai) pembayaran;

            kembalianLabel.setText(
                String.format(
                    "Kembalian: Rp %,.0f",
                    tunai.getKembalian()
                )
            );
        }

        return berhasil;
    }

    //Memproses pembayaran transfer.
    private boolean prosesTransfer(Pelanggan pelanggan)
            throws SQLException {

        String bukti = buktiTransferField.getText().trim();

        if (bukti.isEmpty()) {
            tampilkanPesan("Pilih bukti transfer terlebih dahulu.");
            return false;
        }

        File fileBukti = new File(bukti);

        if (!fileBukti.exists() || !fileBukti.isFile()) {
            tampilkanPesan("File bukti transfer tidak ditemukan.");
            return false;
        }

        //INTERFACE - Referensi bertipe interface Pembayaran diisi dengan objek PembayaranTransfer.
        Pembayaran pembayaran =
            new PembayaranTransfer(bukti);

        //POLYMORPHISM - Method prosesPembayaran() menjalankan logika cek bukti transfer milik PembayaranTransfer.
        if (!pembayaran.prosesPembayaran(totalBelanja)) {
            tampilkanPesan("Bukti transfer belum diisi.");
            return false;
        }

        int idTransaksi = transaksiDAO.simpanTransaksi(
            pelanggan.getIdPelanggan(),
            null,
            pembayaran.getNamaMetode(),
            0,
            bukti,
            keranjang.getDaftarBarang()
        );

        return idTransaksi > 0;
    }

    //Menampilkan pesan informasi kepada pelanggan.
    private void tampilkanPesan(String pesan) {

        pesanLabel.setText(pesan);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RuangTulis");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}