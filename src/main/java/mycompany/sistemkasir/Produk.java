package mycompany.sistemkasir;

import java.io.Serializable;

public abstract class Produk implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaProduk;
    private int hargaProduk;
    private int stok;
    private String catatan;
    private Boolean aktif; // Menggunakan Wrapper Boolean agar data lama (null) otomatis dianggap aktif (true)

    public Produk(String namaProduk, int hargaProduk, int stok) {
        this(namaProduk, hargaProduk, stok, "-", true);
    }

    public Produk(String namaProduk, int hargaProduk, int stok, String catatan, boolean aktif) {
        this.namaProduk = namaProduk;
        this.hargaProduk = hargaProduk;
        this.stok = stok;
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? "-" : catatan.trim();
        this.aktif = aktif;
    }

    public String getNama() {
        return this.namaProduk;
    }

    public int getHarga() {
        return this.hargaProduk;
    }

    public int getStok() {
        return this.stok;
    }

    public String getCatatan() {
        return (this.catatan == null || this.catatan.trim().isEmpty()) ? "-" : this.catatan;
    }

    public boolean isAktif() {
        return this.aktif == null || this.aktif;
    }

    public void setNama(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public void setHarga(int hargaProduk) {
        this.hargaProduk = hargaProduk;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? "-" : catatan.trim();
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public void tampilkanInfo() {
        System.out.println("Nama Barang: " + this.namaProduk);
        System.out.println("Harga Barang: " + this.hargaProduk);
        System.out.println("Stok Barang: " + this.stok);
    }

    public String getInfoTeks() {
        return "Nama Barang   : " + this.namaProduk + "\n"
             + "Harga Barang  : Rp " + this.hargaProduk + "\n"
             + "Stok Tersedia : " + this.stok + "\n"
             + "Status Jual   : " + (isAktif() ? "Siap Dijual" : "Nonaktif") + "\n"
             + "Catatan       : " + getCatatan();
    }

    public abstract void prosesRetur();
}