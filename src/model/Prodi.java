package model;

public class Prodi {
    private int id;
    private int fakultasId;
    private String namaFakultas;
    private String nama;
    private String jenjang;

    public Prodi(int id, int fakultasId, String namaFakultas, String nama, String jenjang) {
        this.id = id; this.fakultasId = fakultasId; this.namaFakultas = namaFakultas;
        this.nama = nama; this.jenjang = jenjang;
    }

    public int getId() { return id; }
    public int getFakultasId() { return fakultasId; }
    public String getNamaFakultas() { return namaFakultas; }
    public String getNama() { return nama; }
    public String getJenjang() { return jenjang; }
}