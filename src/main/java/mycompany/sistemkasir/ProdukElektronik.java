package mycompany.sistemkasir;

public class ProdukElektronik extends Produk implements Garansi {
    private static final long serialVersionUID = 1L;
    private String garansi;

    public ProdukElektronik(String namaProduk, int hargaProduk, int stok, String garansi) {
        super(namaProduk, hargaProduk, stok);
        this.garansi = garansi;
    }

    public ProdukElektronik(String namaProduk, int hargaProduk, int stok, String garansi, String catatan, boolean aktif) {
        super(namaProduk, hargaProduk, stok, catatan, aktif);
        this.garansi = garansi;
    }

    public String getGaransi() {
        return this.garansi;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Nama Barang: " + getNama());
        System.out.println("Harga Barang: " + getHarga());
        System.out.println("Stok Barang: " + getStok());
        System.out.println("Garansi: " + this.garansi);
    }

    @Override
    public String getInfoTeks() {
        return "[ELEKTRONIK]\n"
             + super.getInfoTeks() + "\n"
             + "Garansi       : " + this.garansi;
    }

    @Override
    public void prosesRetur() {
        System.out.println("Barang Diretur Karena Klaim Garansi");
    }

    @Override
    public void klaimGaransi() {
        System.out.println("Klaim Garansi sedang Diproses");
    }
}