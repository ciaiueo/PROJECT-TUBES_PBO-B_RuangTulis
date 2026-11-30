package com.atkstore.model;

/**
 * Implementasi Pembayaran untuk metode Transfer Bank.
 */
public class PembayaranTransfer implements Pembayaran {

    public static final String NAMA_BANK = "Bank BCA";
    public static final String NO_REKENING = "1234-5678-9012";
    public static final String ATAS_NAMA = "RuangTulis Stationery";

    @Override
    public String getNamaMetode() {
        return "Transfer";
    }

    @Override
    public void prosesPembayaran(Transaksi transaksi, double jumlahBayar, String buktiTransfer) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        if (buktiTransfer == null || buktiTransfer.isBlank()) {
            throw new IllegalArgumentException("Bukti transfer wajib diunggah untuk pembayaran Transfer Bank.");
        }
        transaksi.setMetodePembayaran(getNamaMetode());
        transaksi.setBuktiTransfer(buktiTransfer);
        transaksi.setBayar(transaksi.getTotal());
        transaksi.setKembalian(0);
        transaksi.setStatusPembayaran("Menunggu");
        transaksi.setStatusTransaksi("Diproses");
    }

    public static String getInfoRekening() {
        return NAMA_BANK + " • No. Rek: " + NO_REKENING + " • a.n. " + ATAS_NAMA;
    }
}
