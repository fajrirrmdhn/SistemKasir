package mycompany.sistemkasir.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import mycompany.sistemkasir.model.Pelanggan;
import mycompany.sistemkasir.model.Produk;
import mycompany.sistemkasir.model.ProdukElektronik;
import mycompany.sistemkasir.model.ProdukMakanan;
import mycompany.sistemkasir.model.ProdukTidakDitemukanException;
import mycompany.sistemkasir.model.Toko;
import mycompany.sistemkasir.model.TransaksiPenjualan;
import mycompany.sistemkasir.view.DialogHelper;

/**
 * Controller utama dashboard kasir ({@code DashboardKasir.fxml}).
 * Menangani interaksi pengguna, validasi format antarmuka, dan sinkronisasi View
 * dengan mendelegasikan seluruh aturan bisnis dan File I/O kepada {@link Toko}.
 */
public class DashboardKasirController {

    private static final String STYLE_ERROR =
            "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";
    private static final int DEFAULT_BULAN_EXPIRED = 6;
    private static final List<String> DAFTAR_METODE_BAYAR =
            List.of("Tunai", "QRIS", "Kartu Debit", "Transfer Bank");
    private static final List<String> OPSI_LAPORAN = List.of(
            Toko.OPSI_LAPORAN_PRODUK_TXT,
            Toko.OPSI_LAPORAN_PELANGGAN_TXT,
            Toko.OPSI_LAPORAN_PRODUK_CSV
    );

    private Toko tokoSaya;
    private Runnable onLogoutCallback;
    private List<Produk> produkDitampilkan = new ArrayList<>();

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

    /**
     * Inisialisasi nilai awal komponen ComboBox dan DatePicker setelah injeksi FXML selesai.
     */
    @FXML
    public void initialize() {
        cbMetodeBayar.getItems().addAll(DAFTAR_METODE_BAYAR);
        cbMetodeBayar.setValue(TransaksiPenjualan.DEFAULT_METODE_BAYAR);
        dpExpired.setValue(LocalDate.now().plusMonths(DEFAULT_BULAN_EXPIRED));
    }

    /**
     * Menyuntikkan Model {@link Toko}, identitas petugas aktif, dan callback logout (Dependency Injection).
     *
     * @param tokoSaya         instance Model toko bersama
     * @param kasirAktif       nama petugas yang sedang login
     * @param onLogoutCallback aksi navigasi kembali ke halaman login saat logout
     */
    public void initData(Toko tokoSaya, String kasirAktif, Runnable onLogoutCallback) {
        this.tokoSaya = tokoSaya;
        this.onLogoutCallback = onLogoutCallback;

        lblBrand.setText("SISTEM KASIR - " + tokoSaya.getNamaToko().toUpperCase());
        labelKasirInfo.setText("Petugas: " + kasirAktif + " | Mesin: " + tokoSaya.getKodeMesin());

        tampilkanSemuaProduk();
        perbaruiStatus("Selamat datang, " + kasirAktif + "! Total produk: "
                + tokoSaya.getJumlahProduk() + " | Pelanggan: " + tokoSaya.getJumlahPelanggan());
    }

    // =========================================================================
    // 1. EVENT HANDLER NAVBAR, FORM, DAN NAVIGASI DATA
    // =========================================================================

    @FXML
    private void handleNavbarAction(ActionEvent event) {
        String id = ((Button) event.getSource()).getId();
        if ("btnSimpan".equals(id)) {
            simpanDataDenganAlert();
        } else if ("btnEkspor".equals(id)) {
            tampilkanDialogEksporLaporan();
        } else if ("btnLogout".equals(id)) {
            prosesLogout();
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
        String id = ((Button) event.getSource()).getId();
        if ("btnTambahProduk".equals(id)) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(id)) {
            bersihkanFormProduk();
            perbaruiStatus("Form tambah produk dibersihkan.");
        }
    }

    @FXML
    private void handleAksiTransaksi(ActionEvent event) {
        String id = ((Button) event.getSource()).getId();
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
        String id = ((Button) event.getSource()).getId();
        if ("btnDaftarPelanggan".equals(id)) {
            prosesDaftarPelanggan();
        } else if ("btnResetPelanggan".equals(id)) {
            bersihkanFormPelanggan();
            perbaruiStatus("Form registrasi pelanggan dibersihkan.");
        }
    }

