package model;

import java.time.LocalDate;

public class Periode {
    private int id;
    private String tahunAjaran;
    private String semester; // ganjil / genap
    private LocalDate bukaReg, tutupReg, bukaRmk, tutupRmk, bukaAdj, tutupAdj;
    private boolean aktif;

    public Periode(int id, String tahunAjaran, String semester,
                   LocalDate bukaReg, LocalDate tutupReg,
                   LocalDate bukaRmk, LocalDate tutupRmk,
                   LocalDate bukaAdj, LocalDate tutupAdj, boolean aktif) {
        this.id = id; this.tahunAjaran = tahunAjaran; this.semester = semester;
        this.bukaReg = bukaReg; this.tutupReg = tutupReg;
        this.bukaRmk = bukaRmk; this.tutupRmk = tutupRmk;
        this.bukaAdj = bukaAdj; this.tutupAdj = tutupAdj;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getTahunAjaran() { return tahunAjaran; }
    public String getSemester() { return semester; }
    public LocalDate getBukaReg() { return bukaReg; }
    public LocalDate getTutupReg() { return tutupReg; }
    public LocalDate getBukaRmk() { return bukaRmk; }
    public LocalDate getTutupRmk() { return tutupRmk; }
    public LocalDate getBukaAdj() { return bukaAdj; }
    public LocalDate getTutupAdj() { return tutupAdj; }
    public boolean isAktif() { return aktif; }
}