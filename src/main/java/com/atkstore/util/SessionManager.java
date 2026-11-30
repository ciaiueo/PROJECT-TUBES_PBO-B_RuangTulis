package com.atkstore.util;

import com.atkstore.model.Admin;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.User;

/**
 * Menyimpan sesi pengguna yang sedang login di aplikasi.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return currentUser instanceof Admin;
    }

    public static boolean isPelanggan() {
        return currentUser instanceof Pelanggan;
    }

    public static Admin getAdmin() {
        if (currentUser instanceof Admin admin) {
            return admin;
        }
        throw new IllegalStateException("Pengguna saat ini bukan Admin.");
    }

    public static Pelanggan getPelanggan() {
        if (currentUser instanceof Pelanggan pelanggan) {
            return pelanggan;
        }
        throw new IllegalStateException("Pengguna saat ini bukan Pelanggan.");
    }

    public static void logout() {
        if (currentUser instanceof Pelanggan pelanggan) {
            pelanggan.setKeranjang(null);
        }
        currentUser = null;
    }
}
