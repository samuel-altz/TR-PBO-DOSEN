package model;

public class Dosen {
    private int id, userId, prodiId;
    private String namaProdi, nidn, nama, email, noHp, jabatan;
    private boolean aktif;

    public Dosen(int id, int userId, int prodiId, String namaProdi, String nidn, String nama,
                 String email, String noHp, String jabatan, boolean aktif) {
        this.id = id; this.userId = userId; this.prodiId = prodiId; this.namaProdi = namaProdi;
        this.nidn = nidn; this.nama = nama; this.email = email; this.noHp = noHp;
        this.jabatan = jabatan; this.aktif = aktif;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getProdiId() { return prodiId; }
    public String getNamaProdi() { return namaProdi; }
    public String getNidn() { return nidn; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public String getNoHp() { return noHp; }
    public String getJabatan() { return jabatan; }
    public boolean isAktif() { return aktif; }
}