package mycompany.sistemkasir.model;

/**
 * Kelas utilitas perhitungan total pembayaran dengan penerapan method overloading.
 *
 * @author Fajri Ramadhan
 */
public class Transaksi {

    /**
     * Menghitung total pembayaran untuk satu unit barang.
     *
     * @param harga harga satuan barang
     * @return total pembayaran
     */
    public int hitungTotalPembayaran(int harga) {
        return hitungTotalPembayaran(harga, 1);
    }

    /**
     * Menghitung total pembayaran berdasarkan harga satuan dan jumlah pembelian.
     *
     * @param harga  harga satuan barang
     * @param jumlah jumlah unit barang yang dibeli
     * @return hasil perkalian harga dan jumlah
     * @throws IllegalArgumentException jika harga negatif atau jumlah tidak positif
     */
    public int hitungTotalPembayaran(int harga, int jumlah) {
        if (harga < 0 || jumlah <= 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif dan jumlah harus lebih dari 0.");
        }
        return harga * jumlah;
    }
}