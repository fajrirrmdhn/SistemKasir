package mycompany.sistemkasir.model;

import java.io.Serializable;

/**
 * Merepresentasikan perangkat mesin kasir (POS) yang dimiliki secara komposisi oleh {@link Toko}.
 */
public class MesinKasir implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String kodeMesin;

    /**
     * Membuat objek mesin kasir baru.
     *
     * @param kodeMesin kode unik perangkat kasir (tidak boleh kosong)
     * @throws IllegalArgumentException jika kode mesin kosong atau null
     */
    public MesinKasir(String kodeMesin) {
        if (kodeMesin == null || kodeMesin.isBlank()) {
            throw new IllegalArgumentException("Kode mesin kasir tidak boleh kosong.");
        }
        this.kodeMesin = kodeMesin.trim();
    }

    /**
     * Menyalakan dan menginisialisasi mesin kasir.
     */
    public void nyalakanMesin() {
        System.out.println("[KOMPOSISI] Mesin Kasir (" + kodeMesin + ") diinisialisasi & siap digunakan.");
    }

    /**
     * Mengembalikan kode mesin kasir.
     *
     * @return kode mesin kasir
     */
    public String getKodeMesin() {
        return kodeMesin;
    }
}