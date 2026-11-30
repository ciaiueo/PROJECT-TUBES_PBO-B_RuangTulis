# Dokumentasi Aplikasi RuangTulis – Stationery & Supplies

Dokumen ini disusun sebagai bahan presentasi Tugas Besar UAS mata kuliah **Pemrograman Berorientasi Objek (PBO)**.

---

## 1. Identitas & Gambaran Umum Aplikasi

- **Nama Aplikasi**: RuangTulis – Stationery & Supplies
- **Tagline**: *Your Everyday Stationery Needs*
- **Teknologi**: Java 25, JavaFX 25 (FXML + CSS), Maven, JDBC, MySQL (`atk_store`)
- **Peran Pengguna**:
  1. **Admin**: mengelola barang & stok, mengelola data pelanggan, memantau transaksi, memverifikasi pembayaran tunai/transfer, serta melihat & mengekspor laporan penjualan.
  2. **Pelanggan**: melihat & mencari katalog barang, mengelola keranjang belanja, melakukan checkout (Tunai / Transfer Bank), dan memantau riwayat transaksi.

---

## 2. Struktur Package dan Fungsinya

| Package | Fungsi Utama |
| :--- | :--- |
| `com.atkstore` | Entry point aplikasi (`App.java` untuk JavaFX `Application` dan `Launcher.java` untuk menjalankan dari VS Code). |
| `com.atkstore.database` | Konfigurasi dan manajemen koneksi JDBC ke MySQL (`DatabaseConfig.java`, `DatabaseConnection.java`). |
| `com.atkstore.model` | Kelas-kelas entitas dan konsep inti OOP (`User`, `Admin`, `Pelanggan`, `Barang`, `Keranjang`, `DetailKeranjang`, `Transaksi`, `DetailTransaksi`, `Pembayaran`, `PembayaranTunai`, `PembayaranTransfer`). |
| `com.atkstore.service` | Logika bisnis dan akses database menggunakan `PreparedStatement` serta transaksi JDBC (`AuthService`, `BarangService`, `PelangganService`, `KeranjangService`, `TransaksiService`). |
| `com.atkstore.controller` | Pengendali tampilan FXML dan interaksi pengguna (`LoginController`, `AdminDashboardController`, `PelangganDashboardController`, dll.). |
| `com.atkstore.util` | Utilitas pendukung (`PasswordUtil`, `FormatUtil`, `AlertUtil`, `ImageUtil`, `SessionManager`, `ViewManager`). |

---

## 3. Penerapan Konsep OOP Berdasarkan Modul PBO

### A. Class dan Object
Setiap entitas pada sistem dimodelkan menjadi class tersendiri dengan atribut dan method yang sesuai tanggung jawabnya:
- `User`, `Admin`, `Pelanggan`, `Barang`, `Keranjang`, `DetailKeranjang`, `Transaksi`, `DetailTransaksi`.
- Contoh instansiasi object: saat login berhasil di `AuthService`, sistem membuat object `new Admin(...)` atau `new Pelanggan(...)`.

### B. Constructor, Visibility, dan Keyword `this`
- **Constructor**: setiap model memiliki constructor tanpa parameter dan constructor berparameter untuk inisialisasi data (misalnya pada `Barang`, `User`, `Admin`, `Pelanggan`).
- **Visibility**:
  - `private`: melindungi atribut sensitif seperti `idUser`, `password`, `harga`, `stok`.
  - `protected`: digunakan pada atribut `nama` dan `username` di `User` agar dapat diakses langsung oleh subclass (`Admin` dan `Pelanggan`).
  - `public`: digunakan pada method layanan, getter/setter, dan method bisnis.
- **Keyword `this`**: digunakan pada constructor dan setter untuk membedakan atribut class dengan parameter (contoh: `this.harga = harga;`).

### C. Inheritance (Pewarisan)
- `User` berperan sebagai **superclass**.
- `Admin` dan `Pelanggan` adalah **subclass** menggunakan keyword `extends User`.
- Keduanya mewarisi atribut (`idUser`, `nama`, `username`, `password`, `role`) dan method (`getRingkasanProfil()`) dari `User`, serta menambahkan perilaku khusus masing-masing.

