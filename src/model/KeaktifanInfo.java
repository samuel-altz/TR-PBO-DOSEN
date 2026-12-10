package model;

/** Keaktifan mahasiswa untuk tabel daftar keaktifan. */
public record KeaktifanInfo(
        int id,
        int mahasiswaId,
        int periodeId,
        String nim,
        String nama,
        String periodeLabel,
        String namaKegiatan,
        String tingkat,
        int poin
) {
}
