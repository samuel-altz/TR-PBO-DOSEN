package model;

public class Ruang {
    private int id, kapasitas;
    private String kode, nama, gedung; // Tambahkan 'gedung' di sini

    // Constructor lama (4 parameter) - biarkan saja kalau masih dipakai di tempat lain
    public Ruang(int id, String kode, String nama, int kapasitas) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.kapasitas = kapasitas;
    }

    // Constructor baru (5 parameter) - gunakan ini untuk DAO
    public Ruang(int id, String kode, String nama, String gedung, int kapasitas) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.gedung = gedung;
        this.kapasitas = kapasitas;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public int getKapasitas() { return kapasitas; }
    
    // Tambahkan getter untuk gedung
    public String getGedung() { return gedung; }
    
    // (Opsional) Tambahkan setter kalau kamu butuh mengubah nilainya nanti
    public void setGedung(String gedung) { this.gedung = gedung; }
}