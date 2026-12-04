package com.ruangtulis.controller;

import java.io.InputStream;

import com.ruangtulis.model.User;
import com.ruangtulis.util.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

//Class CustomerDashboardController mengatur dashboard pelanggan.
public class CustomerDashboardController {

    @FXML
    private Label namaPelangganLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private ImageView bannerImageView;

    //Menampilkan informasi pelanggan yang sedang login.
    @FXML
    public void initialize() {

        User pelanggan = Session.getUserLogin();

        if (pelanggan != null) {
            namaPelangganLabel.setText(
                "Halo, " + pelanggan.getNama() + "!"
            );

            usernameLabel.setText(
                "@" + pelanggan.getUsername()
            );
        }

        if (bannerImageView != null) {
            try (InputStream stream = getClass().getResourceAsStream("/images/dashboard.jpg")) {
                if (stream != null) {
                    Image img = new Image(stream);
                    if (!img.isError()) {
                        bannerImageView.setImage(img);
                    }
                }
            } catch (Exception e) {
                System.err.println("Gagal memuat gambar banner: " + e.getMessage());
            }
        }
    }
}