package model;

import java.time.LocalTime;

/** Data kelas yang diampu dosen (sudah join matakuliah, ruang, periode). */
public record KelasInfo(
        int id,
        int periodeId,
        String kodeMk,
        String namaMk,
        String namaKelas,
        String hari,
        LocalTime jamMulai,
        LocalTime jamSelesai,
        String ruang,
        int jumlahTerisi,
        int kapasitas,
        String periodeLabel
) {
    public String label() {
        return kodeMk + " - " + namaMk + " (" + namaKelas + ") - "
                + hari + " " + jam() + " - " + periodeLabel;
    }

    public String jam() {
        if (jamMulai == null || jamSelesai == null) {
            return "-";
        }
        return jamMulai + " - " + jamSelesai;
    }

    public String terisi() {
        return jumlahTerisi + "/" + kapasitas;
    }
}
