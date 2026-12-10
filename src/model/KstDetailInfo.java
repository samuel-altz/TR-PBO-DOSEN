package model;

import java.time.LocalTime;

/** Detail mata kuliah yang diambil pada KST mahasiswa wali. */
public record KstDetailInfo(
        int id,
        String kodeMk,
        String namaMk,
        int sks,
        String namaKelas,
        String hari,
        LocalTime jamMulai,
        LocalTime jamSelesai
) {
    public String jadwal() {
        if (jamMulai == null || jamSelesai == null) {
            return hari;
        }
        return hari + " " + jamMulai + "-" + jamSelesai;
    }
}