    @FXML
    private void handleNavigasiData(ActionEvent event) {
        String id = ((Button) event.getSource()).getId();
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
            perbaruiStatus("Membaca riwayat transaksi dari '" + Toko.DEFAULT_FILE_LOG + "'.");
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
    // 2. EVENT HANDLER KEYBOARD & MOUSE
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
        labelJudulKonten.setText(kataKunci.isBlank() ? "DAFTAR PRODUK TOKO" : "HASIL PENCARIAN PRODUK");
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
        Produk produk = produkDitampilkan.get(idx);

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            tfNamaBeli.setText(produk.getNama());
            labelJudulKonten.setText("DETAIL PRODUK TERPILIH");
            areaTampilan.setText("=== DETAIL PRODUK ===\n\n" + produk.getInfoTeks());
            perbaruiStatus(String.format("[DOUBLE-CLICK] '%s' dipilih ke form transaksi (X:%.0f, Y:%.0f).",
                    produk.getNama(), event.getX(), event.getY()));
        } else if (event.getButton() == MouseButton.SECONDARY) {
            perbaruiStatus(String.format("[KLIK KANAN] Membuka edit stok cepat untuk '%s' (X:%.0f, Y:%.0f).",
                    produk.getNama(), event.getX(), event.getY()));
            tampilkanDialogEditStok(produk);
        }
    }

    // =========================================================================
    // 3. LOGIKA FORM TERMODULARISASI (EXTRACT METHOD) & DELEGASI KE MODEL
    // =========================================================================

    private void prosesTambahProduk() {
        if (!validasiFormProduk()) {
            return;
        }
        try {
            Produk produkBaru = buatProdukDariForm();
            String namaTersimpan = produkBaru.getNama();
            tokoSaya.tambahProduk(produkBaru);

            bersihkanFormProduk();
            tampilkanSemuaProduk();
            perbaruiStatus("Produk '" + namaTersimpan + "' berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk Ditambahkan",
                    "Produk '" + namaTersimpan + "' berhasil disimpan ke daftar toko.");
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "Format Angka Tidak Valid", "Harga dan Stok harus berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Aturan Bisnis Dilanggar",
                    "Produk Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormProduk() {
        resetErrorFormProduk();
        boolean isValid = true;

        String nama = tfNamaProduk.getText().trim();
        if (nama.isEmpty()) {
            setError(tfNamaProduk, lblErrorNamaProduk, "Nama produk wajib diisi.");
            isValid = false;
        } else if (nama.length() < Produk.PANJANG_MIN_NAMA || nama.length() > Produk.PANJANG_MAX_NAMA) {
            setError(tfNamaProduk, lblErrorNamaProduk,
                    "Nama produk harus " + Produk.PANJANG_MIN_NAMA + " - " + Produk.PANJANG_MAX_NAMA + " karakter.");
            isValid = false;
        } else if (tokoSaya.isProdukSudahAda(nama)) {
            setError(tfNamaProduk, lblErrorNamaProduk, "Produk '" + nama + "' sudah terdaftar!");
            isValid = false;
        }

        if (!validasiAngkaRentang(tfHarga, lblErrorHarga, "Harga", Produk.HARGA_MIN, Produk.HARGA_MAX)) {
            isValid = false;
        }
        if (!validasiAngkaRentang(tfStok, lblErrorStok, "Stok", Produk.STOK_MIN, Produk.STOK_MAX)) {
            isValid = false;
        }
        if (!validasiAtributKhususProduk()) {
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Produk Belum Valid",
                    "Silakan periksa kembali kolom yang ditandai warna merah.");
            perbaruiStatus("[VALIDASI] Gagal menambah produk. Periksa kolom bertanda merah.");
        }
        return isValid;
    }

    private boolean validasiAngkaRentang(TextField field, Label lblError, String namaKolom, int min, int max) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            setError(field, lblError, namaKolom + " wajib diisi.");
            return false;
        }
        try {
            int nilai = Integer.parseInt(teks);
            if (nilai < min || nilai > max) {
                setError(field, lblError, namaKolom + " harus " + min + " - " + max + ".");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            setError(field, lblError, namaKolom + " harus berupa angka bulat.");
            return false;
        }
    }

    private boolean validasiAtributKhususProduk() {
        if (rbMakanan.isSelected()) {
            LocalDate tglExp = dpExpired.getValue();
            if (tglExp == null) {
                setError(dpExpired, lblErrorAtributKhusus, "Tanggal expired wajib dipilih.");
                return false;
            }
            if (tglExp.isBefore(LocalDate.now())) {
                setError(dpExpired, lblErrorAtributKhusus, "Tanggal expired tidak boleh sebelum hari ini.");
                return false;
            }
            return true;
        }
        if (tfGaransi.getText().trim().isEmpty()) {
            setError(tfGaransi, lblErrorAtributKhusus, "Masa garansi wajib diisi.");
            return false;
        }
        return true;
    }

    private Produk buatProdukDariForm() {
        String nama = tfNamaProduk.getText().trim();
        int harga = Integer.parseInt(tfHarga.getText().trim());
        int stok = Integer.parseInt(tfStok.getText().trim());
        String catatan = taCatatanProduk.getText().trim();
        boolean siapJual = chkSiapJual.isSelected();

        if (rbMakanan.isSelected()) {
            return new ProdukMakanan(nama, harga, stok, dpExpired.getValue().toString(), catatan, siapJual);
        }
        return new ProdukElektronik(nama, harga, stok, tfGaransi.getText().trim(), catatan, siapJual);
    }

    private void prosesTransaksiBeli() {
        if (!validasiFormTransaksi()) {
            return;
        }
        String idCust = tfIdPelanggan.getText().trim();
        String namaProd = tfNamaBeli.getText().trim();
        int jumlah = Integer.parseInt(tfJumlahBeli.getText().trim());
        String metode = cbMetodeBayar.getValue();

        try {
            String struk = tokoSaya.prosesPembelian(
                    idCust, namaProd, jumlah, metode, chkCatatLog.isSelected());

            Pelanggan pembeli = tokoSaya.getPelanggan(idCust);
            muatListView(fieldCari.getText());
            labelJudulKonten.setText("STRUK TRANSAKSI PENJUALAN");
            areaTampilan.setText(struk);
            tfJumlahBeli.clear();

            perbaruiStatus("Transaksi berhasil: " + pembeli.getNamaPelanggan() + " membeli " + namaProd + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Transaksi Sukses",
                    "Pembelian Berhasil Diproses",
                    "Pelanggan: " + pembeli.getNamaPelanggan()
                            + "\nProduk: " + namaProd + " (x" + jumlah + ")"
                            + "\nMetode: " + metode);
        } catch (ProdukTidakDitemukanException ex) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Produk tidak ditemukan.");
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Produk Tidak Ditemukan",
                    "Pencarian Produk Gagal", ex.getMessage());
            perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            if (!tokoSaya.isPelangganSudahAda(idCust)) {
                setError(tfIdPelanggan, lblErrorIdPelanggan, "ID '" + idCust + "' tidak terdaftar.");
            }
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Transaksi Ditolak",
                    "Aturan Bisnis Tidak Terpenuhi", ex.getMessage());
            perbaruiStatus("[PERINGATAN]: " + ex.getMessage());
        } catch (IOException ex) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan File I/O",
                    "Gagal Mencatat Log Transaksi", ex.getMessage());
            perbaruiStatus("[ERROR]: " + ex.getMessage());
        }
    }

    private boolean validasiFormTransaksi() {
        resetErrorFormTransaksi();
        boolean isValid = true;

        if (tfIdPelanggan.getText().trim().isEmpty()) {
            setError(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        }
        if (tfNamaBeli.getText().trim().isEmpty()) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Nama produk wajib diisi.");
            isValid = false;
        }
        if (!validasiAngkaRentang(tfJumlahBeli, lblErrorJumlahBeli, "Jumlah", 1, Produk.STOK_MAX)) {
            isValid = false;
        }
        if (cbMetodeBayar.getValue() == null) {
            setError(cbMetodeBayar, lblErrorMetodeBayar, "Pilih metode pembayaran.");
            isValid = false;
        }
        if (!isValid) {
            perbaruiStatus("[VALIDASI] Lengkapi data transaksi dengan benar.");
        }
        return isValid;
    }

    private void prosesReturBarang() {
        resetErrorFormTransaksi();
        String namaProd = tfNamaBeli.getText().trim();
        if (namaProd.isEmpty()) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Masukkan nama produk yang diretur.");
            return;
        }
        try {
            String ringkasanRetur = tokoSaya.prosesReturProduk(namaProd);
            labelJudulKonten.setText("INFORMASI RETUR BARANG");
            areaTampilan.setText(ringkasanRetur);
            perbaruiStatus("Retur produk '" + namaProd + "' telah diproses.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Retur Diproses",
                    "Proses Retur Berhasil", "Retur untuk produk '" + namaProd + "' telah dicatat.");
        } catch (ProdukTidakDitemukanException ex) {
            setError(tfNamaBeli, lblErrorNamaBeli, "Produk tidak ditemukan.");
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Produk Tidak Ditemukan",
                    "Retur Gagal", ex.getMessage());
        }
    }

    private void prosesDaftarPelanggan() {
        if (!validasiFormPelanggan()) {
            return;
        }
        String id = tfRegIdPelanggan.getText().trim().toUpperCase();
        String nama = tfRegNamaPelanggan.getText().trim();
        String email = tfRegEmailPelanggan.getText().trim();

        try {
            tokoSaya.tambahPelanggan(new Pelanggan(id, nama, email));
            bersihkanFormPelanggan();
            labelJudulKonten.setText("DATA PELANGGAN TERDAFTAR");
            areaTampilan.setText(tokoSaya.getDaftarPelangganTeks());
            perbaruiStatus("Pelanggan baru '" + nama + "' (" + id + ") berhasil didaftarkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Registrasi Berhasil",
                    "Pelanggan Terdaftar", "ID: " + id + "\nNama: " + nama + "\nEmail: " + email);
        } catch (IllegalArgumentException e) {
            setError(tfRegIdPelanggan, lblErrorRegId, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormPelanggan() {
        resetErrorFormPelanggan();
        boolean isValid = true;

        String id = tfRegIdPelanggan.getText().trim().toUpperCase();
        String nama = tfRegNamaPelanggan.getText().trim();
        String email = tfRegEmailPelanggan.getText().trim();

        if (id.isEmpty()) {
            setError(tfRegIdPelanggan, lblErrorRegId, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches(Pelanggan.POLA_ID_PELANGGAN)) {
            setError(tfRegIdPelanggan, lblErrorRegId, "Format ID harus CUST + 3 digit angka (cth: CUST004).");
            isValid = false;
        } else if (tokoSaya.isPelangganSudahAda(id)) {
            setError(tfRegIdPelanggan, lblErrorRegId, "ID '" + id + "' sudah terdaftar!");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setError(tfRegNamaPelanggan, lblErrorRegNama, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < Pelanggan.PANJANG_MIN_NAMA) {
            setError(tfRegNamaPelanggan, lblErrorRegNama, "Nama minimal " + Pelanggan.PANJANG_MIN_NAMA + " karakter.");
            isValid = false;
        }

        if (email.isEmpty()) {
            setError(tfRegEmailPelanggan, lblErrorRegEmail, "Email wajib diisi.");
            isValid = false;
        } else if (!email.matches(Pelanggan.POLA_EMAIL)) {
            setError(tfRegEmailPelanggan, lblErrorRegEmail, "Format email tidak valid (cth: nama@domain.com).");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Data Pendaftaran Belum Valid",
                    "Periksa kembali format ID, Nama, dan Email pelanggan.");
        }
        return isValid;
    }

    // =========================================================================
    // 4. AKSI DIALOG, EKSPOR, SIMPAN, & LOGOUT
    // =========================================================================

    private void tampilkanDialogEditStok(Produk produk) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Edit Stok Cepat",
                "Perbarui stok untuk: " + produk.getNama(),
                "Masukkan jumlah stok baru (" + Produk.STOK_MIN + " - " + Produk.STOK_MAX + "):",
                String.valueOf(produk.getStok()));

        hasil.ifPresent(input -> {
            try {
                int stokBaru = Integer.parseInt(input.trim());
                Produk diperbarui = tokoSaya.updateStokProduk(produk.getNama(), stokBaru);
                muatListView(fieldCari.getText());
                areaTampilan.setText("=== STOK DIPERBARUI ===\n\n" + diperbarui.getInfoTeks());
                perbaruiStatus("Stok '" + diperbarui.getNama() + "' diubah menjadi " + stokBaru + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Stok Diperbarui",
                        "Update Berhasil", "Stok '" + diperbarui.getNama() + "' sekarang: " + stokBaru);
            } catch (NumberFormatException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Input Tidak Valid",
                        "Format Angka Salah", "Jumlah stok harus berupa angka bulat.");
            } catch (IllegalArgumentException | ProdukTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Update Stok Ditolak", e.getMessage());
            }
        });
    }

    private void konfirmasiHapusProduk(Produk produk) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus Produk",
                "Hapus produk '" + produk.getNama() + "'?",
                "Tindakan ini tidak dapat dibatalkan. Lanjutkan?");
        if (setuju) {
            tokoSaya.hapusProduk(produk.getNama());
            tampilkanSemuaProduk();
            perbaruiStatus("Produk '" + produk.getNama() + "' berhasil dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Dihapus",
                    "Produk Dihapus", "Produk '" + produk.getNama() + "' telah dihapus dari toko.");
        }
    }

    private void tampilkanDialogEksporLaporan() {
        Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                "Ekspor Laporan",
                "Pilih jenis dan format file laporan",
                "Format Laporan:",
                Toko.OPSI_LAPORAN_PRODUK_TXT,
                OPSI_LAPORAN);

        pilihan.ifPresent(jenis -> {
            try {
                String namaFile = tokoSaya.eksporLaporan(jenis);
                perbaruiStatus("Berhasil mengekspor " + jenis + " ke '" + namaFile + "'.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Ekspor Berhasil",
                        "Laporan Berhasil Dibuat",
                        "File laporan tersimpan di folder proyek dengan nama:\n" + namaFile);
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Ekspor Gagal",
                        "Kesalahan File I/O", "Gagal menulis file laporan: " + e.getMessage());
            }
        });
    }

    /**
     * Menyimpan seluruh data toko ke berkas persisten dan menampilkan umpan balik Alert.
     * Dipanggil melalui tombol Simpan Data maupun shortcut {@code Ctrl+S}.
     */
    public void simpanDataDenganAlert() {
        try {
            tokoSaya.simpanDataKeFile();
            perbaruiStatus("Data berhasil disimpan ke '" + tokoSaya.getFileDatabase() + "'.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Simpan Data",
                    "Penyimpanan Berhasil",
                    "Seluruh data produk & pelanggan telah disimpan ke '" + tokoSaya.getFileDatabase() + "'.");
        } catch (IOException e) {
            perbaruiStatus("[ERROR] Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Kesalahan File I/O", "Tidak dapat menyimpan data: " + e.getMessage());
        }
    }

    private void prosesLogout() {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari sesi kasir?",
                "Data akan disimpan otomatis sebelum kembali ke halaman login.");
        if (setuju && onLogoutCallback != null) {
            try {
                tokoSaya.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    // =========================================================================
    // 5. HELPER SINKRONISASI VIEW & SHORTCUT
    // =========================================================================

    /**
     * Membersihkan kolom pencarian dan menampilkan ulang seluruh produk (shortcut {@code ESC}).
     */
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
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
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
        dpExpired.setValue(LocalDate.now().plusMonths(DEFAULT_BULAN_EXPIRED));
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
        cbMetodeBayar.setValue(TransaksiPenjualan.DEFAULT_METODE_BAYAR);
        chkCatatLog.setSelected(true);
        resetErrorFormTransaksi();
    }

    private void resetErrorFormPelanggan() {
        tfRegIdPelanggan.setStyle("");    lblErrorRegId.setText("");
        tfRegNamaPelanggan.setStyle("");  lblErrorRegNama.setText("");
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
}