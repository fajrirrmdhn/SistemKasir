package mycompany.sistemkasir;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DashboardKasirController {

    private SistemKasir mainApp;
    private Toko tokoSaya;
    private ArrayList<Produk> produkDitampilkan = new ArrayList<>();

    private static final String STYLE_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";

    // --- Navbar ---
    @FXML private Label lblBrand;
    @FXML private Label labelKasirInfo;

    // --- Tab 1: Form Tambah Produk ---
    @FXML private TextField tfNamaProduk;
    @FXML private Label lblErrorNamaProduk;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private ToggleGroup groupJenisProduk;
    @FXML private RadioButton rbMakanan;
    @FXML private RadioButton rbElektronik;
    @FXML private Label lblAtributKhusus;
    @FXML private DatePicker dpExpired;
    @FXML private TextField tfGaransi;
    @FXML private Label lblErrorAtributKhusus;
    @FXML private TextArea taCatatanProduk;
    @FXML private CheckBox chkSiapJual;

    // --- Tab 2: Form Transaksi & Retur ---
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaBeli;
    @FXML private Label lblErrorNamaBeli;
    @FXML private TextField tfJumlahBeli;
    @FXML private Label lblErrorJumlahBeli;
    @FXML private ComboBox<String> cbMetodeBayar;
    @FXML private Label lblErrorMetodeBayar;
    @FXML private CheckBox chkCatatLog;

    // --- Tab 3: Form Registrasi Pelanggan ---
    @FXML private TextField tfRegIdPelanggan;
    @FXML private Label lblErrorRegId;
    @FXML private TextField tfRegNamaPelanggan;
    @FXML private Label lblErrorRegNama;
    @FXML private TextField tfRegEmailPelanggan;
    @FXML private Label lblErrorRegEmail;

    // --- Center & Status ---
    @FXML private TextField fieldCari;
    @FXML private Label labelJudulKonten;
    @FXML private ListView<String> lvProduk;
    @FXML private TextArea areaTampilan;
    @FXML private Label labelStatus;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbMetodeBayar.getItems().addAll("Tunai", "QRIS", "Kartu Debit", "Transfer Bank");
        cbMetodeBayar.setValue("Tunai");
        dpExpired.setValue(LocalDate.now().plusMonths(6));
    }

    public void setKonteks(SistemKasir mainApp, Toko tokoSaya, String kasirAktif) {
        this.mainApp = mainApp;
        this.tokoSaya = tokoSaya;

        lblBrand.setText("SISTEM KASIR - " + tokoSaya.getNamaToko().toUpperCase());
        labelKasirInfo.setText("Petugas: " + kasirAktif + " | Mesin: " + tokoSaya.getKodeMesin());

        tampilkanSemuaProduk();
        perbaruiStatus("Selamat datang, " + kasirAktif + "! Total produk: "
                + tokoSaya.getJumlahProduk() + " | Pelanggan: " + tokoSaya.getJumlahPelanggan());
    }

    // =========================================================================
    // 1. EVENT HANDLER BERPARAMETER: ActionEvent (event.getSource())
    // =========================================================================

    @FXML
    private void handleNavbarAction(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        String id = sumber.getId();

        if ("btnSimpan".equals(id)) {
            simpanDataDenganAlert();
        } else if ("btnEkspor".equals(id)) {
            tampilkanDialogEksporLaporan();
        } else if ("btnLogout".equals(id)) {
            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
            konfirmasi.setTitle("Konfirmasi Logout");
            konfirmasi.setHeaderText("Keluar dari sesi kasir?");
            konfirmasi.setContentText("Data akan disimpan otomatis sebelum kembali ke halaman login.");

            Optional<ButtonType> hasil = konfirmasi.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                tokoSaya.simpanDataKeFile();
                mainApp.tampilkanHalamanLogin();
            }
        }
    }

    @FXML
    private void handleUbahJenisProduk(ActionEvent event) {
        boolean isMakanan = rbMakanan.isSelected();
        dpExpired.setVisible(isMakanan);
        dpExpired.setManaged(isMakanan);
        tfGaransi.setVisible(!isMakanan);
        tfGaransi.setManaged(!isMakanan);

        lblAtributKhusus.setText(isMakanan ? "Tanggal Expired (DatePicker):" : "Masa Garansi:");
        lblErrorAtributKhusus.setText("");
        dpExpired.setStyle("");
        tfGaransi.setStyle("");
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            bersihkanFormProduk();
            perbaruiStatus("Form tambah produk dibersihkan.");
        }
    }

    @FXML
    private void handleAksiTransaksi(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        String id = sumber.getId();

        if ("btnProsesBeli".equals(id)) {
            prosesTransaksiBeli();
        } else if ("btnProsesRetur".equals(id)) {
            prosesReturBarang();
        } else if ("btnResetTransaksi".equals(id)) {
            bersihkanFormTransaksi();
            perbaruiStatus("Form transaksi dibersihkan.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnDaftarPelanggan".equals(sumber.getId())) {
            prosesDaftarPelanggan();
        } else if ("btnResetPelanggan".equals(sumber.getId())) {
            bersihkanFormPelanggan();
            perbaruiStatus("Form registrasi pelanggan dibersihkan.");
        }
    }

    @FXML
    private void handleNavigasiData(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        String id = sumber.getId();

        if ("btnLihatProduk".equals(id)) {
            tampilkanSemuaProduk();
            perbaruiStatus("Menampilkan seluruh daftar produk (" + tokoSaya.getJumlahProduk() + " item).");
        } else if ("btnLihatPelanggan".equals(id)) {
            labelJudulKonten.setText("DATA PELANGGAN TERDAFTAR");
            areaTampilan.setText(tokoSaya.getDaftarPelangganTeks());
            perbaruiStatus("Menampilkan daftar pelanggan (" + tokoSaya.getJumlahPelanggan() + " orang).");
        } else if ("btnLihatLog".equals(id)) {
            labelJudulKonten.setText("RIWAYAT LOG TRANSAKSI");
            areaTampilan.setText(tokoSaya.getLogTransaksiTeks());
            perbaruiStatus("Membaca riwayat transaksi dari 'log_transaksi.txt'.");
        } else if ("btnEditStok".equals(id)) {
            Produk terpilih = ambilProdukTerpilihList();
            if (terpilih != null) {
                tampilkanDialogEditStok(terpilih);
            }
        } else if ("btnHapusProduk".equals(id)) {
            Produk terpilih = ambilProdukTerpilihList();
            if (terpilih != null) {
                konfirmasiHapusProduk(terpilih);
            }
        }
    }

    // =========================================================================
    // 2. EVENT HANDLER BERPARAMETER: KeyEvent & MouseEvent
    // =========================================================================

    @FXML
    private void handleKeyboardTransaksi(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTransaksiBeli();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        String kataKunci = fieldCari.getText();
        muatListView(kataKunci);
        labelJudulKonten.setText(kataKunci.trim().isEmpty()
                ? "DAFTAR PRODUK TOKO"
                : "HASIL PENCARIAN PRODUK");
        areaTampilan.setText(tokoSaya.cariProdukTeks(kataKunci));
        perbaruiStatus("Pencarian langsung [" + event.getCode() + "] untuk: \"" + kataKunci + "\"");
    }

    @FXML
    private void handleResetCari(ActionEvent event) {
        resetPencarian();
    }

    @FXML
    private void handleKlikListProduk(MouseEvent event) {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= produkDitampilkan.size()) {
            return;
        }
        Produk p = produkDitampilkan.get(idx);

        // Double-click kiri: tampilkan detail produk & isi otomatis ke form transaksi
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            tfNamaBeli.setText(p.getNama());
            labelJudulKonten.setText("DETAIL PRODUK TERPILIH");
            areaTampilan.setText("=== DETAIL PRODUK ===\n\n" + p.getInfoTeks());
            perbaruiStatus(String.format("[DOUBLE-CLICK] '%s' dipilih ke form transaksi (X:%.0f, Y:%.0f).",
                    p.getNama(), event.getX(), event.getY()));
        }
        // Klik kanan: buka TextInputDialog untuk Edit Stok Cepat
        else if (event.getButton() == MouseButton.SECONDARY) {
            perbaruiStatus(String.format("[KLIK KANAN] Membuka edit stok cepat untuk '%s' (X:%.0f, Y:%.0f).",
                    p.getNama(), event.getX(), event.getY()));
            tampilkanDialogEditStok(p);
        }
    }

    // =========================================================================
    // 3. VALIDASI INPUT KOMPREHENSIF & ERROR HANDLING GUI
    // =========================================================================

    private void prosesTambahProduk() {
        resetErrorFormProduk();
        boolean isValid = true;

        String nama = tfNamaProduk.getText().trim();
        String hargaTeks = tfHarga.getText().trim();
        String stokTeks = tfStok.getText().trim();
        String catatan = taCatatanProduk.getText().trim();
        boolean siapJual = chkSiapJual.isSelected();

        // Validasi Keberadaan, Panjang Karakter, dan Uniqueness (Duplikasi)
        if (nama.isEmpty()) {
            setError(tfNamaProduk, lblErrorNamaProduk, "Nama produk wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3 || nama.length() > 50) {
            setError(tfNamaProduk, lblErrorNamaProduk, "Nama produk harus 3 - 50 karakter.");
            isValid = false;
        } else if (tokoSaya.isProdukSudahAda(nama)) {
            setError(tfNamaProduk, lblErrorNamaProduk, "Produk '" + nama + "' sudah terdaftar!");
            isValid = false;
        }

        // Validasi Keberadaan, Tipe Data, dan Rentang Nilai Harga
        int harga = 0;
        if (hargaTeks.isEmpty()) {
            setError(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            isValid = false;
        } else {
            try {
                harga = Integer.parseInt(hargaTeks);
                if (harga < 500 || harga > 100_000_000) {
                    setError(tfHarga, lblErrorHarga, "Harga harus Rp 500 - Rp 100.000.000.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                setError(tfHarga, lblErrorHarga, "Harga harus berupa angka bulat.");
                isValid = false;
            }
        }

        // Validasi Keberadaan, Tipe Data, dan Rentang Nilai Stok
        int stok = 0;
        if (stokTeks.isEmpty()) {
            setError(tfStok, lblErrorStok, "Stok wajib diisi.");
            isValid = false;
        } else {
            try {
                stok = Integer.parseInt(stokTeks);
                if (stok < 0 || stok > 10_000) {
                    setError(tfStok, lblErrorStok, "Stok harus 0 - 10.000.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                setError(tfStok, lblErrorStok, "Stok harus berupa angka bulat.");
                isValid = false;
            }
        }

        // Validasi Atribut Khusus (DatePicker / TextField Garansi)
        String nilaiKhusus = "";
        if (rbMakanan.isSelected()) {
            LocalDate tglExp = dpExpired.getValue();
            if (tglExp == null) {
                dpExpired.setStyle(STYLE_ERROR);
                lblErrorAtributKhusus.setText("Tanggal expired wajib dipilih.");
                isValid = false;
            } else if (tglExp.isBefore(LocalDate.now())) {
                dpExpired.setStyle(STYLE_ERROR);
                lblErrorAtributKhusus.setText("Tanggal expired tidak boleh sebelum hari ini.");
                isValid = false;
            } else {
                nilaiKhusus = tglExp.toString();
            }
        } else {
            nilaiKhusus = tfGaransi.getText().trim();
            if (nilaiKhusus.isEmpty()) {
                setError(tfGaransi, lblErrorAtributKhusus, "Masa garansi wajib diisi.");
                isValid = false;
            }
        }

        if (!isValid) {
            tampilkanAlert(Alert.AlertType.WARNING, "Validasi Gagal",
                    "Data Produk Belum Valid",
                    "Silakan periksa kembali kolom yang ditandai warna merah.");
            perbaruiStatus("[VALIDASI] Gagal menambah produk. Periksa kolom bertanda merah.");
            return;
        }

        try {
            if (rbMakanan.isSelected()) {
                tokoSaya.tambahProduk(new ProdukMakanan(nama, harga, stok, nilaiKhusus, catatan, siapJual));
            } else {
                tokoSaya.tambahProduk(new ProdukElektronik(nama, harga, stok, nilaiKhusus, catatan, siapJual));
            }
            bersihkanFormProduk();
            tampilkanSemuaProduk();
            perbaruiStatus("Produk '" + nama + "' berhasil ditambahkan.");
            tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Produk Ditambahkan",
                    "Produk '" + nama + "' berhasil disimpan ke daftar toko.");
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menyimpan Produk", e.getMessage());
        }
    }

    private void prosesTransaksiBeli() {
        resetErrorFormTransaksi();
        boolean isValid = true;

        String idCust = tfIdPelanggan.getText().trim();
        String namaProd = tfNamaBeli.getText().trim();
        String jumlahTeks = tfJumlahBeli.getText().trim();
        String metode = cbMetodeBayar.getValue();

        if (idCust.isEmpty()) {
            setError(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        }
        if (namaProd.isEmpty()) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Nama produk wajib diisi.");
            isValid = false;
        }

        int jumlah = 0;
        if (jumlahTeks.isEmpty()) {
            setError(tfJumlahBeli, lblErrorJumlahBeli, "Jumlah beli wajib diisi.");
            isValid = false;
        } else {
            try {
                jumlah = Integer.parseInt(jumlahTeks);
                if (jumlah <= 0) {
                    setError(tfJumlahBeli, lblErrorJumlahBeli, "Jumlah harus lebih dari 0.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                setError(tfJumlahBeli, lblErrorJumlahBeli, "Jumlah harus berupa angka bulat.");
                isValid = false;
            }
        }

        if (metode == null) {
            cbMetodeBayar.setStyle(STYLE_ERROR);
            lblErrorMetodeBayar.setText("Pilih metode pembayaran.");
            isValid = false;
        }

        if (!isValid) {
            perbaruiStatus("[VALIDASI] Lengkapi data transaksi dengan benar.");
            return;
        }

        try {
            Pelanggan pembeli = tokoSaya.getPelanggan(idCust);
            if (pembeli == null) {
                setError(tfIdPelanggan, lblErrorIdPelanggan, "ID '" + idCust + "' tidak terdaftar.");
                throw new IllegalArgumentException("Pelanggan dengan ID '" + idCust + "' tidak terdaftar!");
            }

            Produk produk = tokoSaya.cariProduk(namaProd);
            String struk = TransaksiPenjualan.prosesTransaksiGUI(
                    pembeli, produk, jumlah, metode, chkCatatLog.isSelected());

            muatListView(fieldCari.getText());
            labelJudulKonten.setText("STRUK TRANSAKSI PENJUALAN");
            areaTampilan.setText(struk);
            tfJumlahBeli.clear();

            perbaruiStatus("Transaksi berhasil: " + pembeli.getNamaPelanggan() + " membeli " + produk.getNama() + ".");
            tampilkanAlert(Alert.AlertType.INFORMATION, "Transaksi Sukses",
                    "Pembelian Berhasil Diproses",
                    "Pelanggan: " + pembeli.getNamaPelanggan()
                    + "\nProduk: " + produk.getNama() + " (x" + jumlah + ")"
                    + "\nMetode: " + metode);
        } catch (ProdukTidakDitemukanException ex) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Produk tidak ditemukan.");
            tampilkanAlert(Alert.AlertType.WARNING, "Produk Tidak Ditemukan",
                    "Pencarian Produk Gagal", ex.getMessage());
            perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Transaksi Ditolak",
                    "Aturan Bisnis Tidak Terpenuhi", ex.getMessage());
            perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
        } catch (Exception ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Kesalahan Transaksi",
                    "Terjadi Kesalahan Tak Terduga", ex.getMessage());
            perbaruiStatus("[ERROR]: " + ex.getMessage());
        }
    }

    private void prosesReturBarang() {
        resetErrorFormTransaksi();
        String namaProd = tfNamaBeli.getText().trim();
        if (namaProd.isEmpty()) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Masukkan nama produk yang diretur.");
            return;
        }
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
            tampilkanAlert(Alert.AlertType.INFORMATION, "Retur Diproses",
                    "Proses Retur Berhasil", detailRetur);
        } catch (ProdukTidakDitemukanException ex) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Produk tidak ditemukan.");
            tampilkanAlert(Alert.AlertType.WARNING, "Produk Tidak Ditemukan",
                    "Retur Gagal", ex.getMessage());
        }
    }

    private void prosesDaftarPelanggan() {
        resetErrorFormPelanggan();
        boolean isValid = true;

        String id = tfRegIdPelanggan.getText().trim().toUpperCase();
        String nama = tfRegNamaPelanggan.getText().trim();
        String email = tfRegEmailPelanggan.getText().trim();

        // Validasi Keberadaan, Format Regex ID Pelanggan, dan Uniqueness
        if (id.isEmpty()) {
            setError(tfRegIdPelanggan, lblErrorRegId, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("^CUST\\d{3}$")) {
            setError(tfRegIdPelanggan, lblErrorRegId, "Format ID harus CUST + 3 digit angka (cth: CUST004).");
            isValid = false;
        } else if (tokoSaya.isPelangganSudahAda(id)) {
            setError(tfRegIdPelanggan, lblErrorRegId, "ID '" + id + "' sudah terdaftar!");
            isValid = false;
        }

        // Validasi Keberadaan & Panjang Karakter Nama
        if (nama.isEmpty()) {
            setError(tfRegNamaPelanggan, lblErrorRegNama, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setError(tfRegNamaPelanggan, lblErrorRegNama, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // Validasi Format Regex Email
        if (email.isEmpty()) {
            setError(tfRegEmailPelanggan, lblErrorRegEmail, "Email wajib diisi.");
            isValid = false;
        } else if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setError(tfRegEmailPelanggan, lblErrorRegEmail, "Format email tidak valid (cth: nama@domain.com).");
            isValid = false;
        }

        if (!isValid) {
            tampilkanAlert(Alert.AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Data Pendaftaran Belum Valid",
                    "Periksa kembali format ID, Nama, dan Email pelanggan.");
            return;
        }

        tokoSaya.tambahPelanggan(new Pelanggan(id, nama, email));
        bersihkanFormPelanggan();
        labelJudulKonten.setText("DATA PELANGGAN TERDAFTAR");
        areaTampilan.setText(tokoSaya.getDaftarPelangganTeks());
        perbaruiStatus("Pelanggan baru '" + nama + "' (" + id + ") berhasil didaftarkan.");
        tampilkanAlert(Alert.AlertType.INFORMATION, "Registrasi Berhasil",
                "Pelanggan Terdaftar",
                "ID: " + id + "\nNama: " + nama + "\nEmail: " + email);
    }

    // =========================================================================
    // 4. ALERT & DIALOG (CONFIRMATION, TextInputDialog, ChoiceDialog)
    // =========================================================================

    private void tampilkanDialogEditStok(Produk produk) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(produk.getStok()));
        dialog.setTitle("Edit Stok Cepat");
        dialog.setHeaderText("Perbarui stok untuk: " + produk.getNama());
        dialog.setContentText("Masukkan jumlah stok baru (0 - 10.000):");

        Optional<String> hasil = dialog.showAndWait();
        hasil.ifPresent(input -> {
            try {
                int stokBaru = Integer.parseInt(input.trim());
                if (stokBaru < 0 || stokBaru > 10_000) {
                    throw new IllegalArgumentException("Stok harus berada di antara 0 sampai 10.000.");
                }
                produk.setStok(stokBaru);
                muatListView(fieldCari.getText());
                areaTampilan.setText("=== STOK DIPERBARUI ===\n\n" + produk.getInfoTeks());
                perbaruiStatus("Stok '" + produk.getNama() + "' diubah menjadi " + stokBaru + ".");
                tampilkanAlert(Alert.AlertType.INFORMATION, "Stok Diperbarui",
                        "Update Berhasil", "Stok '" + produk.getNama() + "' sekarang: " + stokBaru);
            } catch (NumberFormatException e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Input Tidak Valid",
                        "Format Angka Salah", "Jumlah stok harus berupa angka bulat.");
            } catch (IllegalArgumentException e) {
                tampilkanAlert(Alert.AlertType.WARNING, "Rentang Tidak Valid",
                        "Stok Ditolak", e.getMessage());
            }
        });
    }

    private void konfirmasiHapusProduk(Produk produk) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus Produk");
        konfirmasi.setHeaderText("Hapus produk '" + produk.getNama() + "'?");
        konfirmasi.setContentText("Tindakan ini tidak dapat dibatalkan. Lanjutkan?");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            tokoSaya.hapusProduk(produk.getNama());
            tampilkanSemuaProduk();
            perbaruiStatus("Produk '" + produk.getNama() + "' berhasil dihapus.");
            tampilkanAlert(Alert.AlertType.INFORMATION, "Dihapus",
                    "Produk Dihapus", "Produk '" + produk.getNama() + "' telah dihapus dari toko.");
        }
    }

    private void tampilkanDialogEksporLaporan() {
        List<String> opsi = Arrays.asList(
                "Laporan Produk (.txt)",
                "Laporan Pelanggan (.txt)",
                "Laporan Produk (.csv)"
        );
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Laporan Produk (.txt)", opsi);
        dialog.setTitle("Ekspor Laporan");
        dialog.setHeaderText("Pilih jenis dan format file laporan");
        dialog.setContentText("Format Laporan:");

        Optional<String> pilihan = dialog.showAndWait();
        pilihan.ifPresent(jenis -> {
            try {
                String namaFile = tokoSaya.eksporLaporan(jenis);
                perbaruiStatus("Berhasil mengekspor " + jenis + " ke '" + namaFile + "'.");
                tampilkanAlert(Alert.AlertType.INFORMATION, "Ekspor Berhasil",
                        "Laporan Berhasil Dibuat",
                        "File laporan tersimpan di folder proyek dengan nama:\n" + namaFile);
            } catch (IOException e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Ekspor Gagal",
                        "Kesalahan File I/O", "Gagal menulis file laporan: " + e.getMessage());
            }
        });
    }

    public void simpanDataDenganAlert() {
        try {
            tokoSaya.simpanDataDenganException();
            perbaruiStatus("Data berhasil disimpan ke 'data_toko.dat'.");
            tampilkanAlert(Alert.AlertType.INFORMATION, "Simpan Data",
                    "Penyimpanan Berhasil", "Seluruh data produk & pelanggan telah disimpan ke 'data_toko.dat'.");
        } catch (IOException e) {
            perbaruiStatus("[ERROR] Gagal menyimpan data: " + e.getMessage());
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menyimpan",
                    "Kesalahan File I/O", "Tidak dapat menyimpan ke 'data_toko.dat': " + e.getMessage());
        }
    }

    // =========================================================================
    // 5. HELPER UI & SHORTCUT
    // =========================================================================

    public void resetPencarian() {
        fieldCari.clear();
        tampilkanSemuaProduk();
        perbaruiStatus("[ESC] Pencarian dibersihkan & seluruh produk ditampilkan kembali.");
    }

    private void tampilkanSemuaProduk() {
        muatListView("");
        labelJudulKonten.setText("DAFTAR PRODUK TOKO");
        areaTampilan.setText(tokoSaya.getDaftarProdukTeks());
    }

    private void muatListView(String keyword) {
        produkDitampilkan = tokoSaya.filterProduk(keyword);
        lvProduk.getItems().clear();
        for (Produk p : produkDitampilkan) {
            String tag = (p instanceof ProdukMakanan) ? "[MKN]" : "[ELK]";
            String status = p.isAktif() ? "" : " (NONAKTIF)";
            lvProduk.getItems().add(tag + " " + p.getNama() + " | Rp " + p.getHarga()
                    + " | Stok: " + p.getStok() + status);
        }
    }

    private Produk ambilProdukTerpilihList() {
        int idx = lvProduk.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= produkDitampilkan.size()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih Produk Terlebih Dahulu",
                    "Klik salah satu produk pada daftar di sebelah kanan sebelum melakukan aksi ini.");
            return null;
        }
        return produkDitampilkan.get(idx);
    }

    private void setError(Control input, Label lblError, String pesan) {
        input.setStyle(STYLE_ERROR);
        lblError.setText(pesan);
    }

    private void resetErrorFormProduk() {
        tfNamaProduk.setStyle(""); lblErrorNamaProduk.setText("");
        tfHarga.setStyle("");      lblErrorHarga.setText("");
        tfStok.setStyle("");       lblErrorStok.setText("");
        dpExpired.setStyle("");    tfGaransi.setStyle("");
        lblErrorAtributKhusus.setText("");
    }

    private void bersihkanFormProduk() {
        tfNamaProduk.clear();
        tfHarga.clear();
        tfStok.clear();
        tfGaransi.clear();
        taCatatanProduk.clear();
        dpExpired.setValue(LocalDate.now().plusMonths(6));
        chkSiapJual.setSelected(true);
        resetErrorFormProduk();
    }

    private void resetErrorFormTransaksi() {
        tfIdPelanggan.setStyle(""); lblErrorIdPelanggan.setText("");
        tfNamaBeli.setStyle("");    lblErrorNamaBeli.setText("");
        tfJumlahBeli.setStyle("");  lblErrorJumlahBeli.setText("");
        cbMetodeBayar.setStyle(""); lblErrorMetodeBayar.setText("");
    }

    private void bersihkanFormTransaksi() {
        tfNamaBeli.clear();
        tfJumlahBeli.clear();
        cbMetodeBayar.setValue("Tunai");
        chkCatatLog.setSelected(true);
        resetErrorFormTransaksi();
    }

    private void resetErrorFormPelanggan() {
        tfRegIdPelanggan.setStyle("");   lblErrorRegId.setText("");
        tfRegNamaPelanggan.setStyle(""); lblErrorRegNama.setText("");
        tfRegEmailPelanggan.setStyle(""); lblErrorRegEmail.setText("");
    }

    private void bersihkanFormPelanggan() {
        tfRegIdPelanggan.clear();
        tfRegNamaPelanggan.clear();
        tfRegEmailPelanggan.clear();
        resetErrorFormPelanggan();
    }

    private void perbaruiStatus(String pesan) {
        labelStatus.setText(pesan);
    }

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}