package model;

import java.math.BigDecimal;

public class PengaturanBiaya {
    private int id, periodeId;
    private Integer prodiId, angkatan;
    private String namaPeriode, namaProdi;
    private BigDecimal biayaRegUlang, biayaPerSks;

    public PengaturanBiaya(int id, int periodeId, String namaPeriode, Integer prodiId,
                           String namaProdi, Integer angkatan,
                           BigDecimal biayaRegUlang, BigDecimal biayaPerSks) {
        this.id = id; this.periodeId = periodeId; this.namaPeriode = namaPeriode;
        this.prodiId = prodiId; this.namaProdi = namaProdi; this.angkatan = angkatan;
        this.biayaRegUlang = biayaRegUlang; this.biayaPerSks = biayaPerSks;
    }

    public int getId() { return id; }
    public int getPeriodeId() { return periodeId; }
    public String getNamaPeriode() { return namaPeriode; }
    public Integer getProdiId() { return prodiId; }
    public String getNamaProdi() { return namaProdi; }
    public Integer getAngkatan() { return angkatan; }
    public BigDecimal getBiayaRegUlang() { return biayaRegUlang; }
    public BigDecimal getBiayaPerSks() { return biayaPerSks; }
}
