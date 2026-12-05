package mycompany.sistemkasir;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SistemKasir extends Application {

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Toko tokoSaya;
    private String kasirAktif = "Kasir";

    private Label labelKasirInfo;
    private Label labelJudulKonten;
    private Label labelStatus;
    private TextField fieldCari;
    private TextArea areaTampilan;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        inisialisasiToko();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        tampilkanHalamanLogin();

        primaryStage.setOnCloseRequest(event -> {
            tokoSaya.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis disimpan.");
        });

        primaryStage.show();
    }

    private void inisialisasiToko() {
        tokoSaya = new Toko("Toko Wak Rusdi");
        tokoSaya.bukaToko();

        boolean dataTersedia = tokoSaya.muatDataDariFile();
        if (!dataTersedia) {
            tokoSaya.tambahProduk(new ProdukMakanan("Indomie", 3000, 50, "2026-12-31"));
            tokoSaya.tambahProduk(new ProdukMakanan("Susu UHT", 7000, 20, "2026-08-15"));
            tokoSaya.tambahProduk(new ProdukElektronik("Mouse Wireless", 150000, 10, "1 Tahun"));
            tokoSaya.tambahProduk(new ProdukElektronik("Keyboard Mechanical", 450000, 5, "2 Tahun"));

            tokoSaya.tambahPelanggan(new Pelanggan("CUST001", "Perrel L Brown"));
            tokoSaya.tambahPelanggan(new Pelanggan("CUST002", "Brandon Currington"));
            tokoSaya.tambahPelanggan(new Pelanggan("CUST003", "Michael Willis Heard"));
        }
    }

    // =========================================================================
    // SCENE 1: HALAMAN LOGIN KASIR (VBox + GridPane + HBox)
    // =========================================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(28));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM KASIR");
        lblJudul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label lblSubJudul = new Label(tokoSaya.getNamaToko() + " (" + tokoSaya.getKodeMesin() + ")");
        lblSubJudul.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        // GridPane untuk Form Login
        GridPane gridLogin = new GridPane();
        gridLogin.setHgap(10);
        gridLogin.setVgap(12);
        gridLogin.setAlignment(Pos.CENTER);
        gridLogin.setPadding(new Insets(18));
        gridLogin.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                         + "-fx-border-color: #cbd5e1; -fx-border-radius: 10;");

        Label lblUser = new Label("Username:");
        TextField fieldUser = new TextField();
        fieldUser.setPromptText("Masukkan username...");
        fieldUser.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField fieldPass = new PasswordField();
        fieldPass.setPromptText("Masukkan password...");
        fieldPass.setPrefWidth(210);

        gridLogin.add(lblUser, 0, 0);
        gridLogin.add(fieldUser, 1, 0);
        gridLogin.add(lblPass, 0, 1);
        gridLogin.add(fieldPass, 1, 1);

        Label lblPesanLogin = new Label("Akun default: kasir / 12345");
        lblPesanLogin.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        // HBox untuk Tombol Aksi Login
        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        btnMasuk.setPrefWidth(100);
        btnReset.setPrefWidth(100);

        pasangEfekHover(btnMasuk, "#2563eb", "#1d4ed8", "white");
        pasangEfekHover(btnReset, "#e2e8f0", "#cbd5e1", "#1e293b");

        HBox boxTombol = new HBox(12, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        // Logika Validasi Login
        Runnable prosesLogin = () -> {
            String user = fieldUser.getText().trim();
            String pass = fieldPass.getText();

            if ((user.equalsIgnoreCase("kasir") || user.equalsIgnoreCase("admin"))
                    && pass.equals("12345")) {
                kasirAktif = user.toUpperCase();
                lblPesanLogin.setText("Akun default: kasir / 12345");
                lblPesanLogin.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
                fieldPass.clear();
                tampilkanHalamanDashboard();
            } else {
                lblPesanLogin.setText("Login gagal! Gunakan username 'kasir' & password '12345'.");
                lblPesanLogin.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626; -fx-font-weight: bold;");
            }
        };

        // ActionEvent: klik tombol Masuk & tekan Enter di PasswordField
        btnMasuk.setOnAction(e -> prosesLogin.run());
        fieldPass.setOnAction(e -> prosesLogin.run());

        btnReset.setOnAction(e -> {
            fieldUser.clear();
            fieldPass.clear();
            lblPesanLogin.setText("Form login dibersihkan.");
            lblPesanLogin.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
            fieldUser.requestFocus();
        });

        rootLogin.getChildren().addAll(lblJudul, lblSubJudul, gridLogin, lblPesanLogin, boxTombol);
        return new Scene(rootLogin, 430, 350);
    }

    // =========================================================================
    // SCENE 2: DASHBOARD UTAMA (BorderPane + HBox + VBox + GridPane)
    // =========================================================================
    
    
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();
        rootDashboard.setStyle("-fx-background-color: #f8fafc;");

        // ---------------- ZONA TOP: NAVBAR (HBox) ----------------
        HBox navbar = new HBox(12);
        navbar.setPadding(new Insets(12, 18, 12, 18));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1e293b;");

        Label lblBrand = new Label("SISTEM KASIR - " + tokoSaya.getNamaToko().toUpperCase());
        lblBrand.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        labelKasirInfo = new Label("Petugas: - | Mesin: " + tokoSaya.getKodeMesin());
        labelKasirInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSimpan = new Button("Simpan Data");
        Button btnLogout = new Button("Logout");
        pasangEfekHover(btnSimpan, "#10b981", "#059669", "white");
        pasangEfekHover(btnLogout, "#ef4444", "#dc2626", "white");

        btnSimpan.setOnAction(e -> {
            tokoSaya.simpanDataKeFile();
            perbaruiStatus("Data produk & pelanggan berhasil disimpan ke 'data_toko.dat'.");
        });

        btnLogout.setOnAction(e -> {
            tokoSaya.simpanDataKeFile();
            tampilkanHalamanLogin();
        });

        navbar.getChildren().addAll(lblBrand, labelKasirInfo, spacer, btnSimpan, btnLogout);
        rootDashboard.setTop(navbar);

        // ---------------- ZONA LEFT: SIDEBAR FORM (VBox + GridPane) ----------------
        VBox sidebar = new VBox(14);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(340);
        sidebar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 0 1 0 0;");

        // --- Bagian A: Form Tambah Produk Baru ---
        Label lblFormProduk = new Label("Tambah Produk Baru");
        lblFormProduk.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        GridPane gridProduk = new GridPane();
        gridProduk.setHgap(8);
        gridProduk.setVgap(8);

        TextField tfNamaProduk = new TextField();
        tfNamaProduk.setPromptText("Contoh: Kopi Kapal Api");
        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 5000");
        TextField tfStok = new TextField();
        tfStok.setPromptText("Contoh: 30");

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Makanan", "Elektronik");
        cbJenis.setValue("Makanan");
        cbJenis.setMaxWidth(Double.MAX_VALUE);

        Label lblAtributKhusus = new Label("Tgl Expired:");
        TextField tfAtributKhusus = new TextField();
        tfAtributKhusus.setPromptText("YYYY-MM-DD");

        // ActionEvent pada ComboBox: ubah label & promptText secara dinamis
        cbJenis.setOnAction(e -> {
            if ("Makanan".equals(cbJenis.getValue())) {
                lblAtributKhusus.setText("Tgl Expired:");
                tfAtributKhusus.setPromptText("YYYY-MM-DD");
            } else {
                lblAtributKhusus.setText("Garansi:");
                tfAtributKhusus.setPromptText("Contoh: 1 Tahun");
            }
        });

        gridProduk.add(new Label("Nama:"), 0, 0);
        gridProduk.add(tfNamaProduk, 1, 0);
        gridProduk.add(new Label("Harga (Rp):"), 0, 1);
        gridProduk.add(tfHarga, 1, 1);
        gridProduk.add(new Label("Stok:"), 0, 2);
        gridProduk.add(tfStok, 1, 2);
        gridProduk.add(new Label("Jenis:"), 0, 3);
        gridProduk.add(cbJenis, 1, 3);
        gridProduk.add(lblAtributKhusus, 0, 4);
        gridProduk.add(tfAtributKhusus, 1, 4);

        Button btnTambahProduk = new Button("Tambah Produk");
        Button btnResetProduk = new Button("Bersihkan");
        pasangEfekHover(btnTambahProduk, "#2563eb", "#1d4ed8", "white");
        pasangEfekHover(btnResetProduk, "#e2e8f0", "#cbd5e1", "#1e293b");

        HBox boxBtnProduk = new HBox(8, btnTambahProduk, btnResetProduk);

        btnTambahProduk.setOnAction(e -> {
            try {
                String nama = tfNamaProduk.getText().trim();
                String hargaTeks = tfHarga.getText().trim();
                String stokTeks = tfStok.getText().trim();
                String khusus = tfAtributKhusus.getText().trim();

                if (nama.isEmpty() || hargaTeks.isEmpty() || stokTeks.isEmpty() || khusus.isEmpty()) {
                    throw new Exception("Semua kolom produk wajib diisi!");
                }

                int harga = Integer.parseInt(hargaTeks);
                int stok = Integer.parseInt(stokTeks);
                if (harga < 0 || stok < 0) {
                    throw new Exception("Harga dan stok tidak boleh negatif!");
                }

                if ("Makanan".equals(cbJenis.getValue())) {
                    tokoSaya.tambahProduk(new ProdukMakanan(nama, harga, stok, khusus));
                } else {
                    tokoSaya.tambahProduk(new ProdukElektronik(nama, harga, stok, khusus));
                }

                tfNamaProduk.clear();
                tfHarga.clear();
                tfStok.clear();
                tfAtributKhusus.clear();

                tampilkanSemuaProduk();
                perbaruiStatus("Produk '" + nama + "' berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                perbaruiStatus("[ERROR]: Harga dan Stok harus berupa angka bulat!");
            } catch (Exception ex) {
                perbaruiStatus("[ERROR]: " + ex.getMessage());
            }
        });

        btnResetProduk.setOnAction(e -> {
            tfNamaProduk.clear();
            tfHarga.clear();
            tfStok.clear();
            tfAtributKhusus.clear();
            perbaruiStatus("Form tambah produk dibersihkan.");
        });

        // --- Bagian B: Form Transaksi Pembelian & Retur ---
        Label lblFormTransaksi = new Label("Transaksi & Retur Cepat");
        lblFormTransaksi.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        GridPane gridTransaksi = new GridPane();
        gridTransaksi.setHgap(8);
        gridTransaksi.setVgap(8);

        TextField tfIdPelanggan = new TextField("CUST001");
        tfIdPelanggan.setPromptText("Contoh: CUST001");
        TextField tfNamaBeli = new TextField();
        tfNamaBeli.setPromptText("Contoh: Indomie");
        TextField tfJumlahBeli = new TextField();
        tfJumlahBeli.setPromptText("Contoh: 2");

        gridTransaksi.add(new Label("ID Pelanggan:"), 0, 0);
        gridTransaksi.add(tfIdPelanggan, 1, 0);
        gridTransaksi.add(new Label("Nama Produk:"), 0, 1);
        gridTransaksi.add(tfNamaBeli, 1, 1);
        gridTransaksi.add(new Label("Jumlah Beli:"), 0, 2);
        gridTransaksi.add(tfJumlahBeli, 1, 2);

        Button btnProsesBeli = new Button("Proses Beli");
        Button btnProsesRetur = new Button("Retur Barang");
        pasangEfekHover(btnProsesBeli, "#0f766e", "#115e59", "white");
        pasangEfekHover(btnProsesRetur, "#d97706", "#b45309", "white");

        HBox boxBtnTransaksi = new HBox(8, btnProsesBeli, btnProsesRetur);

        btnProsesBeli.setOnAction(e -> {
            try {
                String idCust = tfIdPelanggan.getText().trim();
                String namaProd = tfNamaBeli.getText().trim();
                int jumlah = Integer.parseInt(tfJumlahBeli.getText().trim());

                Pelanggan pembeli = tokoSaya.getPelanggan(idCust);
                if (pembeli == null) {
                    throw new Exception("Pelanggan dengan ID '" + idCust + "' tidak terdaftar!");
                }

                Produk produk = tokoSaya.cariProduk(namaProd);
                String struk = TransaksiPenjualan.prosesTransaksiGUI(pembeli, produk, jumlah);

                labelJudulKonten.setText("STRUK TRANSAKSI PENJUALAN");
                areaTampilan.setText(struk);
                tfJumlahBeli.clear();
                perbaruiStatus("Transaksi berhasil untuk " + pembeli.getNamaPelanggan() + " (" + produk.getNama() + ").");
            } catch (NumberFormatException ex) {
                perbaruiStatus("[ERROR]: Jumlah beli harus berupa angka!");
            } catch (ProdukTidakDitemukanException ex) {
                perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
            } catch (Exception ex) {
                perbaruiStatus("[ERROR TRANSAKSI]: " + ex.getMessage());
            }
        });

        btnProsesRetur.setOnAction(e -> {
            String namaProd = tfNamaBeli.getText().trim();
            try {
                Produk p = tokoSaya.cariProduk(namaProd);
                p.prosesRetur();

                String detailRetur;
                if (p instanceof ProdukMakanan) {
                    ((ProdukMakanan) p).cekKedaluwarsa();
                    detailRetur = "Status Retur  : Barang diretur karena sudah kedaluwarsa.\n"
                                + "Aksi Interface: Mengecek kelayakan makanan (Kedaluwarsa).";
                } else if (p instanceof ProdukElektronik) {
                    ((ProdukElektronik) p).klaimGaransi();
                    detailRetur = "Status Retur  : Barang diretur karena klaim garansi.\n"
                                + "Aksi Interface: Klaim garansi sedang diproses (Garansi).";
                } else {
                    detailRetur = "Status Retur  : Proses retur selesai.";
                }

                labelJudulKonten.setText("INFORMASI RETUR BARANG");
                areaTampilan.setText("=== PROSES RETUR PRODUK ===\n\n" + p.getInfoTeks() + "\n\n" + detailRetur);
                perbaruiStatus("Retur produk '" + p.getNama() + "' telah diproses.");
            } catch (ProdukTidakDitemukanException ex) {
                perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
            }
        });

        // --- Bagian C: Navigasi Tampilan Data ---
        Label lblMenuData = new Label("Tampilkan Data");
        lblMenuData.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Button btnLihatProduk = new Button("Daftar Produk");
        Button btnLihatPelanggan = new Button("Daftar Pelanggan");
        Button btnLihatLog = new Button("Log Transaksi");

        btnLihatProduk.setMaxWidth(Double.MAX_VALUE);
        btnLihatPelanggan.setMaxWidth(Double.MAX_VALUE);
        btnLihatLog.setMaxWidth(Double.MAX_VALUE);

        pasangEfekHover(btnLihatProduk, "#334155", "#1e293b", "white");
        pasangEfekHover(btnLihatPelanggan, "#334155", "#1e293b", "white");
        pasangEfekHover(btnLihatLog, "#334155", "#1e293b", "white");

        btnLihatProduk.setOnAction(e -> {
            tampilkanSemuaProduk();
            perbaruiStatus("Menampilkan seluruh daftar produk (" + tokoSaya.getJumlahProduk() + " item).");
        });

        btnLihatPelanggan.setOnAction(e -> {
            labelJudulKonten.setText("DATA PELANGGAN TERDAFTAR");
            areaTampilan.setText(tokoSaya.getDaftarPelangganTeks());
            perbaruiStatus("Menampilkan daftar pelanggan (" + tokoSaya.getJumlahPelanggan() + " orang).");
        });

        btnLihatLog.setOnAction(e -> {
            labelJudulKonten.setText("RIWAYAT LOG TRANSAKSI");
            areaTampilan.setText(tokoSaya.getLogTransaksiTeks());
            perbaruiStatus("Membaca riwayat transaksi dari 'log_transaksi.txt'.");
        });

        sidebar.getChildren().addAll(
                lblFormProduk, gridProduk, boxBtnProduk,
                new Separator(),
                lblFormTransaksi, gridTransaksi, boxBtnTransaksi,
                new Separator(),
                lblMenuData, btnLihatProduk, btnLihatPelanggan, btnLihatLog
        );

        ScrollPane scrollSidebar = new ScrollPane(sidebar);
        scrollSidebar.setFitToWidth(true);
        scrollSidebar.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollSidebar.setStyle("-fx-background-color: transparent;");
        rootDashboard.setLeft(scrollSidebar);

        // ---------------- ZONA CENTER: LIVE SEARCH & DISPLAY (VBox + HBox) ----------------
        VBox kontenTengah = new VBox(10);
        kontenTengah.setPadding(new Insets(15));

        HBox barPencarian = new HBox(10);
        barPencarian.setAlignment(Pos.CENTER_LEFT);

        Label lblCari = new Label("Live Search Produk:");
        lblCari.setStyle("-fx-font-weight: bold;");

        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik nama atau jenis produk (Makanan / Elektronik)...");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);

        Button btnResetCari = new Button("Reset (ESC)");
        pasangEfekHover(btnResetCari, "#e2e8f0", "#cbd5e1", "#1e293b");

        // KeyEvent (Live Search): langsung memfilter produk setiap tombol keyboard dilepas
        fieldCari.setOnKeyReleased(event -> {
            String kataKunci = fieldCari.getText();
            labelJudulKonten.setText(kataKunci.trim().isEmpty()
                    ? "DAFTAR PRODUK TOKO"
                    : "HASIL PENCARIAN PRODUK");
            areaTampilan.setText(tokoSaya.cariProdukTeks(kataKunci));
            perbaruiStatus("Pencarian langsung untuk: \"" + kataKunci + "\"");
        });

        btnResetCari.setOnAction(e -> {
            fieldCari.clear();
            tampilkanSemuaProduk();
            perbaruiStatus("Pencarian direset. Menampilkan semua produk.");
        });

        barPencarian.getChildren().addAll(lblCari, fieldCari, btnResetCari);

        labelJudulKonten = new Label("DAFTAR PRODUK TOKO");
        labelJudulKonten.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        areaTampilan = new TextArea();
        areaTampilan.setEditable(false);
        areaTampilan.setWrapText(true);
        areaTampilan.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 13px;");
        VBox.setVgrow(areaTampilan, Priority.ALWAYS);

        // MouseEvent (Double-Click pada TextArea): refresh daftar produk & tampilkan ringkasan
        areaTampilan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tampilkanSemuaProduk();
                perbaruiStatus("[DOUBLE-CLICK] Data produk diperbarui! Total Produk: "
                        + tokoSaya.getJumlahProduk() + " | Total Pelanggan: " + tokoSaya.getJumlahPelanggan());
            }
        });

        kontenTengah.getChildren().addAll(barPencarian, labelJudulKonten, areaTampilan);
        rootDashboard.setCenter(kontenTengah);

        // ---------------- ZONA BOTTOM: STATUS BAR (HBox) ----------------
        HBox statusBar = new HBox(15);
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-background-color: #e2e8f0; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");

        labelStatus = new Label("Siap digunakan.");
        labelStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #0f172a;");

        Region spacerStatus = new Region();
        HBox.setHgrow(spacerStatus, Priority.ALWAYS);

        Label lblShortcut = new Label("Shortcut: [ESC] Reset Cari | [Ctrl+S] Simpan | [Double-Click Area] Refresh");
        lblShortcut.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        statusBar.getChildren().addAll(labelStatus, spacerStatus, lblShortcut);
        rootDashboard.setBottom(statusBar);

        Scene scene = new Scene(rootDashboard, 980, 640);

        // KeyEvent (Keyboard Shortcut pada Scene): ESC & Ctrl+S
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                tampilkanSemuaProduk();
                perbaruiStatus("[KEY ESC] Pencarian dibersihkan & daftar produk ditampilkan kembali.");
            } else if (event.isControlDown() && event.getCode() == KeyCode.S) {
                tokoSaya.simpanDataKeFile();
                perbaruiStatus("[KEY CTRL+S] Data berhasil disimpan ke 'data_toko.dat'.");
            }
        });

        return scene;
    }

    // =========================================================================
    // METHOD PERPINDAHAN SCENE & HELPER UI
    // =========================================================================
    private void tampilkanHalamanLogin() {
        primaryStage.setTitle("Login Petugas - " + tokoSaya.getNamaToko());
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(350);
        primaryStage.centerOnScreen();
    }

    private void tampilkanHalamanDashboard() {
        labelKasirInfo.setText("Petugas: " + kasirAktif + " | Mesin: " + tokoSaya.getKodeMesin());
        tampilkanSemuaProduk();
        perbaruiStatus("Selamat datang, " + kasirAktif + "! Total produk: "
                + tokoSaya.getJumlahProduk() + " | Pelanggan: " + tokoSaya.getJumlahPelanggan());

        primaryStage.setTitle("Dashboard Utama - Sistem Kasir " + tokoSaya.getNamaToko());
        primaryStage.setScene(sceneDashboard);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(880);
        primaryStage.setMinHeight(600);
        primaryStage.centerOnScreen();
    }

    private void tampilkanSemuaProduk() {
        labelJudulKonten.setText("DAFTAR PRODUK TOKO");
        areaTampilan.setText(tokoSaya.getDaftarProdukTeks());
    }

    private void perbaruiStatus(String pesan) {
        labelStatus.setText(pesan);
    }

    // MouseEvent Hover Reusable untuk semua Button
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