package com.ruangtulis.controller;

import java.io.IOException;

import com.ruangtulis.model.User;
import com.ruangtulis.util.Session;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminController {

    @FXML
    private Label namaAdminLabel;

    @FXML
    public void initialize() {
        User user = Session.getUserLogin();

        if (user != null) {
            namaAdminLabel.setText(user.getNama());
        }
    }

    @FXML
    public void logout() {

        //menghapus session agar pengguna lain bisa login.
        Session.logout();

        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml")
            );

            Stage stage = (Stage) namaAdminLabel
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("RuangTulis - Login");

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(
                    "Gagal kembali ke halaman login: "
                            + e.getMessage()
            );
            alert.showAndWait();
        }
    }
    
    @FXML
    public void bukaBarang() {
        bukaHalaman("/fxml/barang.fxml");
    }

    @FXML
    public void bukaTransaksi() {
        bukaHalaman("/fxml/transaksi.fxml");
    }

    private void bukaHalaman(String lokasi) {
        try {
            Parent root = FXMLLoader.load(
                getClass().getResource(lokasi)
            );
            
            Stage stage = (Stage) namaAdminLabel
            .getScene().getWindow();
            
            stage.setScene(new Scene(root));
        
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(
                    "Halaman gagal dibuka: " + e.getMessage()
            );
            alert.showAndWait();
        }
    }
}