package mycompany.sistemkasir;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPenjualan {

    public static void prosesTransaksi(Pelanggan pelanggan, Produk produk, int jumlah) throws Exception {
        String struk = prosesTransaksiGUI(pelanggan, produk, jumlah);
        System.out.println(struk);
    }

    public static String prosesTransaksiGUI(Pelanggan pelanggan, Produk produk, int jumlah) throws Exception {
        return prosesTransaksiGUI(pelanggan, produk, jumlah, "Tunai", true);
    }

    public static String prosesTransaksiGUI(Pelanggan pelanggan, Produk produk, int jumlah,
                                            String metodePembayaran, boolean catatLog) throws Exception {
        if (!produk.isAktif()) {
            throw new IllegalArgumentException("Produk '" + produk.getNama() + "' sedang nonaktif / tidak dijual.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0!");
        }
        if (jumlah > produk.getStok()) {
            throw new IllegalArgumentException("Stok tidak mencukupi! Stok tersedia: " + produk.getStok());
        }

        int total = produk.getHarga() * jumlah;
        produk.setStok(produk.getStok() - jumlah);

        String metode = (metodePembayaran == null || metodePembayaran.isEmpty()) ? "Tunai" : metodePembayaran;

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
            try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
                String log = "Pelanggan: " + pelanggan.getNamaPelanggan() + " (" + pelanggan.getIdPelanggan() + ")"
                        + " | Produk: " + produk.getNama()
                        + " | Jumlah: " + jumlah
                        + " | Metode: " + metode
                        + " | Total: Rp " + total + "\n";
                pipaTulis.write(log);
                struk.append("-> Riwayat transaksi berhasil dicatat ke 'log_transaksi.txt'.");
            } catch (IOException e) {
                struk.append("Peringatan: Gagal menulis log transaksi ke file. ").append(e.getMessage());
            }
        } else {
            struk.append("-> Transaksi diproses tanpa pencatatan log file.");
        }

        return struk.toString();
    }
}