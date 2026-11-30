package com.atkstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitas Transaksi sesuai tabel `transaksi`.
 * Menerapkan:
 * - Association dengan Pelanggan, Admin, dan DetailTransaksi (One-to-Many)
 * - Static Nested Class (RekapPenjualan) untuk rekapitulasi penjualan per barang
 * - Inner Class (StatusFormatter) untuk memformat label status pembayaran/transaksi
 */
public class Transaksi {

    private int idTransaksi;
    private Admin admin;
    private Pelanggan pelanggan;
    private LocalDateTime tanggal;
    private double total;
    private String metodePembayaran;   // 'Tunai' atau 'Transfer'
    private String statusPembayaran;   // 'Menunggu', 'Lunas', 'Ditolak'
    private String statusTransaksi;    // 'Diproses', 'Selesai', 'Dibatalkan'
    private String buktiTransfer;
    private double bayar;
    private double kembalian;
    private final List<DetailTransaksi> details = new ArrayList<>();

    public Transaksi() {
    }

    public double hitungTotalDariDetail() {
        double sum = 0;
        for (DetailTransaksi d : details) {
            sum += d.hitungSubtotal();
        }
        this.total = sum;
        return sum;
    }

    public void tambahDetail(DetailTransaksi detail) {
        if (detail != null) {
            this.details.add(detail);
            hitungTotalDariDetail();
        }
    }

    public StatusFormatter getStatusFormatter() {
        return new StatusFormatter();
    }

    public String getNomorTransaksi() {
        return String.format("TRX-%04d", this.idTransaksi);
    }

    public String getNamaPelanggan() {
        return pelanggan != null ? pelanggan.getNamaPelanggan() : "-";
    }

    public String getNamaAdmin() {
        return admin != null ? admin.getNama() : "-";
    }

    public String getStatusPembayaranTampil() {
        return getStatusFormatter().formatStatusPembayaran();
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public String getStatusTransaksi() {
        return statusTransaksi;
    }

    public void setStatusTransaksi(String statusTransaksi) {
        this.statusTransaksi = statusTransaksi;
    }

    public String getBuktiTransfer() {
        return buktiTransfer;
    }

    public void setBuktiTransfer(String buktiTransfer) {
        this.buktiTransfer = buktiTransfer;
    }

    public double getBayar() {
        return bayar;
    }

    public void setBayar(double bayar) {
        this.bayar = bayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    public void setKembalian(double kembalian) {
        this.kembalian = kembalian;
    }

    public List<DetailTransaksi> getDetails() {
        return details;
    }

    public void setDetails(List<DetailTransaksi> list) {
        this.details.clear();
        if (list != null) {
            this.details.addAll(list);
        }
    }

    /**
     * Static Nested Class: merepresentasikan rekapitulasi penjualan per barang pada laporan.
     */
    public static class RekapPenjualan {
        private final int idBarang;
        private final String namaBarang;
        private final int totalTerjual;
        private final double totalPendapatan;

        public RekapPenjualan(int idBarang, String namaBarang, int totalTerjual, double totalPendapatan) {
            this.idBarang = idBarang;
            this.namaBarang = namaBarang;
            this.totalTerjual = totalTerjual;
            this.totalPendapatan = totalPendapatan;
        }

        public int getIdBarang() {
            return idBarang;
        }

        public String getNamaBarang() {
            return namaBarang;
        }

        public int getTotalTerjual() {
            return totalTerjual;
        }

        public double getTotalPendapatan() {
            return totalPendapatan;
        }
    }

    /**
     * Inner Class (non-static): terikat pada satu objek Transaksi untuk memformat tampilan status.
     */
    public class StatusFormatter {
        public String formatStatusPembayaran() {
            if ("Transfer".equalsIgnoreCase(metodePembayaran) && "Menunggu".equalsIgnoreCase(statusPembayaran)) {
                return "Menunggu Verifikasi";
            }
            if (statusPembayaran == null || statusPembayaran.isBlank()) {
                return "Menunggu";
            }
            return statusPembayaran;
        }

        public String formatRingkas() {
            return getNomorTransaksi() + " | " + formatStatusPembayaran() + " (" + statusTransaksi + ")";
        }
    }
}
