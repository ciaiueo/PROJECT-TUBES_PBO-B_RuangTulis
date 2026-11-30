package com.atkstore.controller;

import com.atkstore.model.Pelanggan;
import com.atkstore.model.User;
import com.atkstore.service.AuthService;
import com.atkstore.util.AlertUtil;
import com.atkstore.util.SessionManager;
import com.atkstore.util.ViewManager;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Controller halaman Login & Registrasi Pelanggan.
 * Menerapkan Anonymous Class pada EventHandler tombol login.
 */
public class LoginController {

    @FXML private VBox loginBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label loginErrorLabel;
    @FXML private Button loginButton;

    @FXML private VBox registerBox;
    @FXML private TextField regNamaField;
    @FXML private TextField regTelpField;
    @FXML private TextField regUsernameField;
    @FXML private PasswordField regPasswordField;
    @FXML private Label regErrorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        // Pastikan tidak ada session lama yang tertinggal saat halaman login dibuka
        SessionManager.logout();

        // Penerapan Anonymous Class untuk event handler tombol Login
        loginButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        hideError(loginErrorLabel);
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = authService.login(username, password);
            SessionManager.setCurrentUser(user);

            // Polymorphism: memanggil method getDashboardTitle() sesuai subclass (Admin / Pelanggan)
            String title = user.getDashboardTitle();
            if (SessionManager.isAdmin()) {
                ViewManager.switchScene("/com/atkstore/fxml/admin_dashboard.fxml", title);
            } else {
                ViewManager.switchScene("/com/atkstore/fxml/pelanggan_dashboard.fxml", title);
            }
        } catch (IllegalArgumentException e) {
            showError(loginErrorLabel, e.getMessage());
        } catch (Exception e) {
            showError(loginErrorLabel, "Gagal login: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        hideError(regErrorLabel);
        try {
            Pelanggan baru = authService.registerPelanggan(
                    regNamaField.getText(),
                    regUsernameField.getText(),
                    regPasswordField.getText(),
                    regTelpField.getText()
            );
            AlertUtil.showInfo("Registrasi Berhasil",
                    "Akun atas nama " + baru.getNamaPelanggan() + " berhasil dibuat. Silakan login.");
            regNamaField.clear();
            regTelpField.clear();
            regUsernameField.clear();
            regPasswordField.clear();
            showLoginForm();
            usernameField.setText(baru.getUsername());
            passwordField.requestFocus();
        } catch (IllegalArgumentException e) {
            showError(regErrorLabel, e.getMessage());
        } catch (Exception e) {
            showError(regErrorLabel, "Gagal mendaftar: " + e.getMessage());
        }
    }

    @FXML
    private void showRegisterForm() {
        hideError(loginErrorLabel);
        loginBox.setVisible(false);
        loginBox.setManaged(false);
        registerBox.setVisible(true);
        registerBox.setManaged(true);
    }

    @FXML
    private void showLoginForm() {
        hideError(regErrorLabel);
        registerBox.setVisible(false);
        registerBox.setManaged(false);
        loginBox.setVisible(true);
        loginBox.setManaged(true);
    }

    private void showError(Label label, String msg) {
        label.setText(msg);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void hideError(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }
}
