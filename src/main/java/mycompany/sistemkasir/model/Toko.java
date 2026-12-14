package mycompany.sistemkasir.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Pengelola utama lapisan Model (Repository & Business Logic) pada Sistem Kasir.
 * Mengelola daftar {@link Produk}, data {@link Pelanggan}, pemrosesan transaksi/retur,
 * ekspor laporan, serta persistensi data menggunakan File I/O (Object Serialization).
 *
 * @author Fajri Ramadhan
 * @version 2.0
 */
public class Toko {

    public static final String DEFAULT_FILE_DATABASE = "data_toko.dat";
    public static final String DEFAULT_FILE_LOG = TransaksiPenjualan.DEFAULT_FILE_LOG;
    public static final String DEFAULT_KODE_MESIN = "POS-01";

    public static final String OPSI_LAPORAN_PRODUK_TXT = "Laporan Produk (.txt)";
    public static final String OPSI_LAPORAN_PELANGGAN_TXT = "Laporan Pelanggan (.txt)";
    public static final String OPSI_LAPORAN_PRODUK_CSV = "Laporan Produk (.csv)";

    private static final String FILE_LAPORAN_PRODUK_TXT = "laporan_produk.txt";
    private static final String FILE_LAPORAN_PELANGGAN_TXT = "laporan_pelanggan.txt";
    private static final String FILE_LAPORAN_PRODUK_CSV = "laporan_produk.csv";

    private final String namaToko;
    private final String fileDatabase;
    private final String fileLog;
    private final MesinKasir mesinKasirUtama;
    private ArrayList<Produk> daftarProduk;
    private HashMap<String, Pelanggan> dataPelanggan;

