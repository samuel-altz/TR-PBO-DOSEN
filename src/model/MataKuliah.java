package model;

public class MataKuliah {
    private int id;
    private int prodiId;
    private String namaProdi;
    private String kodeMk;
    private String nama;
    private int sks;
    private int semesterKurikulum;
    private boolean aktif;
    private Integer prasyaratId;
    private String kodePrasyarat;

    public MataKuliah(int id, int prodiId, String namaProdi, String kodeMk, String nama,
                      int sks, int semesterKurikulum, boolean aktif,
                      Integer prasyaratId, String kodePrasyarat) {
        this.id = id; this.prodiId = prodiId; this.namaProdi = namaProdi;
        this.kodeMk = kodeMk; this.nama = nama; this.sks = sks;
        this.semesterKurikulum = semesterKurikulum; this.aktif = aktif;
        this.prasyaratId = prasyaratId; this.kodePrasyarat = kodePrasyarat;
    }

    public int getId() { return id; }
    public int getProdiId() { return prodiId; }
    public String getNamaProdi() { return namaProdi; }
    public String getKodeMk() { return kodeMk; }
    public String getNama() { return nama; }
    public int getSks() { return sks; }
    public int getSemesterKurikulum() { return semesterKurikulum; }
    public boolean isAktif() { return aktif; }
    public Integer getPrasyaratId() { return prasyaratId; }
    public String getKodePrasyarat() { return kodePrasyarat; }
}