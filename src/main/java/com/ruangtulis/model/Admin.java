package com.ruangtulis.model;

//INHERITANCE - Class Admin mewarisi atribut dan method dari class induk User.
public class Admin extends User {

    //CONSTRUCTOR - Mengisi data akun Admin dengan memanggil constructor class User dan menetapkan role "Admin".
    public Admin(int idUser, String nama, String username,
                String password) {

        super(idUser, nama, username, password, "Admin");
    }

    //POLYMORPHISM - Mengubah perilaku getDashboard() khusus untuk Admin agar mengarah ke halaman "admin-dashboard".
    @Override
    public String getDashboard() {
        return "admin-dashboard";
    }
}