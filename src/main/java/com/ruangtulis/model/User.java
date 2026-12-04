package com.ruangtulis.model;

//CLASS - Class induk untuk menyimpan data umum akun pengguna (Admin dan Pelanggan).
public class User {

    protected int idUser;
    protected String nama;
    protected String username;
    protected String password;
    protected String role;

    //CONSTRUCTOR - Mengisi data awal akun pengguna saat objek User dibuat.
    public User(int idUser, String nama, String username,
                String password, String role) {

        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    //POLYMORPHISM - Method ini dioverride oleh Admin dan Pelanggan agar tiap role mengarah ke dashboard berbeda.
    public String getDashboard() {
        return "login";
    }
}