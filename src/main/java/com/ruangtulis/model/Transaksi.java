package com.ruangtulis.model;

import java.time.LocalDateTime;

//CLASS - Class untuk menyimpan data utama transaksi pembelian beserta metode dan status pembayarannya.
public class Transaksi {

    private int idTransaksi;
    private int idPelanggan;
    private LocalDateTime tanggalTransaksi;
    private double totalHarga;
    private String metodePembayaran;
    private String statusPembayaran;
    private String buktiPembayaran;

    //CONSTRUCTOR - Mengisi seluruh data transaksi saat objek Transaksi dibuat.
    public Transaksi(int idTransaksi, int idPelanggan,
                    LocalDateTime tanggalTransaksi, double totalHarga,
                    String metodePembayaran, String statusPembayaran,
                    String buktiPembayaran) {

        this.idTransaksi = idTransaksi;
        this.idPelanggan = idPelanggan;
        this.tanggalTransaksi = tanggalTransaksi;
        this.totalHarga = totalHarga;
        this.metodePembayaran = metodePembayaran;
        this.statusPembayaran = statusPembayaran;
        this.buktiPembayaran = buktiPembayaran;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public LocalDateTime getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public void setBuktiPembayaran(String buktiPembayaran) {
        this.buktiPembayaran = buktiPembayaran;
    }
}