package com.atkstore.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilitas hashing password menggunakan SHA-256 dengan random salt.
 * Juga mendukung verifikasi aman untuk data contoh lama (plaintext) agar dapat dimigrasi otomatis.
 */
public final class PasswordUtil {

    private static final String PREFIX = "$sha256$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltB64 = Base64.getEncoder().encodeToString(salt);
        String hashB64 = sha256Base64(saltB64, plainPassword);
        return PREFIX + saltB64 + "$" + hashB64;
    }

    public static boolean verifyPassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        if (isHashed(storedPassword)) {
            String withoutPrefix = storedPassword.substring(PREFIX.length());
            String[] parts = withoutPrefix.split("\\$", 2);
            if (parts.length != 2) {
                return false;
            }
            String saltB64 = parts[0];
            String expectedHash = parts[1];
            String actualHash = sha256Base64(saltB64, inputPassword);
            return MessageDigest.isEqual(
                    expectedHash.getBytes(StandardCharsets.UTF_8),
                    actualHash.getBytes(StandardCharsets.UTF_8)
            );
        }
        // Dukungan kompatibilitas untuk data contoh awal di database yang masih plaintext
        return storedPassword.equals(inputPassword);
    }

    public static boolean isHashed(String storedPassword) {
        return storedPassword != null && storedPassword.startsWith(PREFIX);
    }

    private static String sha256Base64(String saltB64, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(saltB64.getBytes(StandardCharsets.UTF_8));
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }
}
