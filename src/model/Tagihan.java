package model;
import java.math.BigDecimal;

public class Tagihan {
    private int id, mahasiswaId, periodeId;
    private String nim, nama, namaPeriode, jenis, status;
    private Integer totalSks;
    private BigDecimal jumlah, sudahDibayar, sisa;

    public Tagihan(int id, int mahasiswaId, int periodeId, String nim, String nama, 
                   String namaPeriode, String jenis, Integer totalSks, 
                   BigDecimal jumlah, BigDecimal sudahDibayar, BigDecimal sisa, String status) {
        this.id = id;
        this.mahasiswaId = mahasiswaId;
        this.periodeId = periodeId;
        this.nim = nim;
        this.nama = nama;
        this.namaPeriode = namaPeriode;
        this.jenis = jenis;
        this.totalSks = totalSks;
        this.jumlah = jumlah;
        this.sudahDibayar = sudahDibayar;
        this.sisa = sisa;
        this.status = status;
    }

    // --- METHOD GETTER ---
    public int getId() { return id; }
    public int getMahasiswaId() { return mahasiswaId; }
    public int getPeriodeId() { return periodeId; }
    public String getNim() { return nim; }
    public String getNama() { return nama; }
    public String getNamaPeriode() { return namaPeriode; }
    public String getJenis() { return jenis; }
    public Integer getTotalSks() { return totalSks; }
    public BigDecimal getJumlah() { return jumlah; }
    public BigDecimal getSudahDibayar() { return sudahDibayar; }
    public BigDecimal getSisa() { return sisa; }
    public String getStatus() { return status; }
}