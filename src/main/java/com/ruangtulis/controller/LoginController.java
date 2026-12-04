package com.ruangtulis.controller;

import java.sql.SQLException;

import com.ruangtulis.model.User;
import com.ruangtulis.service.AuthService;
import com.ruangtulis.util.Navigasi;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

//Class LoginController mengatur interaksi pada halaman login.
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label pesanLabel;

    private AuthService authService;

    //Menghubungkan controller dengan AuthService.
    public LoginController() {
        this.authService = new AuthService();
    }

    //Menjalankan proses login ketika tombol ditekan.
    @FXML
    private void handleLogin() {

        String username = usernameField.getText() == null
                ? ""
                : usernameField.getText().trim();
        String password = passwordField.getText() == null
                ? ""
                : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            tampilkanPesan("Username dan password wajib diisi.");
            return;
        }

        try {
            User user = authService.login(username, password);

            if (user == null) {
                tampilkanPesan(
                    "Username atau password salah. Periksa kembali akun Anda."
                );
                return;
            }

            //Membuka layout utama setelah login berhasil.
            Stage stage = (Stage) usernameField.getScene()
                .getWindow();

            Navigasi.bukaLayoutUtama(stage);

        } catch (SQLException e) {
            tampilkanPesan(
                "Tidak dapat terhubung ke database. Pastikan MySQL aktif."
            );
            e.printStackTrace();
        }
    }

    //Menampilkan pesan pada halaman login.
    private void tampilkanPesan(String pesan) {
        pesanLabel.setText(pesan);
    }
}