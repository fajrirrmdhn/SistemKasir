package mycompany.sistemkasir.test;

import java.io.File;
import java.util.List;
import mycompany.sistemkasir.model.Pelanggan;
import mycompany.sistemkasir.model.Produk;
import mycompany.sistemkasir.model.ProdukElektronik;
import mycompany.sistemkasir.model.ProdukMakanan;
import mycompany.sistemkasir.model.Toko;

/**
 * Pengujian Unit dan Integrasi terisolasi untuk lapisan Model Sistem Kasir
 * tanpa menjalankan antarmuka GUI JavaFX. Jalankan dengan opsi VM {@code -ea}.
 */
public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SISTEM KASIR ===");

        // TC-01 (Positive): Pembuatan entitas Produk & Pelanggan valid
        try {
            ProdukMakanan mkn = new ProdukMakanan("Kopi Arabika", 25000, 15, "2027-12-31");
            ProdukElektronik elk = new ProdukElektronik("Mousepad RGB", 120000, 8, "1 Tahun");
            Pelanggan plg = new Pelanggan("CUST010", "Budi Santoso", "budi@unila.ac.id");

            assert "Kopi Arabika".equals(mkn.getNama()) : "Nama makanan tidak sesuai";
            assert "1 Tahun".equals(elk.getGaransi()) : "Garansi elektronik tidak sesuai";
            assert "CUST010".equals(plg.getIdPelanggan()) : "ID pelanggan tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek ProdukMakanan, ProdukElektronik, dan Pelanggan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak harga & stok di luar rentang aturan bisnis
        try {
            new ProdukMakanan("Permen Murah", 100, 10, "2027-01-01");
            System.out.println("[FAIL] TC-02: Seharusnya menolak harga < Rp 500.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Validasi rentang harga berhasil menolak input tidak valid -> " + e.getMessage());
        }

        // TC-03 (Negative): Menolak format ID pelanggan & email tidak valid
        try {
            new Pelanggan("PLG99", "Ani", "bukan-email");
            System.out.println("[FAIL] TC-03: Seharusnya menolak format ID/email tidak valid.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Validasi format ID/email Pelanggan berhasil -> " + e.getMessage());
        }

        // TC-04 (Encapsulation): Memastikan getDaftarProduk() & getDaftarPelanggan() read-only
        try {
            Toko toko = new Toko("Uji Enkapsulasi", "test_encap.dat", "test_encap.txt");
            toko.tambahProduk(new ProdukElektronik("Headset Gaming", 250000, 5, "1 Tahun"));
            assert toko.getJumlahProduk() == 1 : "Jumlah produk seharusnya 1";

            List<Produk> readOnly = toko.getDaftarProduk();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi Collections.unmodifiableList terjaga.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative / Business Rule): Penolakan duplikasi produk/pelanggan & stok kurang
        try {
            Toko toko = new Toko("Uji Aturan Bisnis", "test_rule.dat", "test_rule.txt");
            toko.tambahProduk(new ProdukMakanan("Susu Cokelat", 8000, 3, "2027-06-01"));
            toko.tambahPelanggan(new Pelanggan("CUST005", "Siti Rahma", "siti@unila.ac.id"));

            boolean duplikatDitolak = false;
            try {
                toko.tambahPelanggan(new Pelanggan("CUST005", "Siti Duplikat", "siti2@unila.ac.id"));
            } catch (IllegalArgumentException ex) {
                duplikatDitolak = true;
            }
            assert duplikatDitolak : "Duplikasi ID pelanggan seharusnya ditolak";

            boolean stokKurangDitolak = false;
            try {
                toko.prosesPembelian("CUST005", "Susu Cokelat", 10, "Tunai", false);
            } catch (IllegalArgumentException ex) {
                stokKurangDitolak = true;
            }
            assert stokKurangDitolak : "Pembelian melebihi stok seharusnya ditolak";
            System.out.println("[PASS] TC-05: Penolakan duplikasi ID pelanggan & validasi stok kurang berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan log .txt)
        String fileDbUji = "test_data_toko.dat";
        String fileLogUji = "test_log_transaksi.txt";
        try {
            Toko tokoSimpan = new Toko("Uji Persistensi", fileDbUji, fileLogUji);
            tokoSimpan.tambahProduk(new ProdukMakanan("Roti Tawar", 15000, 10, "2027-05-20"));
            tokoSimpan.tambahPelanggan(new Pelanggan("CUST099", "Fajri Ramadhan", "fajri@unila.ac.id"));
            tokoSimpan.prosesPembelian("CUST099", "Roti Tawar", 2, "QRIS", true);
            tokoSimpan.simpanDataKeFile();

            Toko tokoMuat = new Toko("Uji Persistensi", fileDbUji, fileLogUji);
            boolean termuat = tokoMuat.muatDataDariFile();

            assert termuat : "File database uji seharusnya berhasil dimuat";
            assert tokoMuat.getJumlahProduk() == 1 : "Jumlah produk setelah dimuat harus 1";
            assert tokoMuat.cariProduk("Roti Tawar").getStok() == 8 : "Sisa stok setelah transaksi harus 8";
            assert tokoMuat.getJumlahPelanggan() == 1 : "Jumlah pelanggan setelah dimuat harus 1";
            assert tokoMuat.getLogTransaksiTeks().contains("CUST099") : "Log transaksi tidak tercatat di file";
            System.out.println("[PASS] TC-06: Integrasi File I/O (simpan/muat .dat & catat/baca .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}