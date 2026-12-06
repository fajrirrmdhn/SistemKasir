package mycompany.sistemkasir;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.util.Optional;

public class SistemKasir extends Application {

    private Stage primaryStage;
    private Scene sceneLogin;

    private Toko tokoSaya;
    private String kasirAktif = "Kasir";
    private String usernameTersimpan = "";

    private TextField fieldUser;
    private PasswordField fieldPass;
    private CheckBox chkIngatUser;
    private Label lblErrorUser;
    private Label lblErrorPass;

    private static final String STYLE_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        inisialisasiToko();
        sceneLogin = buatSceneLogin();
        tampilkanHalamanLogin();

        // WindowEvent + event.consume() + Alert CONFIRMATION 
        primaryStage.setOnCloseRequest(this::handleTutupAplikasi);
        primaryStage.show();
    }

    private void handleTutupAplikasi(WindowEvent event) {
        // Mencegah jendela langsung tertutup sebelum pengguna mengonfirmasi
        event.consume();

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Keluar Aplikasi");
        konfirmasi.setHeaderText("Tutup Sistem Kasir " + tokoSaya.getNamaToko() + "?");
        konfirmasi.setContentText("Seluruh data produk & pelanggan akan otomatis disimpan sebelum keluar.");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            tokoSaya.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis disimpan.");
            Platform.exit();
        }
    }

    private void inisialisasiToko() {
        tokoSaya = new Toko("Toko Wak Rusdi");
        tokoSaya.bukaToko();

        boolean dataTersedia = tokoSaya.muatDataDariFile();
        if (!dataTersedia) {
            tokoSaya.tambahProduk(new ProdukMakanan("Indomie", 3000, 50, "2026-12-31", "Stok gudang utama", true));
            tokoSaya.tambahProduk(new ProdukMakanan("Susu UHT", 7000, 20, "2026-08-15", "Simpan dingin", true));
            tokoSaya.tambahProduk(new ProdukElektronik("Mouse Wireless", 150000, 10, "1 Tahun", "Garansi toko", true));
            tokoSaya.tambahProduk(new ProdukElektronik("Keyboard Mechanical", 450000, 5, "2 Tahun", "Switch Blue", true));

            tokoSaya.tambahPelanggan(new Pelanggan("CUST001", "Perrel L Brown", "perrel@mail.com"));
            tokoSaya.tambahPelanggan(new Pelanggan("CUST002", "Brandon Currington", "brandon@mail.com"));
            tokoSaya.tambahPelanggan(new Pelanggan("CUST003", "Michael Willis Heard", "michael@mail.com"));
        }
    }

    // =========================================================================
    // SCENE 1: HALAMAN LOGIN KASIR (Java Murni / Programmatic)
    // =========================================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(26));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM KASIR");
        lblJudul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label lblSubJudul = new Label(tokoSaya.getNamaToko() + " (" + tokoSaya.getKodeMesin() + ")");
        lblSubJudul.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        GridPane gridLogin = new GridPane();
        gridLogin.setHgap(10);
        gridLogin.setVgap(6);
        gridLogin.setAlignment(Pos.CENTER);
        gridLogin.setPadding(new Insets(18));
        gridLogin.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                         + "-fx-border-color: #cbd5e1; -fx-border-radius: 10;");

        fieldUser = new TextField();
        fieldUser.setPromptText("Masukkan username...");
        fieldUser.setPrefWidth(220);

        lblErrorUser = new Label("");
        lblErrorUser.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");

        fieldPass = new PasswordField();
        fieldPass.setPromptText("Masukkan password...");
        fieldPass.setPrefWidth(220);

        lblErrorPass = new Label("");
        lblErrorPass.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");

        chkIngatUser = new CheckBox("Ingat username saat logout");

        gridLogin.add(new Label("Username:"), 0, 0);
        gridLogin.add(fieldUser, 1, 0);
        gridLogin.add(lblErrorUser, 1, 1);

        gridLogin.add(new Label("Password:"), 0, 2);
        gridLogin.add(fieldPass, 1, 2);
        gridLogin.add(lblErrorPass, 1, 3);

        gridLogin.add(chkIngatUser, 1, 4);

        Label lblHint = new Label("Akun default: kasir / 12345 atau admin / 12345");
        lblHint.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setId("btnMasuk");
        btnMasuk.setPrefWidth(105);

        Button btnReset = new Button("Reset");
        btnReset.setId("btnReset");
        btnReset.setPrefWidth(105);

        pasangEfekHover(btnMasuk, "#2563eb", "#1d4ed8", "white");
        pasangEfekHover(btnReset, "#e2e8f0", "#cbd5e1", "#1e293b");

        // Satu ActionEvent handler bersama menggunakan event.getSource()
        btnMasuk.setOnAction(this::handleAksiLogin);
        btnReset.setOnAction(this::handleAksiLogin);

        // KeyEvent: tekan ENTER di PasswordField langsung login
        fieldPass.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                prosesValidasiLogin();
            }
        });

        HBox boxTombol = new HBox(12, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubJudul, gridLogin, lblHint, boxTombol);
        return new Scene(rootLogin, 450, 390);
    }

    private void handleAksiLogin(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnMasuk".equals(sumber.getId())) {
            prosesValidasiLogin();
        } else if ("btnReset".equals(sumber.getId())) {
            fieldUser.clear();
            fieldPass.clear();
            resetErrorLogin();
            fieldUser.requestFocus();
        }
    }

    private void prosesValidasiLogin() {
        resetErrorLogin();
        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();
        boolean isValid = true;

        if (user.isEmpty()) {
            fieldUser.setStyle(STYLE_ERROR);
            lblErrorUser.setText("Username tidak boleh kosong.");
            isValid = false;
        }
        if (pass.isEmpty()) {
            fieldPass.setStyle(STYLE_ERROR);
            lblErrorPass.setText("Password tidak boleh kosong.");
            isValid = false;
        } else if (pass.length() < 5) {
            fieldPass.setStyle(STYLE_ERROR);
            lblErrorPass.setText("Password minimal 5 karakter.");
            isValid = false;
        }

        if (!isValid) return;

        if ((user.equalsIgnoreCase("kasir") || user.equalsIgnoreCase("admin"))
                && pass.equals("12345")) {
            kasirAktif = user.toUpperCase();
            usernameTersimpan = chkIngatUser.isSelected() ? user : "";
            fieldPass.clear();
            tampilkanHalamanDashboard();
        } else {
            fieldUser.setStyle(STYLE_ERROR);
            fieldPass.setStyle(STYLE_ERROR);
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Login Gagal");
            alert.setHeaderText("Username atau Password Salah");
            alert.setContentText("Gunakan akun default: kasir / 12345 atau admin / 12345.");
            alert.showAndWait();
        }
    }

    private void resetErrorLogin() {
        fieldUser.setStyle("");
        lblErrorUser.setText("");
        fieldPass.setStyle("");
        lblErrorPass.setText("");
    }

    // =========================================================================
    // SCENE 2: MEMUAT DASHBOARD DARI FXML + ERROR HANDLING
    // =========================================================================
    public void tampilkanHalamanDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/mycompany/sistemkasir/DashboardKasir.fxml"));
            Parent root = loader.load();

            DashboardKasirController controller = loader.getController();
            controller.setKonteks(this, tokoSaya, kasirAktif);

            Scene sceneDashboard = new Scene(root, 1080, 690);

            // KeyEvent Shortcut global pada Scene Dashboard (ESC & Ctrl+S)
            sceneDashboard.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.resetPencarian();
                } else if (event.isControlDown() && event.getCode() == KeyCode.S) {
                    controller.simpanDataDenganAlert();
                }
            });

            primaryStage.setTitle("Dashboard Utama - Sistem Kasir " + tokoSaya.getNamaToko());
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(920);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();
        } catch (IOException | NullPointerException e) {
            System.err.println("Gagal memuat file FXML: " + e.getMessage());
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan Inisialisasi");
            alert.setHeaderText("Tampilan Dashboard Gagal Dimuat");
            alert.setContentText("File 'DashboardKasir.fxml' tidak ditemukan atau rusak.\n"
                    + "Pastikan file berada di: src/main/resources/mycompany/sistemkasir/DashboardKasir.fxml\n\n"
                    + "Detail: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void tampilkanHalamanLogin() {
        resetErrorLogin();
        fieldUser.setText(usernameTersimpan);
        primaryStage.setTitle("Login Petugas - " + tokoSaya.getNamaToko());
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(390);
        primaryStage.centerOnScreen();
    }

    private void pasangEfekHover(Button btn, String warnaNormal, String warnaHover, String warnaTeks) {
        String styleNormal = "-fx-background-color: " + warnaNormal + "; -fx-text-fill: " + warnaTeks
                           + "; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 12 6 12;";
        String styleHover  = "-fx-background-color: " + warnaHover + "; -fx-text-fill: " + warnaTeks
                           + "; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 12 6 12;";
        btn.setStyle(styleNormal);
        btn.setOnMouseEntered(e -> btn.setStyle(styleHover));
        btn.setOnMouseExited(e -> btn.setStyle(styleNormal));
    }

    public static void main(String[] args) {
        launch(args);
    }
}