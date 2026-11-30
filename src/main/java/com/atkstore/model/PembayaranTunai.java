package com.atkstore.model;

/**
 * Implementasi Pembayaran untuk metode Tunai.
 */
public class PembayaranTunai implements Pembayaran {

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public void prosesPembayaran(Transaksi transaksi, double jumlahBayar, String buktiTransfer) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        transaksi.setMetodePembayaran(getNamaMetode());
        transaksi.setBuktiTransfer(null);

        if (jumlahBayar > 0) {
            if (jumlahBayar < transaksi.getTotal()) {
                throw new IllegalArgumentException("Jumlah uang yang diterima kurang dari total pembayaran.");
            }
            transaksi.setBayar(jumlahBayar);
            transaksi.setKembalian(jumlahBayar - transaksi.getTotal());
            transaksi.setStatusPembayaran("Lunas");
            transaksi.setStatusTransaksi("Selesai");
        } else {
            // Saat pelanggan memilih Tunai ketika checkout, menunggu konfirmasi admin di kasir
            transaksi.setBayar(0);
            transaksi.setKembalian(0);
            transaksi.setStatusPembayaran("Menunggu");
            transaksi.setStatusTransaksi("Diproses");
        }
    }
}
