package com.ruangtulis.model;

//INTERFACE - Class PembayaranTransfer menerapkan kontrak dari interface Pembayaran untuk pembayaran transfer.
public class PembayaranTransfer implements Pembayaran {

    private String buktiPembayaran;

    //CONSTRUCTOR - Menyimpan path/nama bukti transfer saat objek PembayaranTransfer dibuat.
    public PembayaranTransfer(String buktiPembayaran) {
        this.buktiPembayaran = buktiPembayaran;
    }

    //POLYMORPHISM - Implementasi prosesPembayaran() khusus transfer: memastikan bukti pembayaran sudah diisi.
    @Override
    public boolean prosesPembayaran(double totalHarga) {

        return buktiPembayaran != null
                && !buktiPembayaran.trim().isEmpty();
    }

    @Override
    public String getNamaMetode() {
        return "Transfer";
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran;
    }
}