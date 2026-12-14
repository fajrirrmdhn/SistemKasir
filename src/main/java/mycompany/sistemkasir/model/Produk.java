package mycompany.sistemkasir.model;

import java.io.Serializable;

/**
 * Kelas abstrak dasar untuk seluruh produk yang dijual pada Sistem Kasir.
 * Menerapkan validasi domain terpusat untuk nama, harga, dan stok produk.
 */
public abstract class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int PANJANG_MIN_NAMA = 3;
    public static final int PANJANG_MAX_NAMA = 50;
    public static final int HARGA_MIN = 500;
    public static final int HARGA_MAX = 100_000_000;
    public static final int STOK_MIN = 0;
    public static final int STOK_MAX = 10_000;

    private String namaProduk;
    private int hargaProduk;
    private int stok;
    private String catatan;
    private Boolean aktif;

    /**
     * Membuat produk baru dengan catatan default "-" dan status aktif.
     *
     * @param namaProduk  nama produk (3–50 karakter)
     * @param hargaProduk harga satuan (Rp 500–Rp 100.000.000)
     * @param stok        jumlah stok awal (0–10.000)
     * @throws IllegalArgumentException jika nama, harga, atau stok di luar rentang valid
     */
    public Produk(String namaProduk, int hargaProduk, int stok) {
        this(namaProduk, hargaProduk, stok, "-", true);
    }

    /**
     * Membuat produk baru dengan seluruh atribut lengkap.
     *
     * @param namaProduk  nama produk (3–50 karakter)
     * @param hargaProduk harga satuan (Rp 500–Rp 100.000.000)
     * @param stok        jumlah stok awal (0–10.000)
     * @param catatan     catatan opsional produk
     * @param aktif       status ketersediaan jual produk
     * @throws IllegalArgumentException jika nama, harga, atau stok tidak memenuhi aturan bisnis
     */
    public Produk(String namaProduk, int hargaProduk, int stok, String catatan, boolean aktif) {
        setNama(namaProduk);
        setHarga(hargaProduk);
        setStok(stok);
        setCatatan(catatan);
        this.aktif = aktif;
    }

    /** @return nama produk */
    public String getNama() {
        return this.namaProduk;
    }

    /** @return harga satuan produk */
    public int getHarga() {
        return this.hargaProduk;
    }

    /** @return jumlah stok produk saat ini */
    public int getStok() {
        return this.stok;
    }

    /** @return catatan produk atau "-" jika kosong */
    public String getCatatan() {
        return (this.catatan == null || this.catatan.isBlank()) ? "-" : this.catatan;
    }

    /** @return {@code true} jika produk aktif dan siap dijual */
    public boolean isAktif() {
        return this.aktif == null || this.aktif;
    }

    /**
     * Mengubah nama produk dengan validasi panjang karakter.
     *
     * @param namaProduk nama produk baru (3–50 karakter)
     * @throws IllegalArgumentException jika nama kosong atau panjangnya di luar batas
     */
    public final void setNama(String namaProduk) {
        if (namaProduk == null || namaProduk.isBlank()) {
            throw new IllegalArgumentException("Nama produk wajib diisi.");
        }
        String bersih = namaProduk.trim();
        if (bersih.length() < PANJANG_MIN_NAMA || bersih.length() > PANJANG_MAX_NAMA) {
            throw new IllegalArgumentException(
                    "Nama produk harus " + PANJANG_MIN_NAMA + " - " + PANJANG_MAX_NAMA + " karakter.");
        }
        this.namaProduk = bersih;
    }

    /**
     * Mengubah harga satuan produk dengan validasi rentang nilai.
     *
     * @param hargaProduk harga baru (Rp 500–Rp 100.000.000)
     * @throws IllegalArgumentException jika harga di luar rentang valid
     */
    public final void setHarga(int hargaProduk) {
        if (hargaProduk < HARGA_MIN || hargaProduk > HARGA_MAX) {
            throw new IllegalArgumentException(
                    "Harga harus berada di antara Rp " + HARGA_MIN + " - Rp " + HARGA_MAX + ".");
        }
        this.hargaProduk = hargaProduk;
    }

    /**
     * Mengubah stok produk dengan validasi rentang nilai.
     *
     * @param stok jumlah stok baru (0–10.000)
     * @throws IllegalArgumentException jika stok negatif atau melebihi batas maksimal
     */
    public final void setStok(int stok) {
        if (stok < STOK_MIN || stok > STOK_MAX) {
            throw new IllegalArgumentException(
                    "Stok harus berada di antara " + STOK_MIN + " - " + STOK_MAX + ".");
        }
        this.stok = stok;
    }

    /**
     * Mengatur catatan tambahan produk.
     *
     * @param catatan teks catatan opsional
     */
    public final void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.isBlank()) ? "-" : catatan.trim();
    }

    /**
     * Mengatur status jual produk.
     *
     * @param aktif {@code true} agar produk dapat dibeli
     */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /**
     * Mencetak informasi ringkas produk ke konsol.
     */
    public void tampilkanInfo() {
        System.out.println("Nama Barang: " + this.namaProduk);
        System.out.println("Harga Barang: " + this.hargaProduk);
        System.out.println("Stok Barang: " + this.stok);
    }

    /**
     * Menghasilkan representasi teks terformat untuk ditampilkan pada antarmuka GUI.
     *
     * @return teks detail informasi produk
     */
    public String getInfoTeks() {
        return "Nama Barang   : " + this.namaProduk + "\n"
             + "Harga Barang  : Rp " + this.hargaProduk + "\n"
             + "Stok Tersedia : " + this.stok + "\n"
             + "Status Jual   : " + (isAktif() ? "Siap Dijual" : "Nonaktif") + "\n"
             + "Catatan       : " + getCatatan();
    }

    /**
     * Menjalankan prosedur retur sesuai kategori masing-masing produk.
     */
    public abstract void prosesRetur();
}