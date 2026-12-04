package model;

public class ItemReport {

    private int id;
    private String jenisLaporan;
    private String namaBarang;
    private String kategori;
    private String lokasi;
    private String tanggal;
    private String deskripsi;
    private String status;
    private String linkReferensi;

    // Constructor untuk laporan baru
    public ItemReport(
        String jenisLaporan,
        String namaBarang,
        String kategori,
        String lokasi,
        String tanggal,
        String deskripsi
    ) {
        this(
            jenisLaporan,
            namaBarang,
            kategori,
            lokasi,
            tanggal,
            deskripsi,
            null
        );
    }

    // Constructor untuk laporan baru dengan link referensi
    public ItemReport(
        String jenisLaporan,
        String namaBarang,
        String kategori,
        String lokasi,
        String tanggal,
        String deskripsi,
        String linkReferensi
    ) {
        this.jenisLaporan = jenisLaporan;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.lokasi = lokasi;
        this.tanggal = tanggal;
        this.deskripsi = deskripsi;
        this.status = "Menunggu verifikasi";
        this.linkReferensi = linkReferensi;
    }

    // Constructor untuk laporan dari database
    public ItemReport(
        int id,
        String jenisLaporan,
        String namaBarang,
        String kategori,
        String lokasi,
        String tanggal,
        String deskripsi,
        String status
    ) {
        this(
            id,
            jenisLaporan,
            namaBarang,
            kategori,
            lokasi,
            tanggal,
            deskripsi,
            status,
            null
        );
    }

    // Constructor untuk laporan dari database beserta link
    public ItemReport(
        int id,
        String jenisLaporan,
        String namaBarang,
        String kategori,
        String lokasi,
        String tanggal,
        String deskripsi,
        String status,
        String linkReferensi
    ) {
        this.id = id;
        this.jenisLaporan = jenisLaporan;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.lokasi = lokasi;
        this.tanggal = tanggal;
        this.deskripsi = deskripsi;
        this.status = status;
        this.linkReferensi = linkReferensi;
    }

    public int getId() {
        return id;
    }

    public String getJenisLaporan() {
        return jenisLaporan;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getStatus() {
        return status;
    }

    public String getLinkReferensi() {
        return linkReferensi;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setLinkReferensi(String linkReferensi) {
        this.linkReferensi = linkReferensi;
    }
}
