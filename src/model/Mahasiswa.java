package model;

import java.time.LocalDate;

public class Mahasiswa {
    private int id, userId, prodiId, angkatan;
    private Integer dosenWaliId;
    private String namaProdi, namaDosenWali, nim, nama, tempatLahir, nik, noHp, email, alamat;
    private LocalDate tglLahir, batasAkhirStudi;
    private boolean aktif;

    public Mahasiswa(int id, int userId, int prodiId, String namaProdi,
                     Integer dosenWaliId, String namaDosenWali, String nim, String nama,
                     String tempatLahir, LocalDate tglLahir, String nik, String noHp,
                     String email, String alamat, int angkatan, LocalDate batasAkhirStudi,
                     boolean aktif) {
        this.id = id; this.userId = userId; this.prodiId = prodiId; this.namaProdi = namaProdi;
        this.dosenWaliId = dosenWaliId; this.namaDosenWali = namaDosenWali;
        this.nim = nim; this.nama = nama; this.tempatLahir = tempatLahir;
        this.tglLahir = tglLahir; this.nik = nik; this.noHp = noHp; this.email = email;
        this.alamat = alamat; this.angkatan = angkatan;
        this.batasAkhirStudi = batasAkhirStudi; this.aktif = aktif;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getProdiId() { return prodiId; }
    public String getNamaProdi() { return namaProdi; }
    public Integer getDosenWaliId() { return dosenWaliId; }
    public String getNamaDosenWali() { return namaDosenWali; }
    public String getNim() { return nim; }
    public String getNama() { return nama; }
    public String getTempatLahir() { return tempatLahir; }
    public LocalDate getTglLahir() { return tglLahir; }
    public String getNik() { return nik; }
    public String getNoHp() { return noHp; }
    public String getEmail() { return email; }
    public String getAlamat() { return alamat; }
    public int getAngkatan() { return angkatan; }
    public LocalDate getBatasAkhirStudi() { return batasAkhirStudi; }
    public boolean isAktif() { return aktif; }
}