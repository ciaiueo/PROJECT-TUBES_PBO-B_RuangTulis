package com.atkstore.database;

/**
 * Konfigurasi koneksi database MySQL untuk aplikasi RuangTulis.
 * Ubah konstanta di class ini jika host, port, username, atau password berbeda.
 */
public final class DatabaseConfig {

    public static final String HOST = "localhost";
    public static final int PORT = 3306;
    public static final String DATABASE_NAME = "atk_store";
    public static final String USERNAME = "root";
    public static final String PASSWORD = "";

    public static final String JDBC_URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE_NAME
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

    public static final String UPLOAD_DIR = "uploads/bukti_transfer";
    public static final String PRODUCT_IMAGE_DIR = "uploads/barang";

    private DatabaseConfig() {
        // Mencegah instansiasi class konfigurasi
    }
}
