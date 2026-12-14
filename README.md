# Sistem Kasir

<div align="center">

[![Java](https://img.shields.io/badge/Java-26-orange?logo=openjdk&logoColor=white)](https://www.java.com/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-007396?logo=java&logoColor=white)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-Project-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Architecture](https://img.shields.io/badge/Architecture-MVC-blue)](#arsitektur)

**Aplikasi Point of Sale (POS) desktop untuk mengelola produk, pelanggan, transaksi, dan laporan secara praktis.**

</div>

## Tentang Project

**Sistem Kasir** adalah aplikasi kasir desktop berbasis JavaFX yang dikembangkan sebagai tugas UAP Pemrograman Berorientasi Objek. Aplikasi ini menerapkan pola **Model-View-Controller (MVC)** serta menyimpan data menggunakan serialisasi Java dan berkas teks.

Fitur utama mencakup pengelolaan produk, pelanggan, transaksi penjualan, retur barang, pencarian data, dan ekspor laporan.

## Fitur Utama

- **Manajemen Produk**
  - Menambah produk makanan atau elektronik
  - Mengubah stok
  - Menghapus produk
  - Pencarian produk secara langsung
  - Menandai status siap jual

- **Manajemen Pelanggan**
  - Registrasi pelanggan
  - Validasi ID dan email
  - Pencegahan duplikasi pelanggan

- **Transaksi Penjualan**
  - Mendukung Tunai, QRIS, Kartu Debit, dan Transfer Bank
  - Pengurangan stok otomatis
  - Pencetakan struk
  - Penyimpanan riwayat transaksi

- **Retur dan Pelaporan**
  - Proses retur barang
  - Ekspor laporan produk atau pelanggan ke `.txt`
  - Ekspor laporan produk ke `.csv`
  - Melihat riwayat log transaksi

- **Persistensi Data**
  - Penyimpanan objek ke `data_toko.dat`
  - Riwayat transaksi ke `log_transaksi.txt`
  - Penyimpanan otomatis saat aplikasi ditutup

## Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa | Java |
| GUI | JavaFX 21.0.5 |
| Tampilan | FXML |
| Build Tool | Apache Maven |
| Arsitektur | MVC dan Separation of Concerns |
| Penyimpanan | Java Object Serialization dan File I/O |
| Pengujian | Java `assert` pada `ModelTest` |

## Prasyarat

Pastikan perangkat telah memiliki:

- JDK 26 sesuai konfigurasi `maven.compiler.release`
- Apache Maven
- IDE Java seperti IntelliJ IDEA, NetBeans, atau VS Code

Periksa versi Java dan Maven:

```bash
java -version
mvn -version
