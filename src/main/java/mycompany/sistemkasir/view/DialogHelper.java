package mycompany.sistemkasir.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/**
 * Utilitas lapisan View untuk menampilkan berbagai dialog umpan balik JavaFX secara terpusat.
 */
public final class DialogHelper {

    private DialogHelper() {
        // Mencegah instansiasi kelas utilitas
    }

    /**
     * Menampilkan dialog Alert dengan header khusus.
     *
     * @param tipe   jenis Alert (INFORMATION, WARNING, ERROR)
     * @param judul  judul jendela dialog
     * @param header teks header dialog (boleh null)
     * @param pesan  isi pesan dialog
     */
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog Alert tanpa header.
     *
     * @param tipe  jenis Alert
     * @param judul judul jendela dialog
     * @param pesan isi pesan dialog
     */
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    /**
     * Menampilkan dialog konfirmasi OK/Cancel.
     *
     * @param judul  judul jendela dialog
     * @param header teks header konfirmasi
     * @param pesan  pertanyaan konfirmasi
     * @return {@code true} jika pengguna menekan tombol OK
     */
    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /**
     * Menampilkan dialog masukan teks tunggal.
     *
     * @param judul        judul dialog
     * @param header       teks header
     * @param prompt       label keterangan input
     * @param nilaiDefault teks awal pada kolom masukan
     * @return {@link Optional} berisi teks masukan pengguna jika menekan OK
     */
    public static Optional<String> tampilkanInputTeks(String judul, String header,
                                                      String prompt, String nilaiDefault) {
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    /**
     * Menampilkan dialog pemilihan dari daftar opsi.
     *
     * @param <T>          tipe data opsi
     * @param judul        judul dialog
     * @param header       teks header
     * @param prompt       label pilihan
     * @param nilaiDefault opsi yang terpilih secara default
     * @param opsi         daftar seluruh pilihan tersedia
     * @return {@link Optional} berisi item yang dipilih pengguna
     */
    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String prompt,
                                                   T nilaiDefault, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}