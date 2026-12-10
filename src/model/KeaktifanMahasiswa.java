package model;

/** Tabel: keaktifan_mahasiswa */
public record KeaktifanMahasiswa(
        int id,
        int mahasiswaId,
        int periodeId,
        String namaKegiatan,
        String tingkat,
        int poin,
        Integer diinputOleh
) {
}
