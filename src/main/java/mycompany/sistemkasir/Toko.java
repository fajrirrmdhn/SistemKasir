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
            if (p.getNama().equalsIgnoreCase(namaProduk)) {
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

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("Berhasil menambahkan pelanggan baru!");
    }

    public void cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            Pelanggan p = dataPelanggan.get(id);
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
        return dataPelanggan.get(id);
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

    public String cariProdukTeks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getDaftarProdukTeks();
        }
        String kata = keyword.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        int jumlahKetemu = 0;

        sb.append("=== HASIL PENCARIAN: \"").append(keyword.trim()).append("\" ===\n\n");
        for (int i = 0; i < daftarProduk.size(); i++) {
            Produk p = daftarProduk.get(i);
            boolean cocokNama = p.getNama().toLowerCase().contains(kata);
            boolean cocokJenis = (p instanceof ProdukMakanan && "makanan".contains(kata))
                              || (p instanceof ProdukElektronik && "elektronik".contains(kata));

            if (cocokNama || cocokJenis) {
                jumlahKetemu++;
                sb.append("[ No. ").append(i + 1).append(" ] ")
                  .append(p.getInfoTeks())
                  .append("\n--------------------------------------------\n");
            }
        }

        if (jumlahKetemu == 0) {
            return "Produk dengan kata kunci \"" + keyword.trim() + "\" tidak ditemukan.";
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
              .append(" | Nama: ").append(p.getNamaPelanggan()).append("\n");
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
            Scanner mesinBaca = new Scanner(fileLog);
            int baris = 0;
            while (mesinBaca.hasNextLine()) {
                sb.append(++baris).append(". ").append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
            if (baris == 0) {
                sb.append("File log masih kosong.");
            }
        } catch (FileNotFoundException e) {
            sb.append("Gagal membuka file log: ").append(e.getMessage());
        }
        return sb.toString();
    }

    // ==================== FILE I/O SERIALIZATION ====================

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_toko.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarProduk);
            mesinPembeku.writeObject(this.dataPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data produk & pelanggan berhasil disimpan (Serialization) ke dalam 'data_toko.dat'!");
        } catch (Exception e) {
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

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarProduk = (ArrayList<Produk>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang (Deserialization) dari 'data_toko.dat'!");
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

            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }

}