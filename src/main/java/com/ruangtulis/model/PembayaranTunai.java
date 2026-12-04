package com.ruangtulis.model;

//INTERFACE - Class PembayaranTunai menerapkan kontrak dari interface Pembayaran untuk pembayaran tunai.
public class PembayaranTunai implements Pembayaran {

    private double uangDiterima;
    private double kembalian;

    //CONSTRUCTOR - Menyimpan nominal uang yang diterima dari pelanggan saat objek PembayaranTunai dibuat.
    public PembayaranTunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
        this.kembalian = 0;
    }

    //POLYMORPHISM - Implementasi prosesPembayaran() khusus tunai: mengecek kecukupan uang dan menghitung kembalian.
    @Override
    public boolean prosesPembayaran(double totalHarga) {

        if (uangDiterima >= totalHarga) {
            kembalian = uangDiterima - totalHarga;
            return true;
        }

        return false;
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }
}