### D. Polymorphism (Overriding & Overloading)
- **Method Overriding (`@Override`)**:
  - `Admin` dan `Pelanggan` meng-override `getDashboardTitle()`, `getRoleLabel()`, dan `getRingkasanProfil()`.
  - Saat login di `LoginController`, pemanggilan `user.getDashboardTitle()` otomatis menyesuaikan tipe objek (`Admin` atau `Pelanggan`).
- **Method Overloading**:
  - Pada `Admin.java`, terdapat dua method `buatCatatanVerifikasi` dengan parameter berbeda:
    - `buatCatatanVerifikasi(int idTransaksi, boolean diterima)`
    - `buatCatatanVerifikasi(int idTransaksi, boolean diterima, String keterangan)`

### E. Association (Hubungan Antarkelas)
- **Pelanggan – Keranjang** (*One-to-One*): `Pelanggan` memiliki atribut `private Keranjang keranjang;`.
- **Keranjang – DetailKeranjang** (*One-to-Many / Komposisi*): `Keranjang` menyimpan `List<DetailKeranjang> items` menggunakan `ArrayList`.
- **DetailKeranjang – Barang** & **DetailTransaksi – Barang**: masing-masing menyimpan referensi objek `Barang`.
- **Transaksi – DetailTransaksi** (*One-to-Many*): `Transaksi` memiliki `List<DetailTransaksi> details` serta asosiasi ke `Pelanggan` dan `Admin`.

### F. Abstract Class dan Interface
- **Abstract Class**: `User` dideklarasikan `public abstract class User` karena merupakan kerangka umum pengguna yang tidak diinstansiasi langsung, dengan method abstract `getDashboardTitle()` dan `getRoleLabel()`.
- **Interface**: `Pembayaran` mendefinisikan kontrak proses pembayaran (`getNamaMetode()` dan `prosesPembayaran(...)`), yang diimplementasikan oleh:
  - `PembayaranTunai implements Pembayaran`
  - `PembayaranTransfer implements Pembayaran`

### G. Nested Class
Diterapkan pada `Transaksi.java`:
- **Static Nested Class**: `Transaksi.RekapPenjualan` untuk menampung ringkasan penjualan per barang pada halaman Laporan Penjualan.
- **Inner Class (non-static)**: `Transaksi.StatusFormatter` yang terikat pada instance `Transaksi` untuk memformat tampilan status pembayaran (misalnya menampilkan `"Menunggu Verifikasi"` untuk metode Transfer yang berstatus `Menunggu`).

### H. Anonymous Class
Diterapkan pada `LoginController.java` saat mendaftarkan aksi tombol login menggunakan `new EventHandler<ActionEvent>() { @Override public void handle(ActionEvent event) { ... } }`.

---

## 4. Cara Menghubungkan Database MySQL

1. Pastikan layanan **MySQL / MariaDB** (misalnya melalui **XAMPP Control Panel**) sudah berjalan pada port `3306`.
2. Pastikan database `atk_store` sudah tersedia beserta 7 tabelnya (`users`, `pelanggan`, `barang`, `keranjang`, `detail_keranjang`, `transaksi`, `detail_transaksi`).
3. Konfigurasi koneksi berada di `src/main/java/com/atkstore/database/DatabaseConfig.java`:
   - `HOST = "localhost"`, `PORT = 3306`, `DATABASE_NAME = "atk_store"`, `USERNAME = "root"`, `PASSWORD = ""`.

---

## 5. Cara Menjalankan Aplikasi dari Visual Studio Code

1. Buka folder project `atk-store` di **VS Code**.
2. Pastikan ekstensi **Extension Pack for Java** dan **Maven for Java** terpasang.
3. **Cara 1 (Langsung lewat Run Button VS Code)**:
   - Buka file `src/main/java/com/atkstore/Launcher.java`, lalu klik **Run** di atas method `main`, **atau** buka menu **Run and Debug (`Ctrl+Shift+D`)** dan jalankan konfigurasi **Run RuangTulis (Launcher)**.
4. **Cara 2 (Melalui Terminal VS Code dengan Maven)**:
   - Jalankan pengujian: `mvn clean test`
   - Jalankan aplikasi JavaFX: `mvn javafx:run`

---

## 6. Akun Pengujian

- **Admin**: username `admin`, password `admin123`
- **Pelanggan 1**: username `alya`, password `alya123`
- **Pelanggan 2**: username `rizky`, password `rizky123`
