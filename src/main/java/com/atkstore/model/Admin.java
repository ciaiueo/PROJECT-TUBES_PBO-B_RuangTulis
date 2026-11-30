package com.atkstore.model;

/**
 * Subclass dari User untuk pengguna dengan peran Admin.
 * Menerapkan konsep: Inheritance (extends), Polymorphism (@Override dan Method Overloading).
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole("Admin");
    }

    public Admin(int idUser, String nama, String username, String password) {
        super(idUser, nama, username, password, "Admin");
    }

    @Override
    public String getDashboardTitle() {
        return "Dashboard Admin — RuangTulis";
    }

    @Override
    public String getRoleLabel() {
        return "Administrator";
    }

    @Override
    public String getRingkasanProfil() {
        return "Admin: " + super.getRingkasanProfil();
    }

    /**
     * Method Overloading: menyiapkan catatan verifikasi pembayaran tanpa catatan tambahan.
     */
    public String buatCatatanVerifikasi(int idTransaksi, boolean diterima) {
        return buatCatatanVerifikasi(idTransaksi, diterima, "-");
    }

    /**
     * Method Overloading: menyiapkan catatan verifikasi pembayaran dengan keterangan.
     */
    public String buatCatatanVerifikasi(int idTransaksi, boolean diterima, String keterangan) {
        String status = diterima ? "Diterima (Lunas)" : "Ditolak";
        return "Transaksi #" + idTransaksi + " " + status + " oleh " + this.nama + " | Ket: " + keterangan;
    }
}
