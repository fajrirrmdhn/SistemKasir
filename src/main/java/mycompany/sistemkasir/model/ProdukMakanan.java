package mycompany.sistemkasir.model;

/**
 * Entitas produk kategori makanan yang memiliki tanggal kedaluwarsa.
 */
public class ProdukMakanan extends Produk implements Kedaluwarsa {
    private static final long serialVersionUID = 1L;

    private final String exp;

    /**
     * Membuat objek produk makanan dengan catatan dan status default.
     *
     * @param namaProduk  nama makanan
     * @param hargaProduk harga satuan
     * @param stok        jumlah stok awal
     * @param exp         tanggal kedaluwarsa (format YYYY-MM-DD)
     * @throws IllegalArgumentException jika atribut produk atau tanggal expired kosong
     */
    public ProdukMakanan(String namaProduk, int hargaProduk, int stok, String exp) {
        this(namaProduk, hargaProduk, stok, exp, "-", true);
    }

    /**
     * Membuat objek produk makanan secara lengkap.
     *
     * @param namaProduk  nama makanan
     * @param hargaProduk harga satuan
     * @param stok        jumlah stok awal
     * @param exp         tanggal kedaluwarsa (tidak boleh kosong)
     * @param catatan     catatan opsional
     * @param aktif       status siap jual
     * @throws IllegalArgumentException jika tanggal expired kosong atau atribut tidak valid
     */
    public ProdukMakanan(String namaProduk, int hargaProduk, int stok,
                         String exp, String catatan, boolean aktif) {
        super(namaProduk, hargaProduk, stok, catatan, aktif);
        if (exp == null || exp.isBlank()) {
            throw new IllegalArgumentException("Tanggal expired produk makanan wajib diisi.");
        }
        this.exp = exp.trim();
    }

    /** @return tanggal kedaluwarsa produk */
    public String getExp() {
        return this.exp;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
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