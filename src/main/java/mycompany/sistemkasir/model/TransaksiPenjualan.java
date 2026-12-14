package mycompany.sistemkasir.model;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Layanan domain yang memvalidasi aturan bisnis transaksi penjualan,
 * mengurangi stok produk, menghasilkan struk, serta mencatat log ke berkas teks.
 */
public class TransaksiPenjualan {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";
    public static final String DEFAULT_METODE_BAYAR = "Tunai";

    /**
     * Memproses transaksi penjualan dengan berkas log default.
     *
     * @param pelanggan        objek pelanggan pembeli
     * @param produk           objek produk yang dibeli
     * @param jumlah           jumlah unit pembelian
     * @param metodePembayaran metode pembayaran yang dipilih
     * @param catatLog         {@code true} untuk mencatat transaksi ke berkas log
     * @return teks struk transaksi terformat
     * @throws IOException              jika terjadi kegagalan menulis ke berkas log
     * @throws IllegalArgumentException jika parameter tidak valid atau stok tidak mencukupi
     * @throws IllegalStateException    jika produk berstatus nonaktif
     */
    public static String prosesTransaksiGUI(Pelanggan pelanggan, Produk produk, int jumlah,
                                            String metodePembayaran, boolean catatLog) throws IOException {
        return prosesTransaksiGUI(pelanggan, produk, jumlah, metodePembayaran, catatLog, DEFAULT_FILE_LOG);
    }

    /**
     * Memproses transaksi penjualan dengan jalur berkas log yang dapat dikonfigurasi
     * (mendukung isolasi pengujian unit dan integrasi).
     *
     * @param pelanggan        objek pelanggan pembeli
     * @param produk           objek produk yang dibeli
     * @param jumlah           jumlah unit pembelian
     * @param metodePembayaran metode pembayaran yang dipilih
     * @param catatLog         {@code true} untuk mencatat transaksi ke berkas log
     * @param pathLog          jalur berkas log tujuan
     * @return teks struk transaksi terformat
     * @throws IOException              jika terjadi kesalahan I/O saat menulis berkas log
     * @throws IllegalArgumentException jika pelanggan/produk null, jumlah <= 0, atau stok kurang
     * @throws IllegalStateException    jika produk sedang nonaktif
     */
    public static String prosesTransaksiGUI(Pelanggan pelanggan, Produk produk, int jumlah,
                                            String metodePembayaran, boolean catatLog,
                                            String pathLog) throws IOException {
        if (pelanggan == null || produk == null) {
            throw new IllegalArgumentException("Data pelanggan dan produk tidak boleh kosong.");
        }
        if (!produk.isAktif()) {
            throw new IllegalStateException("Produk '" + produk.getNama() + "' sedang nonaktif / tidak dijual.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0!");
        }
        if (jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Stok tidak mencukupi! Stok tersedia: " + produk.getStok());
        }

        int total = produk.getHarga() * jumlah;
        produk.setStok(produk.getStok() - jumlah);

        String metode = (metodePembayaran == null || metodePembayaran.isBlank())
                ? DEFAULT_METODE_BAYAR
                : metodePembayaran.trim();

        StringBuilder struk = new StringBuilder();
        struk.append("==========================================\n")
             .append("             STRUK TRANSAKSI              \n")
             .append("==========================================\n")
             .append("ID Pelanggan   : ").append(pelanggan.getIdPelanggan()).append("\n")
             .append("Nama Pelanggan : ").append(pelanggan.getNamaPelanggan()).append("\n")
             .append("Item Dibeli    : ").append(produk.getNama()).append("\n")
             .append("Harga Satuan   : Rp ").append(produk.getHarga()).append("\n")
             .append("Jumlah Beli    : ").append(jumlah).append("\n")
             .append("Metode Bayar   : ").append(metode).append("\n")
             .append("Total Bayar    : Rp ").append(total).append("\n")
             .append("Sisa Stok      : ").append(produk.getStok()).append("\n")
             .append("Status         : Transaksi Berhasil!\n")
             .append("==========================================\n");

        if (catatLog) {
            try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
                String log = "Pelanggan: " + pelanggan.getNamaPelanggan() + " (" + pelanggan.getIdPelanggan() + ")"
                        + " | Produk: " + produk.getNama()
                        + " | Jumlah: " + jumlah
                        + " | Metode: " + metode
                        + " | Total: Rp " + total + "\n";
                pipaTulis.write(log);
            }
            struk.append("-> Riwayat transaksi berhasil dicatat ke '").append(pathLog).append("'.");
        } else {
            struk.append("-> Transaksi diproses tanpa pencatatan log file.");
        }

        return struk.toString();
    }
}