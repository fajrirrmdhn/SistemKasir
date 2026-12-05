/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mycompany.sistemkasir;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPenjualan {

    public static void prosesTransaksi(Pelanggan pelanggan, Produk produk, int jumlah) throws Exception {
        String struk = prosesTransaksiGUI(pelanggan, produk, jumlah);
        System.out.println(struk);
    }

    // Method helper GUI yang mengembalikan struk sebagai String
    public static String prosesTransaksiGUI(Pelanggan pelanggan, Produk produk, int jumlah) throws Exception {
        if (jumlah <= 0) {
            throw new Exception("Jumlah barang harus lebih dari 0!");
        }
        if (jumlah > produk.getStok()) {
            throw new Exception("Stok tidak mencukupi! Stok tersedia: " + produk.getStok());
        }

        int total = produk.getHarga() * jumlah;
        produk.setStok(produk.getStok() - jumlah);

        StringBuilder struk = new StringBuilder();
        struk.append("==========================================\n")
             .append("             STRUK TRANSAKSI              \n")
             .append("==========================================\n")
             .append("ID Pelanggan   : ").append(pelanggan.getIdPelanggan()).append("\n")
             .append("Nama Pelanggan : ").append(pelanggan.getNamaPelanggan()).append("\n")
             .append("Item Dibeli    : ").append(produk.getNama()).append("\n")
             .append("Harga Satuan   : Rp ").append(produk.getHarga()).append("\n")
             .append("Jumlah Beli    : ").append(jumlah).append("\n")
             .append("Total Bayar    : Rp ").append(total).append("\n")
             .append("Sisa Stok      : ").append(produk.getStok()).append("\n")
             .append("Status         : Transaksi Berhasil!\n")
             .append("==========================================\n");

        try {
            FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true);
            String log = "Pelanggan: " + pelanggan.getNamaPelanggan() + " (" + pelanggan.getIdPelanggan() + ")"
                    + " | Produk: " + produk.getNama()
                    + " | Jumlah: " + jumlah
                    + " | Total: Rp " + total + "\n";
            pipaTulis.write(log);
            pipaTulis.close();
            struk.append("-> Riwayat transaksi berhasil dicatat ke 'log_transaksi.txt'.");
        } catch (IOException e) {
            struk.append("Peringatan: Gagal menulis log transaksi ke file. ").append(e.getMessage());
        }

        return struk.toString();
    }

}