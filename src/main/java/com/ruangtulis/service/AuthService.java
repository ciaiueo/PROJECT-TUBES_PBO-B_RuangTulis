package com.ruangtulis.service;

import com.ruangtulis.dao.UserDAO;
import com.ruangtulis.model.User;
import com.ruangtulis.util.PasswordUtil;
import com.ruangtulis.util.Session;

import java.sql.SQLException;

//Class AuthService mengatur proses autentikasi pengguna.
public class AuthService {

    private UserDAO userDAO;

    //Menghubungkan AuthService dengan UserDAO.
    public AuthService() {
        this.userDAO = new UserDAO();
    }

    //Memeriksa username dan password saat login.
    public User login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        User user = userDAO.cariBerdasarkanUsername(username);

        if (user == null) {
            return null;
        }

        //Memeriksa password menggunakan PasswordUtil.
        boolean passwordBenar = PasswordUtil.verify(
            password,
            user.getPassword()
        );

        if (!passwordBenar) {
            return null;
        }

        //Menyimpan pengguna yang berhasil login.
        Session.setUserLogin(user);

        return user;
    }

    //Mengakhiri sesi pengguna.
    public void logout() {
        Session.logout();
    }

    //Memeriksa apakah pengguna sudah login.
    public boolean sudahLogin() {
        return Session.isLogin();
    }

    //Mengambil data pengguna yang sedang login.
    public User getPenggunaLogin() {
        return Session.getUserLogin();
    }
}