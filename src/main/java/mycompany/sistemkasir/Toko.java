package mycompany.sistemkasir;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Toko {
    private String namaToko;
    private MesinKasir mesinKasirUtama;
    private ArrayList<Produk> daftarProduk;
    private HashMap<String, Pelanggan> dataPelanggan;

    public Toko(String namaToko) {
        this.namaToko = namaToko;
        this.mesinKasirUtama = new MesinKasir("POS-01");
        this.daftarProduk = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public String getNamaToko() {
        return namaToko;
    }

    public String getKodeMesin() {
        return mesinKasirUtama.getKodeMesin();
    }

    public void bukaToko() {
        System.out.println("\n*** Menginisialisasi Sistem Kasir " + namaToko + " ***");
        mesinKasirUtama.nyalakanMesin();
    }

    public void tambahProduk(Produk p) {
        daftarProduk.add(p);
        System.out.println("Sukses! Produk '" + p.getNama() + "' berhasil ditambahkan ke toko.");
    }

    public boolean isProdukSudahAda(String namaProduk) {
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(namaProduk.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean hapusProduk(String namaProduk) {
        for (int i = 0; i < daftarProduk.size(); i++) {
            if (daftarProduk.get(i).getNama().equalsIgnoreCase(namaProduk.trim())) {
                daftarProduk.remove(i);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Produk> getDaftarProduk() {
        return daftarProduk;
    }

    public void lihatSemuaProduk() {
        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarProduk.size(); i++) {
            System.out.println("\n[ No. " + (i + 1) + " ]");
            daftarProduk.get(i).tampilkanInfo();
        }
    }

    public Produk cariProduk(String namaProduk) throws ProdukTidakDitemukanException {
        for (Produk p : daftarProduk) {
            if (p.getNama().equalsIgnoreCase(namaProduk.trim())) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Gagal: Produk '" + namaProduk + "' tidak terdaftar!");
    }

    public Produk getProdukInt(int index) {
        return daftarProduk.get(index);
    }

    public int getJumlahProduk() {
        return daftarProduk.size();
    }

    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    public boolean isPelangganSudahAda(String id) {
        for (String key : dataPelanggan.keySet()) {
            if (key.equalsIgnoreCase(id.trim())) {
                return true;
            }
        }
        return false;
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan().toUpperCase(), p);
        System.out.println("Berhasil menambahkan pelanggan baru!");
    }

    public void cariPelanggan(String id) {
        Pelanggan p = getPelanggan(id);
        if (p != null) {
            System.out.println("Ditemukan! ID: " + p.getIdPelanggan() + " | Nama: " + p.getNamaPelanggan());
        } else {
            System.out.println("Pelanggan dengan ID '" + id + "' tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNamaPelanggan());
        }
    }

    public Pelanggan getPelanggan(String id) {
        if (id == null) return null;
        if (dataPelanggan.containsKey(id)) {
            return dataPelanggan.get(id);
        }
        for (String key : dataPelanggan.keySet()) {
            if (key.equalsIgnoreCase(id.trim())) {
                return dataPelanggan.get(key);
            }
        }
        return null;
    }

    // ==================== METHOD HELPER GUI JAVAFX ====================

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

    public ArrayList<Produk> filterProduk(String keyword) {
        ArrayList<Produk> hasil = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            hasil.addAll(daftarProduk);
            return hasil;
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
        return hasil;
    }

    public String cariProdukTeks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getDaftarProdukTeks();
        }
        ArrayList<Produk> hasil = filterProduk(keyword);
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

    public String getLogTransaksiTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RIWAYAT LOG TRANSAKSI (log_transaksi.txt) ===\n\n");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                return sb.append("Belum ada log transaksi yang tercatat.").toString();
            }
            try (Scanner mesinBaca = new Scanner(fileLog)) {
                int baris = 0;
                while (mesinBaca.hasNextLine()) {
                    sb.append(++baris).append(". ").append(mesinBaca.nextLine()).append("\n");
                }
                if (baris == 0) {
                    sb.append("File log masih kosong.");
                }
            }
        } catch (FileNotFoundException e) {
            sb.append("Gagal membuka file log: ").append(e.getMessage());
        }
        return sb.toString();
    }

    // ==================== EKSPOR LAPORAN (CHOICE DIALOG) ====================

    public String eksporLaporan(String jenisLaporan) throws IOException {
        String namaFile;
        String isi;

        if ("Laporan Produk (.txt)".equals(jenisLaporan)) {
            namaFile = "laporan_produk.txt";
            isi = getDaftarProdukTeks();
        } else if ("Laporan Pelanggan (.txt)".equals(jenisLaporan)) {
            namaFile = "laporan_pelanggan.txt";
            isi = getDaftarPelangganTeks();
        } else {
            namaFile = "laporan_produk.csv";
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

    // ==================== FILE I/O SERIALIZATION ====================

    public void simpanDataDenganException() throws IOException {
        try (FileOutputStream fileKeluar = new FileOutputStream("data_toko.dat");
             ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar)) {
            mesinPembeku.writeObject(this.daftarProduk);
            mesinPembeku.writeObject(this.dataPelanggan);
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan ke 'data_toko.dat'!");
        }
    }

    public void simpanDataKeFile() {
        try {
            simpanDataDenganException();
        } catch (IOException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        try {
            File cekFile = new File("data_toko.dat");
            if (!cekFile.exists()) {
                System.out.println("-> [SYSTEM LOG] File 'data_toko.dat' belum ditemukan. Memuat data awal default...");
                return false;
            }
            try (FileInputStream fileMasuk = new FileInputStream(cekFile);
                 ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk)) {
                this.daftarProduk = (ArrayList<Produk>) mesinPembangkit.readObject();
                this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();
            }
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari 'data_toko.dat'!");
            return true;
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n=== RIWAYAT LOG TRANSAKSI (log_transaksi.txt) ===");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi yang tercatat.");
                return;
            }
            try (Scanner mesinBaca = new Scanner(fileLog)) {
                while (mesinBaca.hasNextLine()) {
                    System.out.println(mesinBaca.nextLine());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }
}