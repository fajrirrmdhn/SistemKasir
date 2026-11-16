package mycompany.sistemkasir;

import java.io.Serializable;

/**
 *
 * @author Fajri Ramadhan
 */
public class MesinKasir implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeMesin;

    public MesinKasir(String kodeMesin) {
        this.kodeMesin = kodeMesin;
    }

    public void nyalakanMesin() {
        System.out.println("[KOMPOSISI] Mesin Kasir (" + kodeMesin + ") diinisialisasi & siap digunakan.");
    }

    public String getKodeMesin() {
        return kodeMesin;
    }
}