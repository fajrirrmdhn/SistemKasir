# SistemKasir — Aplikasi Point of Sale Desktop (JavaFX MVC)

Aplikasi kasir desktop berbasis JavaFX untuk mengelola inventaris produk (`ProdukMakanan` & `ProdukElektronik`), data pelanggan, transaksi penjualan, retur barang, serta ekspor laporan dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data berbasis **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)

- `mycompany.sistemkasir` — Bootstrapper aplikasi (`Launcher`, `SistemKasir`) untuk inisialisasi Model, pemuatan FXML non-statis, *Dependency Injection* ke Controller, serta registrasi *shortcut* global (`Ctrl+S`, `ESC`).
- `mycompany.sistemkasir.model` — Lapisan Model murni Java OOP (bebas `javafx.*`): entitas domain (`Produk`, `ProdukMakanan`, `ProdukElektronik`, `Pelanggan`, `MesinKasir`), kontrak interface (`Garansi`, `Kedaluwarsa`), pengecualian bisnis (`ProdukTidakDitemukanException`), layanan transaksi (`Transaksi`, `TransaksiPenjualan`), serta pengelola data dan File I/O (`Toko`).
- `mycompany.sistemkasir.view` — Utilitas dialog UI (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/mycompany/sistemkasir/view/` (`LoginKasir.fxml`, `DashboardKasir.fxml`).
- `mycompany.sistemkasir.controller` — Pengendali interaksi pengguna, validasi format antarmuka, dan sinkronisasi View (`LoginKasirController`, `DashboardKasirController`).
- `mycompany.sistemkasir.test` — Pengujian unit dan integrasi lapisan Model tanpa GUI (`ModelTest`).

## Fitur Utama

- Autentikasi petugas kasir (`kasir / 12345` atau `admin / 12345`) dengan opsi *Ingat Username*.
- Manajemen produk makanan (DatePicker tanggal expired) dan elektronik (masa garansi), *live search*, edit stok cepat, dan hapus produk.
- Registrasi pelanggan dengan validasi format ID (`CUST###`), email, dan pencegahan duplikasi.
- Transaksi penjualan dengan multi-metode bayar, pemotongan stok otomatis, cetak struk, pencatatan `log_transaksi.txt`, dan fitur retur produk.
- Ekspor laporan (`.txt` / `.csv`) dan penyimpanan persisten otomatis ke `data_toko.dat`.

## Prasyarat Sistem

- Java Development Kit (JDK) 21 atau sesuai konfigurasi `pom.xml`
- JavaFX 21 (dikelola melalui Apache Maven)
- Apache Maven / IDE (NetBeans, IntelliJ IDEA, atau VS Code)

## Cara Menjalankan Aplikasi & Pengujian

1. Jalankan aplikasi JavaFX menggunakan Maven:
   ```bash
   mvn clean javafx:run
