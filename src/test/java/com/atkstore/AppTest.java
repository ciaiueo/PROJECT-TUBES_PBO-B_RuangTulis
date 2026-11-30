package com.atkstore;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Admin;
import com.atkstore.model.Barang;
import com.atkstore.model.DetailKeranjang;
import com.atkstore.model.DetailTransaksi;
import com.atkstore.model.Keranjang;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.Pembayaran;
import com.atkstore.model.PembayaranTransfer;
import com.atkstore.model.PembayaranTunai;
import com.atkstore.model.Transaksi;
import com.atkstore.model.User;
import com.atkstore.service.AuthService;
import com.atkstore.service.BarangService;
import com.atkstore.service.KeranjangService;
import com.atkstore.service.TransaksiService;
import com.atkstore.util.PasswordUtil;
import com.atkstore.util.SessionManager;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian unit OOP dan integrasi database atk_store.
 */
public class AppTest {

    @Test
    void testOopInheritanceAndPolymorphism() {
        User admin = new Admin(1, "Admin Toko", "admin", "secret");
        User pelanggan = new Pelanggan(1, 2, "Alya Putri", "08123", "alya", "secret");

        assertEquals("Administrator", admin.getRoleLabel());
        assertEquals("Pelanggan", pelanggan.getRoleLabel());
        assertTrue(admin.getDashboardTitle().contains("Admin"));
        assertTrue(pelanggan.getDashboardTitle().contains("RuangTulis"));

        Admin adminObj = (Admin) admin;
        assertTrue(adminObj.buatCatatanVerifikasi(1, true).contains("Diterima"));
        assertTrue(adminObj.buatCatatanVerifikasi(1, false, "Bukti buram").contains("Bukti buram"));
    }

    @Test
    void testPembayaranInterfaceAndNestedClass() {
        Barang buku = new Barang(1, "Buku Tulis", 5000, 10, null);
        Transaksi trx = new Transaksi();
        trx.setIdTransaksi(10);
        trx.tambahDetail(new DetailTransaksi(1, 10, buku, 3, 5000));
        assertEquals(15000, trx.getTotal(), 0.01);

        Pembayaran tunai = new PembayaranTunai();
        tunai.prosesPembayaran(trx, 20000, null);
        assertEquals("Lunas", trx.getStatusPembayaran());
        assertEquals(5000, trx.getKembalian(), 0.01);

        Pembayaran transfer = new PembayaranTransfer();
        transfer.prosesPembayaran(trx, 0, "uploads/bukti_transfer/test.jpg");
        assertEquals("Menunggu", trx.getStatusPembayaran());
        assertEquals("Menunggu Verifikasi", trx.getStatusPembayaranTampil());

        Transaksi.RekapPenjualan rekap = new Transaksi.RekapPenjualan(1, "Buku Tulis", 3, 15000);
        assertEquals("Buku Tulis", rekap.getNamaBarang());
        assertEquals(15000, rekap.getTotalPendapatan(), 0.01);
    }

    @Test
    void testValidationAndPasswordHashing() {
        assertThrows(IllegalArgumentException.class, () -> new Barang(1, "Tes", -1000, 5, null));
        assertThrows(IllegalArgumentException.class, () -> new Barang(1, "Tes", 1000, -1, null));
        assertThrows(IllegalArgumentException.class, () -> new DetailKeranjang(1, 1, null, 0));

        String hash = PasswordUtil.hashPassword("rahasia123");
        assertTrue(PasswordUtil.isHashed(hash));
        assertTrue(PasswordUtil.verifyPassword("rahasia123", hash));
        assertFalse(PasswordUtil.verifyPassword("salah", hash));
    }

    @Test
    void testDatabaseConnectionAndServices() throws Exception {
        assertTrue(DatabaseConnection.testConnection(), "Koneksi ke MySQL atk_store harus berhasil");

        AuthService authService = new AuthService();
        User admin = authService.login("admin", "admin123");
        assertInstanceOf(Admin.class, admin);

        User alya = authService.login("alya", "alya123");
        assertInstanceOf(Pelanggan.class, alya);

        BarangService barangService = new BarangService();
        List<Barang> barangList = barangService.findAll();
        assertFalse(barangList.isEmpty(), "Tabel barang harus memiliki data");

        KeranjangService keranjangService = new KeranjangService();
        Keranjang keranjang = keranjangService.getOrCreateKeranjang(((Pelanggan) alya).getIdPelanggan());
        assertNotNull(keranjang);

        TransaksiService transaksiService = new TransaksiService();
        TransaksiService.DashboardSummary summary = transaksiService.getDashboardSummary();
        assertTrue(summary.jumlahBarang > 0);
        assertFalse(transaksiService.findAll().isEmpty());
    }

    @Test
    void testLogoutAndRoleSwitchingSession() throws Exception {
        AuthService authService = new AuthService();

        // 1. Login sebagai Admin
        User admin = authService.login("admin", "admin123");
        SessionManager.setCurrentUser(admin);
        assertTrue(SessionManager.isAdmin());
        assertFalse(SessionManager.isPelanggan());

        // 2. Logout
        SessionManager.logout();
        assertNull(SessionManager.getCurrentUser());
        assertFalse(SessionManager.isAdmin());
        assertFalse(SessionManager.isPelanggan());

        // 3. Login sebagai Pelanggan
        User pelanggan = authService.login("alya", "alya123");
        SessionManager.setCurrentUser(pelanggan);
        assertTrue(SessionManager.isPelanggan());
        assertFalse(SessionManager.isAdmin());

        // 4. Logout lagi dan login kembali sebagai Admin
        SessionManager.logout();
        assertNull(SessionManager.getCurrentUser());
        User admin2 = authService.login("admin", "admin123");
        SessionManager.setCurrentUser(admin2);
        assertTrue(SessionManager.isAdmin());
        SessionManager.logout();
    }
}
