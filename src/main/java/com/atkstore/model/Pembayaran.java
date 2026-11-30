package com.atkstore.model;

/**
 * Interface sebagai kontrak proses pembayaran pada RuangTulis.
 * Diimplementasikan oleh PembayaranTunai dan PembayaranTransfer.
 */
public interface Pembayaran {

    String getNamaMetode();

    void prosesPembayaran(Transaksi transaksi, double jumlahBayar, String buktiTransfer);
}
