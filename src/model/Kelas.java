package model;

import java.time.LocalTime;

public class Kelas {
    private int id, matakuliahId, periodeId, dosenId, ruangId, kapasitas, jumlahTerisi;
    private String namaKelas, hari, labelPeriode, labelMk, namaDosen, kodeRuang;
    private LocalTime jamMulai, jamSelesai;

    public Kelas(int id, int matakuliahId, int periodeId, int dosenId, int ruangId,
                 String namaKelas, String hari, LocalTime jamMulai, LocalTime jamSelesai,
                 int kapasitas, int jumlahTerisi, String labelPeriode, String labelMk,
                 String namaDosen, String kodeRuang) {
        this.id = id; this.matakuliahId = matakuliahId; this.periodeId = periodeId;
        this.dosenId = dosenId; this.ruangId = ruangId; this.namaKelas = namaKelas;
        this.hari = hari; this.jamMulai = jamMulai; this.jamSelesai = jamSelesai;
        this.kapasitas = kapasitas; this.jumlahTerisi = jumlahTerisi;
        this.labelPeriode = labelPeriode; this.labelMk = labelMk;
        this.namaDosen = namaDosen; this.kodeRuang = kodeRuang;
    }

    public int getId() { return id; }
    public int getMatakuliahId() { return matakuliahId; }
    public int getPeriodeId() { return periodeId; }
    public int getDosenId() { return dosenId; }
    public int getRuangId() { return ruangId; }
    public String getNamaKelas() { return namaKelas; }
    public String getHari() { return hari; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public int getKapasitas() { return kapasitas; }
    public int getJumlahTerisi() { return jumlahTerisi; }
    public String getLabelPeriode() { return labelPeriode; }
    public String getLabelMk() { return labelMk; }
    public String getNamaDosen() { return namaDosen; }
    public String getKodeRuang() { return kodeRuang; }
}