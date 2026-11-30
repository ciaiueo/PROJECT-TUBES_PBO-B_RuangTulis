package com.atkstore.model;

/**
 * Subclass dari User untuk pengguna dengan peran Pelanggan.
 * Menerapkan konsep: Inheritance (extends), Polymorphism (@Override), dan Association (memiliki Keranjang).
 */
public class Pelanggan extends User {

    private int idPelanggan;
    private String namaPelanggan;
    private String noTelepon;
    private Keranjang keranjang;

    public Pelanggan() {
        super();
        setRole("Pelanggan");
    }

    public Pelanggan(int idPelanggan, int idUser, String namaPelanggan, String noTelepon,
                     String username, String password) {
        super(idUser, namaPelanggan, username, password, "Pelanggan");
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelepon = noTelepon;
    }

    @Override
    public String getDashboardTitle() {
        return "RuangTulis — Katalog & Belanja";
    }

    @Override
    public String getRoleLabel() {
        return "Pelanggan";
    }

    @Override
    public String getRingkasanProfil() {
        String telp = (noTelepon != null && !noTelepon.isBlank()) ? noTelepon : "-";
        return this.namaPelanggan + " (" + telp + ")";
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
        setNama(namaPelanggan);
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    public void setKeranjang(Keranjang keranjang) {
        this.keranjang = keranjang;
    }
}
