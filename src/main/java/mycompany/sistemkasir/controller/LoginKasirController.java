package mycompany.sistemkasir.controller;

import java.util.function.BiConsumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import mycompany.sistemkasir.view.DialogHelper;
import mycompany.sistemkasir.view.DialogHelper;

/**
 * Controller untuk halaman login petugas kasir ({@code LoginKasir.fxml}).
 * Menangani validasi kredensial, efek interaksi tombol, dan callback sukses login.
 */
public class LoginKasirController {

    private static final String USER_KASIR = "kasir";
    private static final String USER_ADMIN = "admin";
    private static final String PASSWORD_DEFAULT = "12345";
    private static final int PANJANG_MIN_PASSWORD = 5;

    private static final String STYLE_ERROR =
            "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";
    private static final String STYLE_BTN_BASE =
            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 12 6 12;";

    @FXML private Label lblSubJudul;
    @FXML private TextField fieldUser;
    @FXML private Label lblErrorUser;
    @FXML private PasswordField fieldPass;
    @FXML private Label lblErrorPass;
    @FXML private CheckBox chkIngatUser;
    @FXML private Button btnMasuk;
    @FXML private Button btnReset;

    private BiConsumer<String, String> onLoginSuccess;

    /**
     * Menginisialisasi gaya dan efek hover tombol login setelah injeksi FXML selesai.
     */
    @FXML
    public void initialize() {
        pasangEfekHover(btnMasuk, "#2563eb", "#1d4ed8", "white");
        pasangEfekHover(btnReset, "#e2e8f0", "#cbd5e1", "#1e293b");
    }

    /**
     * Menyuntikkan informasi toko, username tersimpan, serta callback keberhasilan login.
     *
     * @param namaToko          nama toko untuk ditampilkan pada subjudul
     * @param kodeMesin         kode mesin POS
     * @param usernameTersimpan username terakhir jika fitur "Ingat username" aktif
     * @param onLoginSuccess    callback menerima {@code (kasirAktif, usernameDisimpan)}
     */
    public void initData(String namaToko, String kodeMesin, String usernameTersimpan,
                         BiConsumer<String, String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        lblSubJudul.setText(namaToko + " (" + kodeMesin + ")");
        if (usernameTersimpan != null && !usernameTersimpan.isBlank()) {
            fieldUser.setText(usernameTersimpan);
            chkIngatUser.setSelected(true);
        }
    }

    @FXML
    private void handleAksiLogin(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnMasuk".equals(sumber.getId())) {
            prosesValidasiLogin();
        } else if ("btnReset".equals(sumber.getId())) {
            handleShortcutReset();
        }
    }

    @FXML
    private void handleSubmitLogin() {
        prosesValidasiLogin();
    }

    /**
     * Membersihkan seluruh kolom dan penanda error pada formulir login (termasuk via shortcut ESC).
     */
    public void handleShortcutReset() {
        fieldUser.clear();
        fieldPass.clear();
        resetErrorLogin();
        fieldUser.requestFocus();
    }

    private void prosesValidasiLogin() {
        if (!validasiFormatInput()) {
            return;
        }
        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();

        if (isKredensialValid(user, pass)) {
            String userUntukDisimpan = chkIngatUser.isSelected() ? user : "";
            fieldPass.clear();
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user.toUpperCase(), userUntukDisimpan);
            }
        } else {
            fieldUser.setStyle(STYLE_ERROR);
            fieldPass.setStyle(STYLE_ERROR);
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Login Gagal",
                    "Username atau Password Salah",
                    "Gunakan akun default: kasir / 12345 atau admin / 12345.");
        }
    }

    private boolean validasiFormatInput() {
        resetErrorLogin();
        boolean isValid = true;
        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();

        if (user.isEmpty()) {
            fieldUser.setStyle(STYLE_ERROR);
            lblErrorUser.setText("Username tidak boleh kosong.");
            isValid = false;
        }
        if (pass.isEmpty()) {
            fieldPass.setStyle(STYLE_ERROR);
            lblErrorPass.setText("Password tidak boleh kosong.");
            isValid = false;
        } else if (pass.length() < PANJANG_MIN_PASSWORD) {
            fieldPass.setStyle(STYLE_ERROR);
            lblErrorPass.setText("Password minimal " + PANJANG_MIN_PASSWORD + " karakter.");
            isValid = false;
        }
        return isValid;
    }

    private boolean isKredensialValid(String user, String pass) {
        return (user.equalsIgnoreCase(USER_KASIR) || user.equalsIgnoreCase(USER_ADMIN))
                && pass.equals(PASSWORD_DEFAULT);
    }

    private void resetErrorLogin() {
        fieldUser.setStyle("");
        lblErrorUser.setText("");
        fieldPass.setStyle("");
        lblErrorPass.setText("");
    }

    private void pasangEfekHover(Button btn, String warnaNormal, String warnaHover, String warnaTeks) {
        String styleNormal = "-fx-background-color: " + warnaNormal + "; -fx-text-fill: " + warnaTeks + "; " + STYLE_BTN_BASE;
        String styleHover  = "-fx-background-color: " + warnaHover + "; -fx-text-fill: " + warnaTeks + "; " + STYLE_BTN_BASE;
        btn.setStyle(styleNormal);
        btn.setOnMouseEntered(e -> btn.setStyle(styleHover));
        btn.setOnMouseExited(e -> btn.setStyle(styleNormal));
    }
}