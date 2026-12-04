package com.ruangtulis.controller;

import java.io.InputStream;

import com.ruangtulis.util.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

//Class AdminDashboardController mengatur dashboard Admin.
public class AdminDashboardController {

    @FXML
    private Label namaAdminLabel;

    @FXML
    private ImageView bannerImageView;

    //Menampilkan nama Admin dan banner ilustrasi ketika dashboard dibuka.
    @FXML
    public void initialize() {

        if (Session.getUserLogin() != null) {
            namaAdminLabel.setText(
                    "Halo, " + Session.getUserLogin().getNama()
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