package com.ruangtulis.model;

//INHERITANCE - Class Pelanggan mewarisi atribut dan method dari class induk User serta menambah idPelanggan.
public class Pelanggan extends User {

    private int idPelanggan;

    //CONSTRUCTOR - Mengisi data akun Pelanggan lewat constructor User dan menyimpan idPelanggan.
    public Pelanggan(int idUser, String nama, String username, String password, int idPelanggan) {

        super(idUser, nama, username, password, "Pelanggan");
        this.idPelanggan = idPelanggan;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    //POLYMORPHISM - Mengubah perilaku getDashboard() khusus untuk Pelanggan agar mengarah ke "customer-dashboard".
    @Override
    public String getDashboard() {
        return "customer-dashboard";
    }
}