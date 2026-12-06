package mycompany.sistemkasir;

public class ProdukMakanan extends Produk implements Kedaluwarsa {
    private static final long serialVersionUID = 1L;
    private String exp;

    public ProdukMakanan(String namaProduk, int hargaProduk, int stok, String exp) {
        super(namaProduk, hargaProduk, stok);
        this.exp = exp;
    }

    public ProdukMakanan(String namaProduk, int hargaProduk, int stok, String exp, String catatan, boolean aktif) {
        super(namaProduk, hargaProduk, stok, catatan, aktif);
        this.exp = exp;
    }

    public String getExp() {
        return this.exp;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Nama Barang: " + getNama());
        System.out.println("Harga Barang: " + getHarga());
        System.out.println("Stok Barang: " + getStok());
        System.out.println("Tanggal Expired: " + this.exp);
    }

    @Override
    public String getInfoTeks() {
        return "[MAKANAN]\n"
             + super.getInfoTeks() + "\n"
             + "Tgl Expired   : " + this.exp;
    }

    @Override
    public void prosesRetur() {
        System.out.println("Barang Diretur Karena Sudah Kedaluwarsa");
    }

    @Override
    public void cekKedaluwarsa() {
        System.out.println("Mengecek Kelayakan Makanan");
    }
}