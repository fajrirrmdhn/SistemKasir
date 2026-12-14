package mycompany.sistemkasir;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import mycompany.sistemkasir.controller.DashboardKasirController;
import mycompany.sistemkasir.controller.LoginKasirController;
import mycompany.sistemkasir.model.Pelanggan;
import mycompany.sistemkasir.model.Pelanggan;
import mycompany.sistemkasir.model.ProdukElektronik;
import mycompany.sistemkasir.model.ProdukElektronik;
import mycompany.sistemkasir.model.ProdukMakanan;
import mycompany.sistemkasir.model.ProdukMakanan;
import mycompany.sistemkasir.model.Toko;
import mycompany.sistemkasir.model.Toko;
import mycompany.sistemkasir.view.DialogHelper;

/**
 * Bootstrapper utama aplikasi JavaFX Sistem Kasir.
 * Bertanggung jawab menginisialisasi Model {@link Toko}, memuat berkas View FXML,
 * melakukan Dependency Injection ke Controller, serta mendaftarkan shortcut global.
 */
public class SistemKasir extends Application {

    private static final String NAMA_TOKO_DEFAULT = "Toko Wak Rusdi";
    private static final String PATH_LOGIN_FXML = "/mycompany/sistemkasir/view/LoginKasir.fxml";
    private static final String PATH_DASHBOARD_FXML = "/mycompany/sistemkasir/view/DashboardKasir.fxml";

    private Stage primaryStage;
    private Toko tokoSaya;
    private String usernameTersimpan = "";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        inisialisasiToko();
        tampilkanHalamanLogin();

        primaryStage.setOnCloseRequest(this::handleTutupAplikasi);
        primaryStage.show();
    }

    private void inisialisasiToko() {
        tokoSaya = new Toko(NAMA_TOKO_DEFAULT);
        tokoSaya.bukaToko();

        try {
            boolean dataTersedia = tokoSaya.muatDataDariFile();
            if (!dataTersedia) {
                muatDataAwalDefault();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal Memuat Berkas Data Awal",
                    "Data sebelumnya tidak dapat dibaca (" + e.getMessage()
                            + "). Sistem akan menggunakan data awal default.");
            muatDataAwalDefault();
        }
    }

    private void muatDataAwalDefault() {
        tokoSaya.tambahProduk(new ProdukMakanan("Indomie", 3000, 50, "2027-12-31", "Stok gudang utama", true));
        tokoSaya.tambahProduk(new ProdukMakanan("Susu UHT", 7000, 20, "2027-08-15", "Simpan dingin", true));
        tokoSaya.tambahProduk(new ProdukElektronik("Mouse Wireless", 150000, 10, "1 Tahun", "Garansi toko", true));
        tokoSaya.tambahProduk(new ProdukElektronik("Keyboard Mechanical", 450000, 5, "2 Tahun", "Switch Blue", true));

        tokoSaya.tambahPelanggan(new Pelanggan("CUST001", "Perrel L Brown", "perrel@mail.com"));
        tokoSaya.tambahPelanggan(new Pelanggan("CUST002", "Brandon Currington", "brandon@mail.com"));
        tokoSaya.tambahPelanggan(new Pelanggan("CUST003", "Michael Willis Heard", "michael@mail.com"));
    }

    private void handleTutupAplikasi(WindowEvent event) {
        event.consume();
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Keluar Aplikasi",
                "Tutup Sistem Kasir " + tokoSaya.getNamaToko() + "?",
                "Seluruh data produk & pelanggan akan otomatis disimpan sebelum keluar.");

        if (setuju) {
            try {
                tokoSaya.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
            Platform.exit();
        }
    }

    /**
     * Memuat {@code LoginKasir.fxml} menggunakan {@link FXMLLoader} non-statis
     * dan menyuntikkan callback navigasi ke {@link LoginKasirController}.
     */
    private void tampilkanHalamanLogin() {
        try {
            FXMLLoader loader = buatLoaderFxml(PATH_LOGIN_FXML);
            Parent root = loader.load();

            LoginKasirController controller = loader.getController();
            controller.initData(
                    tokoSaya.getNamaToko(),
                    tokoSaya.getKodeMesin(),
                    usernameTersimpan,
                    (kasirAktif, userDisimpan) -> {
                        this.usernameTersimpan = userDisimpan;
                        tampilkanHalamanDashboard(kasirAktif);
                    });

            Scene sceneLogin = new Scene(root, 450, 390);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Login Petugas - " + tokoSaya.getNamaToko());
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(450);
            primaryStage.setMinHeight(390);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Inisialisasi",
                    "Tampilan Login Gagal Dimuat", e.getMessage());
        }
    }

    /**
     * Memuat {@code DashboardKasir.fxml}, menyuntikkan Model {@link Toko} ke Controller,
     * serta mendaftarkan shortcut global {@code Ctrl+S} dan {@code ESC}.
     *
     * @param kasirAktif nama petugas yang berhasil login
     */
    private void tampilkanHalamanDashboard(String kasirAktif) {
        try {
            FXMLLoader loader = buatLoaderFxml(PATH_DASHBOARD_FXML);
            Parent root = loader.load();

            DashboardKasirController controller = loader.getController();
            controller.initData(tokoSaya, kasirAktif, this::tampilkanHalamanLogin);

            Scene sceneDashboard = new Scene(root, 1080, 690);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::simpanDataDenganAlert
            );
            sceneDashboard.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.resetPencarian();
                }
            });

            primaryStage.setTitle("Dashboard Utama - Sistem Kasir " + tokoSaya.getNamaToko());
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(920);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            Throwable penyebab = (e.getCause() != null) ? e.getCause() : e;
            System.err.println("=== DETAIL ERROR DASHBOARD FXML ===");
            System.err.println("Lokasi  : " + e.getMessage());
            System.err.println("Penyebab: " + penyebab);
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Inisialisasi",
                    "Tampilan Dashboard Gagal Dimuat",
                    "Penyebab: " + penyebab.getClass().getSimpleName() + "\n" + penyebab.getMessage());
        }
    }

    private FXMLLoader buatLoaderFxml(String path) throws IOException {
        URL resource = getClass().getResource(path);
        if (resource == null) {
            throw new IOException("Berkas FXML tidak ditemukan pada lokasi resource: " + path);
        }
        return new FXMLLoader(resource);
    }

    /**
     * Titik awal peluncuran aplikasi JavaFX.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}