    /**
     * Membuat instance {@link Toko} dengan konfigurasi berkas penyimpanan default.
     *
     * @param namaToko nama resmi toko
     */
    public Toko(String namaToko) {
        this(namaToko, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    /**
     * Membuat instance {@link Toko} dengan berkas database dan log yang dapat dikustomisasi
     * untuk kebutuhan pengujian terisolasi.
     *
     * @param namaToko     nama resmi toko
     * @param fileDatabase jalur berkas serialisasi (.dat)
     * @param fileLog      jalur berkas catatan transaksi (.txt)
     */
    public Toko(String namaToko, String fileDatabase, String fileLog) {
        this.namaToko = (namaToko == null || namaToko.isBlank()) ? "Sistem Kasir" : namaToko.trim();
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.mesinKasirUtama = new MesinKasir(DEFAULT_KODE_MESIN);
        this.daftarProduk = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    /** @return nama toko */
    public String getNamaToko() {
        return namaToko;
    }

    /** @return kode mesin kasir aktif */
    public String getKodeMesin() {
        return mesinKasirUtama.getKodeMesin();
    }

    /** @return jalur berkas database (.dat) yang digunakan */
    public String getFileDatabase() {
        return fileDatabase;
    }

    /**
     * Menginisialisasi operasional toko dan menyalakan mesin kasir.
     */
    public void bukaToko() {
        System.out.println("\n*** Menginisialisasi Sistem Kasir " + namaToko + " ***");
        mesinKasirUtama.nyalakanMesin();
    }

    // ==================== MANAJEMEN PRODUK ====================

    /**
     * Menambahkan produk baru ke toko setelah memvalidasi keunikan nama produk.
     *
     * @param produk objek {@link Produk} yang akan ditambahkan
     * @throws IllegalArgumentException jika produk null atau nama produk sudah terdaftar
     */
    public void tambahProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (isProdukSudahAda(produk.getNama())) {
            throw new IllegalArgumentException("Produk '" + produk.getNama() + "' sudah terdaftar!");
        }
        daftarProduk.add(produk);
    }

    /**
     * Mengecek apakah nama produk sudah terdaftar (tidak peka huruf besar/kecil).
     *
     * @param namaProduk nama produk yang diperiksa
     * @return {@code true} jika produk sudah ada
     */
    public boolean isProdukSudahAda(String namaProduk) {
        if (namaProduk == null || namaProduk.isBlank()) {
            return false;
        }
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(namaProduk.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Menghapus produk berdasarkan nama.
     *
     * @param namaProduk nama produk yang akan dihapus
     * @return {@code true} jika produk ditemukan dan berhasil dihapus
     */
    public boolean hapusProduk(String namaProduk) {
        if (namaProduk == null || namaProduk.isBlank()) {
            return false;
        }
        for (int i = 0; i < daftarProduk.size(); i++) {
            if (daftarProduk.get(i).getNama().equalsIgnoreCase(namaProduk.trim())) {
                daftarProduk.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Memperbarui stok suatu produk dengan validasi aturan domain pada {@link Produk}.
     *
     * @param namaProduk nama produk target
     * @param stokBaru   jumlah stok baru (0–10.000)
     * @return objek produk yang telah diperbarui
     * @throws ProdukTidakDitemukanException jika produk tidak ditemukan
     * @throws IllegalArgumentException      jika nilai stok di luar rentang valid
     */
    public Produk updateStokProduk(String namaProduk, int stokBaru) throws ProdukTidakDitemukanException {
        Produk target = cariProduk(namaProduk);
        target.setStok(stokBaru);
        return target;
    }

    /**
     * Mencari produk secara tepat berdasarkan nama.
     *
     * @param namaProduk nama produk yang dicari
     * @return objek {@link Produk} yang ditemukan
     * @throws ProdukTidakDitemukanException jika produk tidak terdaftar di sistem
     */
    public Produk cariProduk(String namaProduk) throws ProdukTidakDitemukanException {
        if (namaProduk == null || namaProduk.isBlank()) {
            throw new ProdukTidakDitemukanException("Nama produk pencarian tidak boleh kosong.");
        }
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(namaProduk.trim())) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Gagal: Produk '" + namaProduk + "' tidak terdaftar!");
    }

    /**
     * Mengembalikan daftar seluruh produk secara read-only untuk menjaga enkapsulasi Model.
     *
     * @return daftar produk tak dapat diubah ({@code unmodifiableList})
     */
    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(this.daftarProduk);
    }

    /**
     * Memfilter produk berdasarkan kata kunci nama atau kategori ("Makanan"/"Elektronik").
     *
     * @param keyword kata kunci pencarian
     * @return daftar produk hasil filter secara read-only
     */
    public List<Produk> filterProduk(String keyword) {
        List<Produk> hasil = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            hasil.addAll(daftarProduk);
            return Collections.unmodifiableList(hasil);
        }
        String kata = keyword.trim().toLowerCase();
        for (Produk p : daftarProduk) {
            boolean cocokNama = p.getNama().toLowerCase().contains(kata);
            boolean cocokJenis = (p instanceof ProdukMakanan && "makanan".contains(kata))
                              || (p instanceof ProdukElektronik && "elektronik".contains(kata));
            if (cocokNama || cocokJenis) {
                hasil.add(p);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    /** @return jumlah produk terdaftar */
    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    // ==================== MANAJEMEN PELANGGAN ====================

    /**
     * Mendaftarkan pelanggan baru dengan penegakan keunikan ID pelanggan.
     *
     * @param pelanggan objek {@link Pelanggan} baru
     * @throws IllegalArgumentException jika pelanggan null atau ID sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (isPelangganSudahAda(pelanggan.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID '" + pelanggan.getIdPelanggan() + "' sudah terdaftar (duplikasi ditolak)!");
        }
        dataPelanggan.put(pelanggan.getIdPelanggan().toUpperCase(), pelanggan);
    }

    /**
     * Mengecek apakah ID pelanggan sudah terdaftar.
     *
     * @param id ID pelanggan
     * @return {@code true} jika ID telah ada
     */
    public boolean isPelangganSudahAda(String id) {
        return getPelanggan(id) != null;
    }

    /**
     * Mengambil data pelanggan berdasarkan ID (tidak peka huruf besar/kecil).
     *
     * @param id ID pelanggan
     * @return objek {@link Pelanggan} atau {@code null} jika tidak terdaftar
     */
    public Pelanggan getPelanggan(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String kunci = id.trim().toUpperCase();
        if (dataPelanggan.containsKey(kunci)) {
            return dataPelanggan.get(kunci);
        }
        for (String key : dataPelanggan.keySet()) {
            if (key.equalsIgnoreCase(kunci)) {
                return dataPelanggan.get(key);
            }
        }
        return null;
    }

    /**
     * Mengembalikan daftar seluruh pelanggan secara read-only.
     *
     * @return daftar pelanggan tak dapat diubah ({@code unmodifiableList})
     */
    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    /** @return jumlah pelanggan terdaftar */
    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    // ==================== TRANSAKSI & RETUR ====================

    /**
     * Memvalidasi aturan bisnis pembelian, memotong stok produk, dan mencatat log transaksi.
     *
     * @param idPelanggan      ID pelanggan pembeli
     * @param namaProduk       nama produk yang dibeli
     * @param jumlah           jumlah unit yang dibeli
     * @param metodePembayaran metode pembayaran
     * @param catatLog         {@code true} untuk mencatat ke berkas log
     * @return teks struk transaksi terformat
     * @throws ProdukTidakDitemukanException jika produk tidak ditemukan
     * @throws IOException                   jika gagal menulis ke berkas log
     * @throws IllegalArgumentException      jika pelanggan belum terdaftar atau stok/jumlah tidak valid
     * @throws IllegalStateException         jika produk berstatus nonaktif
     */
    public String prosesPembelian(String idPelanggan, String namaProduk, int jumlah,
                                  String metodePembayaran, boolean catatLog)
            throws ProdukTidakDitemukanException, IOException {
        Pelanggan pembeli = getPelanggan(idPelanggan);
        if (pembeli == null) {
            throw new IllegalArgumentException(
                    "Pelanggan dengan ID '" + idPelanggan + "' tidak terdaftar!");
        }
        Produk produk = cariProduk(namaProduk);
        return TransaksiPenjualan.prosesTransaksiGUI(
                pembeli, produk, jumlah, metodePembayaran, catatLog, fileLog);
    }

    /**
     * Memproses retur produk beserta pemanggilan kontrak interface ({@link Kedaluwarsa} atau {@link Garansi}).
     *
     * @param namaProduk nama produk yang diretur
     * @return ringkasan hasil proses retur untuk ditampilkan di antarmuka
     * @throws ProdukTidakDitemukanException jika produk tidak ditemukan
     */
    public String prosesReturProduk(String namaProduk) throws ProdukTidakDitemukanException {
        Produk produk = cariProduk(namaProduk);
        produk.prosesRetur();

        String detailRetur;
        if (produk instanceof ProdukMakanan) {
            ((ProdukMakanan) produk).cekKedaluwarsa();
            detailRetur = "Status Retur  : Barang diretur karena sudah kedaluwarsa.\n"
                        + "Aksi Interface: Mengecek kelayakan makanan (Kedaluwarsa).";
        } else if (produk instanceof ProdukElektronik) {
            ((ProdukElektronik) produk).klaimGaransi();
            detailRetur = "Status Retur  : Barang diretur karena klaim garansi.\n"
                        + "Aksi Interface: Klaim garansi sedang diproses (Garansi).";
        } else {
            detailRetur = "Status Retur  : Proses retur selesai.";
        }
        return "=== PROSES RETUR PRODUK ===\n\n" + produk.getInfoTeks() + "\n\n" + detailRetur;
    }

    // ==================== REPRESENTASI TEKS & EKSPOR LAPORAN ====================

    /** @return teks daftar seluruh produk terformat */
    public String getDaftarProdukTeks() {
        if (daftarProduk.isEmpty()) {
            return "Belum ada produk yang tersimpan di " + namaToko + ".";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== DAFTAR PRODUK ").append(namaToko.toUpperCase()).append(" ===\n\n");
        for (int i = 0; i < daftarProduk.size(); i++) {
            sb.append("[ No. ").append(i + 1).append(" ] ")
              .append(daftarProduk.get(i).getInfoTeks())
              .append("\n--------------------------------------------\n");
        }
        return sb.toString();
    }

    /**
     * Menghasilkan teks hasil pencarian produk berdasarkan kata kunci.
     *
     * @param keyword kata kunci pencarian
     * @return daftar produk yang cocok dalam format teks
     */
    public String cariProdukTeks(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getDaftarProdukTeks();
        }
        List<Produk> hasil = filterProduk(keyword);
        if (hasil.isEmpty()) {
            return "Produk dengan kata kunci \"" + keyword.trim() + "\" tidak ditemukan.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== HASIL PENCARIAN: \"").append(keyword.trim()).append("\" ===\n\n");
        for (int i = 0; i < hasil.size(); i++) {
            sb.append("[ No. ").append(i + 1).append(" ] ")
              .append(hasil.get(i).getInfoTeks())
              .append("\n--------------------------------------------\n");
        }
        return sb.toString();
    }

    /** @return teks daftar seluruh pelanggan terdaftar */
    public String getDaftarPelangganTeks() {
        if (dataPelanggan.isEmpty()) {
            return "Belum ada pelanggan terdaftar.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== DAFTAR PELANGGAN TERDAFTAR (Total: ")
          .append(dataPelanggan.size()).append(") ===\n\n");
        int no = 1;
        for (Pelanggan p : dataPelanggan.values()) {
            sb.append(no++).append(". ID: ").append(p.getIdPelanggan())
              .append(" | Nama: ").append(p.getNamaPelanggan())
              .append(" | Email: ").append(p.getEmail()).append("\n");
        }
        return sb.toString();
    }

    /** @return isi berkas log transaksi dalam format teks */
    public String getLogTransaksiTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RIWAYAT LOG TRANSAKSI (").append(fileLog).append(") ===\n\n");
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return sb.append("Belum ada log transaksi yang tercatat.").toString();
        }
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            int baris = 0;
            while (mesinBaca.hasNextLine()) {
                sb.append(++baris).append(". ").append(mesinBaca.nextLine()).append("\n");
            }
            if (baris == 0) {
                sb.append("File log masih kosong.");
            }
        } catch (FileNotFoundException e) {
            sb.append("Gagal membuka file log: ").append(e.getMessage());
        }
        return sb.toString();
    }

    /**
     * Mengekspor data produk atau pelanggan ke berkas eksternal (.txt / .csv).
     *
     * @param jenisLaporan pilihan format laporan
     * @return nama berkas laporan yang berhasil dibuat
     * @throws IOException jika terjadi kegagalan penulisan berkas
     */
    public String eksporLaporan(String jenisLaporan) throws IOException {
        String namaFile;
        String isi;

        if (OPSI_LAPORAN_PRODUK_TXT.equals(jenisLaporan)) {
            namaFile = FILE_LAPORAN_PRODUK_TXT;
            isi = getDaftarProdukTeks();
        } else if (OPSI_LAPORAN_PELANGGAN_TXT.equals(jenisLaporan)) {
            namaFile = FILE_LAPORAN_PELANGGAN_TXT;
            isi = getDaftarPelangganTeks();
        } else {
            namaFile = FILE_LAPORAN_PRODUK_CSV;
            StringBuilder csv = new StringBuilder("Nama,Jenis,Harga,Stok,Status,Keterangan,Catatan\n");
            for (Produk p : daftarProduk) {
                String jenis = (p instanceof ProdukMakanan) ? "Makanan" : "Elektronik";
                String ket = (p instanceof ProdukMakanan)
                        ? ((ProdukMakanan) p).getExp()
                        : ((ProdukElektronik) p).getGaransi();
                csv.append(String.format("\"%s\",%s,%d,%d,%s,\"%s\",\"%s\"\n",
                        p.getNama(), jenis, p.getHarga(), p.getStok(),
                        p.isAktif() ? "Aktif" : "Nonaktif", ket, p.getCatatan()));
            }
            isi = csv.toString();
        }

        try (FileWriter fw = new FileWriter(namaFile)) {
            fw.write(isi);
        }
        return namaFile;
    }

    // ==================== PERSISTENSI FILE I/O ====================

    /**
     * Menyimpan seluruh daftar produk dan pelanggan ke berkas biner (.dat) menggunakan try-with-resources.
     *
     * @throws IOException jika terjadi kegagalan penulisan berkas penyimpanan
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarProduk);
            oos.writeObject(this.dataPelanggan);
        }
    }

    /**
     * Memuat kembali daftar produk dan pelanggan dari berkas biner (.dat).
     *
     * @return {@code true} jika berkas ditemukan dan berhasil dimuat; {@code false} jika berkas belum ada
     * @throws IOException            jika terjadi kegagalan pembacaan berkas
     * @throws ClassNotFoundException jika struktur kelas di dalam berkas serialisasi tidak cocok
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(fileDatabase);
        if (!cekFile.exists()) {
            return false;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarProduk = (ArrayList<Produk>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            return true;
        }
    }
}