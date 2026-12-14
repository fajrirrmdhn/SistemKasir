package mycompany.sistemkasir.model;

/**
 * Entitas produk kategori elektronik yang memiliki masa garansi.
 */
public class ProdukElektronik extends Produk implements Garansi {
    private static final long serialVersionUID = 1L;

    private final String garansi;

    /**
     * Membuat objek produk elektronik dengan catatan dan status default.
     *
     * @param namaProduk  nama barang elektronik
     * @param hargaProduk harga satuan
     * @param stok        jumlah stok awal
     * @param garansi     informasi masa garansi (tidak boleh kosong)
     * @throws IllegalArgumentException jika masa garansi kosong atau atribut tidak valid
     */
    public ProdukElektronik(String namaProduk, int hargaProduk, int stok, String garansi) {
        this(namaProduk, hargaProduk, stok, garansi, "-", true);
    }

    /**
     * Membuat objek produk elektronik secara lengkap.
     *
     * @param namaProduk  nama barang elektronik
     * @param hargaProduk harga satuan
     * @param stok        jumlah stok awal
     * @param garansi     informasi masa garansi (tidak boleh kosong)
     * @param catatan     catatan opsional
     * @param aktif       status siap jual
     * @throws IllegalArgumentException jika masa garansi kosong atau atribut tidak valid
     */
    public ProdukElektronik(String namaProduk, int hargaProduk, int stok,
                            String garansi, String catatan, boolean aktif) {
        super(namaProduk, hargaProduk, stok, catatan, aktif);
        if (garansi == null || garansi.isBlank()) {
            throw new IllegalArgumentException("Masa garansi produk elektronik wajib diisi.");
        }
        this.garansi = garansi.trim();
    }

    /** @return masa garansi produk */
    public String getGaransi() {
        return this.garansi;
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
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