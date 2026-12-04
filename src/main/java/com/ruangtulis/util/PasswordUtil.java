package com.ruangtulis.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class PasswordUtil {

    //Memeriksa password yang dimasukkan dengan hash dari database.
    public static boolean verify(String password, String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        try {
            String[] bagian = storedHash.split("\\$");

            if (bagian.length != 4 || !bagian[1].equals("sha256")) {
                return false;
            }

            //Mengambil salt dan hash yang tersimpan di database.
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] hashTersimpan = Base64.getDecoder().decode(bagian[3]);

            //Menggabungkan salt dengan password yang dimasukkan.
            byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
            byte[] gabungan = new byte[salt.length + passwordBytes.length];

            System.arraycopy(salt, 0, gabungan, 0, salt.length);
            System.arraycopy(passwordBytes, 0, gabungan, salt.length,
                    passwordBytes.length);

            //Menghasilkan SHA-256 dari gabungan salt dan password.
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashInput = digest.digest(gabungan);

            //Membandingkan hash secara aman.
            return MessageDigest.isEqual(hashTersimpan, hashInput);

        } catch (IllegalArgumentException | NoSuchAlgorithmException e) {
            return false;
        }
    }
}