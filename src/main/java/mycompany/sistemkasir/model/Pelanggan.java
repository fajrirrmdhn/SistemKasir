package mycompany.sistemkasir.model;

import java.io.Serializable;

/**
 * Entitas domain yang merepresentasikan pelanggan terdaftar di Sistem Kasir.
 * Menegakkan validasi format ID, panjang nama, dan format email di lapisan Model.
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_ID_PELANGGAN = "^CUST\\d{3}$";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    public static final int PANJANG_MIN_NAMA = 3;

    private final String idPelanggan;
    private final String namaPelanggan;
    private final String email;

    /**
     * Membuat objek pelanggan tanpa alamat email (default "-").
     *
     * @param idPelanggan   ID pelanggan dengan format {@code CUST###}
     * @param namaPelanggan nama lengkap pelanggan minimal 3 karakter
     * @throws IllegalArgumentException jika format ID atau panjang nama tidak valid
     */
    public Pelanggan(String idPelanggan, String namaPelanggan) {
        validasiIdDanNama(idPelanggan, namaPelanggan);
        this.idPelanggan = idPelanggan.trim().toUpperCase();
        this.namaPelanggan = namaPelanggan.trim();
        this.email = "-";
    }

    /**
     * Membuat objek pelanggan lengkap beserta validasi email.
     *
     * @param idPelanggan   ID pelanggan dengan format {@code CUST###}
     * @param namaPelanggan nama lengkap pelanggan minimal 3 karakter
     * @param email         alamat email aktif pelanggan yang valid
     * @throws IllegalArgumentException jika ID, nama, atau format email tidak memenuhi ketentuan
     */
    public Pelanggan(String idPelanggan, String namaPelanggan, String email) {
        validasiIdDanNama(idPelanggan, namaPelanggan);
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@domain.com).");
        }
        this.idPelanggan = idPelanggan.trim().toUpperCase();
        this.namaPelanggan = namaPelanggan.trim();
        this.email = email.trim();
    }

    private void validasiIdDanNama(String idPelanggan, String namaPelanggan) {
        if (idPelanggan == null || !idPelanggan.trim().toUpperCase().matches(POLA_ID_PELANGGAN)) {
            throw new IllegalArgumentException("Format ID harus CUST + 3 digit angka (contoh: CUST001).");
        }
        if (namaPelanggan == null || namaPelanggan.trim().length() < PANJANG_MIN_NAMA) {
            throw new IllegalArgumentException("Nama pelanggan minimal " + PANJANG_MIN_NAMA + " karakter.");
        }
    }

    /**
     * @return ID unik pelanggan
     */
    public String getIdPelanggan() {
        return idPelanggan;
    }

    /**
     * @return nama lengkap pelanggan
     */
    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    /**
     * @return email pelanggan atau {@code "-"} jika tidak tersedia
     */
    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }
}